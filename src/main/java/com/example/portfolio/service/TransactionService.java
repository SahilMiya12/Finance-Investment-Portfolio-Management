// src/main/java/com/example/portfolio/service/TransactionService.java
package com.example.portfolio.service;

import com.example.portfolio.model.Transaction;
import com.example.portfolio.model.Portfolio;
import com.example.portfolio.model.Asset;
import com.example.portfolio.repository.TransactionRepository;
import com.example.portfolio.repository.PortfolioRepository;
import com.example.portfolio.repository.AssetRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class TransactionService {
    
    @Autowired
    private TransactionRepository transactionRepository;
    
    @Autowired
    private PortfolioRepository portfolioRepository;
    
    @Autowired
    private AssetRepository assetRepository;
    
    public Transaction createTransaction(Transaction transaction) {
        return transactionRepository.save(transaction);
    }
    
    public List<Transaction> getPortfolioTransactions(Long portfolioId) {
        return transactionRepository.findByPortfolioId(portfolioId);
    }
    
    public Optional<Transaction> getTransactionById(Long id) {
        return transactionRepository.findById(id);
    }
    
    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAll();
    }
    
    public void deleteTransaction(Long id) {
        transactionRepository.deleteById(id);
    }
    
    public Transaction createTransaction(Long portfolioId, Long assetId, String transactionType, 
                                       Double quantity, Double price, String notes) {
        Portfolio portfolio = portfolioRepository.findById(portfolioId)
            .orElseThrow(() -> new RuntimeException("Portfolio not found"));
        Asset asset = assetRepository.findById(assetId)
            .orElseThrow(() -> new RuntimeException("Asset not found"));
        
        Transaction transaction = new Transaction();
        transaction.setPortfolio(portfolio);
        transaction.setAsset(asset);
        transaction.setTransactionType(transactionType);
        transaction.setQuantity(java.math.BigDecimal.valueOf(quantity));
        transaction.setPrice(java.math.BigDecimal.valueOf(price));
        transaction.setTotalAmount(java.math.BigDecimal.valueOf(quantity * price));
        transaction.setCommission(java.math.BigDecimal.ZERO);
        transaction.setNotes(notes);
        
        return transactionRepository.save(transaction);
    }
}