package com.example.portfolio.service;

import com.example.portfolio.model.Transaction;
import com.example.portfolio.model.Portfolio;
import com.example.portfolio.model.Asset;
import com.example.portfolio.model.Holding;
import com.example.portfolio.repository.TransactionRepository;
import com.example.portfolio.repository.PortfolioRepository;
import com.example.portfolio.repository.AssetRepository;
import com.example.portfolio.repository.HoldingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class TransactionService {
    
    @Autowired
    private TransactionRepository transactionRepository;
    
    @Autowired
    private PortfolioRepository portfolioRepository;
    
    @Autowired
    private AssetRepository assetRepository;
    
    @Autowired
    private HoldingRepository holdingRepository;
    
    public Transaction createTransaction(Transaction transaction) {
        // Validate transaction data
        validateTransaction(transaction);
        
        // Calculate total amount if not provided
        if (transaction.getTotalAmount() == null) {
            BigDecimal totalAmount = transaction.getQuantity()
                .multiply(transaction.getPrice())
                .add(transaction.getCommission() != null ? transaction.getCommission() : BigDecimal.ZERO);
            transaction.setTotalAmount(totalAmount);
        }
        
        Transaction savedTransaction = transactionRepository.save(transaction);
        
        // Update portfolio holdings
        updatePortfolioHoldings(transaction);
        
        return savedTransaction;
    }
    
    private void validateTransaction(Transaction transaction) {
        if (transaction.getPortfolio() == null || transaction.getPortfolio().getId() == null) {
            throw new IllegalArgumentException("Portfolio is required for transaction");
        }
        
        if (transaction.getAsset() == null || transaction.getAsset().getId() == null) {
            throw new IllegalArgumentException("Asset is required for transaction");
        }
        
        if (transaction.getTransactionType() == null || 
            (!transaction.getTransactionType().equals("BUY") && !transaction.getTransactionType().equals("SELL"))) {
            throw new IllegalArgumentException("Transaction type must be BUY or SELL");
        }
        
        if (transaction.getQuantity() == null || transaction.getQuantity().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }
        
        if (transaction.getPrice() == null || transaction.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Price must be greater than zero");
        }
        
        // Check if portfolio exists
        Portfolio portfolio = portfolioRepository.findById(transaction.getPortfolio().getId())
            .orElseThrow(() -> new IllegalArgumentException("Portfolio not found"));
        
        // Check if asset exists
        Asset asset = assetRepository.findById(transaction.getAsset().getId())
            .orElseThrow(() -> new IllegalArgumentException("Asset not found"));
        
        // For SELL transactions, check if we have enough holdings
        if (transaction.getTransactionType().equals("SELL")) {
            Optional<Holding> existingHolding = holdingRepository.findByPortfolioIdAndAssetId(
                portfolio.getId(), asset.getId());
            
            if (existingHolding.isEmpty() || 
                existingHolding.get().getQuantity().compareTo(transaction.getQuantity()) < 0) {
                throw new IllegalArgumentException("Insufficient holdings for SELL transaction");
            }
        }
    }
    
    private void updatePortfolioHoldings(Transaction transaction) {
        Long portfolioId = transaction.getPortfolio().getId();
        Long assetId = transaction.getAsset().getId();
        BigDecimal quantity = transaction.getQuantity();
        BigDecimal price = transaction.getPrice();
        
        Optional<Holding> existingHoldingOpt = holdingRepository.findByPortfolioIdAndAssetId(portfolioId, assetId);
        
        if (transaction.getTransactionType().equals("BUY")) {
            // Handle BUY transaction
            if (existingHoldingOpt.isPresent()) {
                // Update existing holding
                Holding holding = existingHoldingOpt.get();
                BigDecimal newQuantity = holding.getQuantity().add(quantity);
                BigDecimal newAveragePrice = calculateNewAveragePrice(
                    holding.getQuantity(), holding.getAveragePrice(),
                    quantity, price
                );
                
                holding.setQuantity(newQuantity);
                holding.setAveragePrice(newAveragePrice);
                holding.setLastUpdated(LocalDateTime.now());
                
                // Recalculate current values
                recalculateHoldingValues(holding);
                holdingRepository.save(holding);
                
            } else {
                // Create new holding
                Portfolio portfolio = portfolioRepository.findById(portfolioId)
                    .orElseThrow(() -> new RuntimeException("Portfolio not found"));
                Asset asset = assetRepository.findById(assetId)
                    .orElseThrow(() -> new RuntimeException("Asset not found"));
                
                Holding newHolding = new Holding();
                newHolding.setPortfolio(portfolio);
                newHolding.setAsset(asset);
                newHolding.setQuantity(quantity);
                newHolding.setAveragePrice(price);
                newHolding.setLastUpdated(LocalDateTime.now());
                
                // Calculate initial values
                recalculateHoldingValues(newHolding);
                holdingRepository.save(newHolding);
            }
            
        } else if (transaction.getTransactionType().equals("SELL")) {
            // Handle SELL transaction
            if (existingHoldingOpt.isPresent()) {
                Holding holding = existingHoldingOpt.get();
                BigDecimal newQuantity = holding.getQuantity().subtract(quantity);
                
                if (newQuantity.compareTo(BigDecimal.ZERO) == 0) {
                    // Remove holding if quantity becomes zero
                    holdingRepository.delete(holding);
                } else {
                    // Update holding quantity (average price remains the same for FIFO)
                    holding.setQuantity(newQuantity);
                    holding.setLastUpdated(LocalDateTime.now());
                    
                    // Recalculate current values
                    recalculateHoldingValues(holding);
                    holdingRepository.save(holding);
                }
            }
        }
        
        // Recalculate portfolio allocation percentages
        recalculatePortfolioAllocation(portfolioId);
    }
    
    private BigDecimal calculateNewAveragePrice(BigDecimal oldQuantity, BigDecimal oldAvgPrice,
                                              BigDecimal newQuantity, BigDecimal newPrice) {
        BigDecimal oldTotalValue = oldQuantity.multiply(oldAvgPrice);
        BigDecimal newTotalValue = newQuantity.multiply(newPrice);
        BigDecimal totalQuantity = oldQuantity.add(newQuantity);
        
        return (oldTotalValue.add(newTotalValue)).divide(totalQuantity, 4, RoundingMode.HALF_UP);
    }
    
    private void recalculateHoldingValues(Holding holding) {
        BigDecimal currentPrice = holding.getAsset().getCurrentPrice();
        if (currentPrice != null) {
            BigDecimal currentValue = holding.getQuantity().multiply(currentPrice);
            BigDecimal costBasis = holding.getQuantity().multiply(holding.getAveragePrice());
            BigDecimal unrealizedPL = currentValue.subtract(costBasis);
            
            holding.setCurrentValue(currentValue);
            holding.setUnrealizedPL(unrealizedPL);
        }
    }
    
    private void recalculatePortfolioAllocation(Long portfolioId) {
        List<Holding> holdings = holdingRepository.findByPortfolioId(portfolioId);
        Double totalPortfolioValueDouble = holdingRepository.getTotalPortfolioValue(portfolioId);
        
        // Convert Double to BigDecimal safely
        BigDecimal totalPortfolioValue = totalPortfolioValueDouble != null ? 
            BigDecimal.valueOf(totalPortfolioValueDouble) : BigDecimal.ZERO;
        
        if (totalPortfolioValue.compareTo(BigDecimal.ZERO) > 0) {
            for (Holding holding : holdings) {
                if (holding.getCurrentValue() != null) {
                    BigDecimal allocation = holding.getCurrentValue()
                        .divide(totalPortfolioValue, 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100));
                    holding.setAllocationPercentage(allocation);
                    holdingRepository.save(holding);
                }
            }
        }
    }
    
    public List<Transaction> getPortfolioTransactions(Long portfolioId) {
        return transactionRepository.findByPortfolioId(portfolioId);
    }
    
    public List<Transaction> getRecentTransactions(Long portfolioId, int limit) {
        List<Transaction> recentTransactions = transactionRepository.findRecentTransactions(portfolioId);
        return recentTransactions.stream()
            .limit(limit)
            .toList();
    }
    
    public Optional<Transaction> getTransactionById(Long id) {
        return transactionRepository.findById(id);
    }
    
    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAll();
    }
    
    public void deleteTransaction(Long id) {
        Transaction transaction = transactionRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Transaction not found"));
        
        // Reverse the transaction's effect on holdings
        reverseTransactionEffect(transaction);
        
        transactionRepository.deleteById(id);
    }
    
    private void reverseTransactionEffect(Transaction transaction) {
        Long portfolioId = transaction.getPortfolio().getId();
        Long assetId = transaction.getAsset().getId();
        BigDecimal quantity = transaction.getQuantity();
        
        Optional<Holding> existingHoldingOpt = holdingRepository.findByPortfolioIdAndAssetId(portfolioId, assetId);
        
        if (transaction.getTransactionType().equals("BUY")) {
            // Reverse BUY - reduce quantity or remove holding
            if (existingHoldingOpt.isPresent()) {
                Holding holding = existingHoldingOpt.get();
                BigDecimal newQuantity = holding.getQuantity().subtract(quantity);
                
                if (newQuantity.compareTo(BigDecimal.ZERO) <= 0) {
                    holdingRepository.delete(holding);
                } else {
                    // Recalculate average price (this is simplified - in reality you'd need to track lot prices)
                    holding.setQuantity(newQuantity);
                    recalculateHoldingValues(holding);
                    holdingRepository.save(holding);
                }
            }
        } else if (transaction.getTransactionType().equals("SELL")) {
            // Reverse SELL - add back the quantity
            if (existingHoldingOpt.isPresent()) {
                Holding holding = existingHoldingOpt.get();
                BigDecimal newQuantity = holding.getQuantity().add(quantity);
                holding.setQuantity(newQuantity);
                recalculateHoldingValues(holding);
                holdingRepository.save(holding);
            } else {
                // Recreate the holding that was sold
                Portfolio portfolio = portfolioRepository.findById(portfolioId)
                    .orElseThrow(() -> new RuntimeException("Portfolio not found"));
                Asset asset = assetRepository.findById(assetId)
                    .orElseThrow(() -> new RuntimeException("Asset not found"));
                
                Holding newHolding = new Holding();
                newHolding.setPortfolio(portfolio);
                newHolding.setAsset(asset);
                newHolding.setQuantity(quantity);
                newHolding.setAveragePrice(transaction.getPrice());
                newHolding.setLastUpdated(LocalDateTime.now());
                
                recalculateHoldingValues(newHolding);
                holdingRepository.save(newHolding);
            }
        }
        
        // Recalculate portfolio allocation
        recalculatePortfolioAllocation(portfolioId);
    }
    
    public Transaction createTransaction(Long portfolioId, Long assetId, String transactionType, 
                                       BigDecimal quantity, BigDecimal price, BigDecimal commission, String notes) {
        Portfolio portfolio = portfolioRepository.findById(portfolioId)
            .orElseThrow(() -> new RuntimeException("Portfolio not found"));
        Asset asset = assetRepository.findById(assetId)
            .orElseThrow(() -> new RuntimeException("Asset not found"));
        
        Transaction transaction = new Transaction();
        transaction.setPortfolio(portfolio);
        transaction.setAsset(asset);
        transaction.setTransactionType(transactionType);
        transaction.setQuantity(quantity);
        transaction.setPrice(price);
        transaction.setCommission(commission != null ? commission : BigDecimal.ZERO);
        transaction.setNotes(notes);
        transaction.setTransactionDate(LocalDateTime.now());
        
        return createTransaction(transaction);
    }
    
    // Enhanced method for bulk transaction processing
    public List<Transaction> createBulkTransactions(List<Transaction> transactions) {
        return transactions.stream()
            .map(this::createTransaction)
            .toList();
    }
    
    // Method to get transaction statistics
    public TransactionStatistics getTransactionStatistics(Long portfolioId) {
        List<Transaction> transactions = getPortfolioTransactions(portfolioId);
        
        BigDecimal totalBuyAmount = BigDecimal.ZERO;
        BigDecimal totalSellAmount = BigDecimal.ZERO;
        long buyCount = 0;
        long sellCount = 0;
        
        for (Transaction transaction : transactions) {
            if ("BUY".equals(transaction.getTransactionType())) {
                totalBuyAmount = totalBuyAmount.add(transaction.getTotalAmount());
                buyCount++;
            } else if ("SELL".equals(transaction.getTransactionType())) {
                totalSellAmount = totalSellAmount.add(transaction.getTotalAmount());
                sellCount++;
            }
        }
        
        return new TransactionStatistics(totalBuyAmount, totalSellAmount, buyCount, sellCount);
    }
    
    // Statistics DTO
    public static class TransactionStatistics {
        private final BigDecimal totalBuyAmount;
        private final BigDecimal totalSellAmount;
        private final long buyCount;
        private final long sellCount;
        
        public TransactionStatistics(BigDecimal totalBuyAmount, BigDecimal totalSellAmount, 
                                   long buyCount, long sellCount) {
            this.totalBuyAmount = totalBuyAmount;
            this.totalSellAmount = totalSellAmount;
            this.buyCount = buyCount;
            this.sellCount = sellCount;
        }
        
        // Getters
        public BigDecimal getTotalBuyAmount() { return totalBuyAmount; }
        public BigDecimal getTotalSellAmount() { return totalSellAmount; }
        public long getBuyCount() { return buyCount; }
        public long getSellCount() { return sellCount; }
        public BigDecimal getNetFlow() { 
            return totalBuyAmount.subtract(totalSellAmount); 
        }
    }
}