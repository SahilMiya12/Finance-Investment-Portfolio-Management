package com.example.portfolio.config;

import com.example.portfolio.model.*;
import com.example.portfolio.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
public class DataLoader implements CommandLineRunner {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private AssetRepository assetRepository;
    
    @Autowired
    private PortfolioRepository portfolioRepository;
    
    @Autowired
    private HoldingRepository holdingRepository;
    
    @Autowired
    private TransactionRepository transactionRepository;
    
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    
    @Override
    public void run(String... args) {
        System.out.println("Loading sample data...");
        
        // Load sample users
        loadSampleUsers();
        
        // Load sample assets
        loadSampleAssets();
        
        // Load sample portfolios and transactions
        loadSamplePortfoliosAndTransactions();
        
        System.out.println("Sample data loaded successfully!");
    }
    
    private void loadSampleUsers() {
        if (userRepository.findByUsername("investor").isEmpty()) {
            User investor = new User();
            investor.setUsername("investor");
            investor.setPassword(passwordEncoder.encode("password123"));
            investor.setEmail("investor@example.com");
            investor.setRole("INVESTOR");
            investor.setCreatedAt(LocalDateTime.now());
            investor.setIsActive(true);
            userRepository.save(investor);
            System.out.println("Sample investor user created: investor/password123");
        }
        
        if (userRepository.findByUsername("advisor").isEmpty()) {
            User advisor = new User();
            advisor.setUsername("advisor");
            advisor.setPassword(passwordEncoder.encode("password123"));
            advisor.setEmail("advisor@example.com");
            advisor.setRole("ADVISOR");
            advisor.setCreatedAt(LocalDateTime.now());
            advisor.setIsActive(true);
            userRepository.save(advisor);
            System.out.println("Sample advisor user created: advisor/password123");
        }
        
        if (userRepository.findByUsername("admin").isEmpty()) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setEmail("admin@example.com");
            admin.setRole("ADVISOR");
            admin.setCreatedAt(LocalDateTime.now());
            admin.setIsActive(true);
            userRepository.save(admin);
            System.out.println("Sample admin user created: admin/admin123");
        }
    }
    
    private void loadSampleAssets() {
        if (assetRepository.count() == 0) {
            // Stocks
            assetRepository.save(new Asset("AAPL", "Apple Inc.", "STOCK", new BigDecimal("182.63"), "USD", "Technology"));
            assetRepository.save(new Asset("GOOGL", "Alphabet Inc.", "STOCK", new BigDecimal("138.21"), "USD", "Technology"));
            assetRepository.save(new Asset("MSFT", "Microsoft Corporation", "STOCK", new BigDecimal("378.85"), "USD", "Technology"));
            assetRepository.save(new Asset("TSLA", "Tesla Inc.", "STOCK", new BigDecimal("248.42"), "USD", "Automotive"));
            assetRepository.save(new Asset("AMZN", "Amazon.com Inc.", "STOCK", new BigDecimal("154.62"), "USD", "Consumer Cyclical"));
            assetRepository.save(new Asset("META", "Meta Platforms Inc.", "STOCK", new BigDecimal("347.71"), "USD", "Technology"));
            assetRepository.save(new Asset("NVDA", "NVIDIA Corporation", "STOCK", new BigDecimal("477.76"), "USD", "Technology"));
            assetRepository.save(new Asset("JPM", "JPMorgan Chase & Co.", "STOCK", new BigDecimal("170.23"), "USD", "Financial Services"));
            
            // ETFs
            assetRepository.save(new Asset("VTI", "Vanguard Total Stock Market ETF", "ETF", new BigDecimal("228.34"), "USD", "Diversified"));
            assetRepository.save(new Asset("SPY", "SPDR S&P 500 ETF Trust", "ETF", new BigDecimal("455.72"), "USD", "Diversified"));
            assetRepository.save(new Asset("QQQ", "Invesco QQQ Trust", "ETF", new BigDecimal("389.11"), "USD", "Technology"));
            assetRepository.save(new Asset("VWO", "Vanguard FTSE Emerging Markets ETF", "ETF", new BigDecimal("41.58"), "USD", "International"));
            
            // Bonds
            assetRepository.save(new Asset("BND", "Vanguard Total Bond Market ETF", "BOND", new BigDecimal("72.15"), "USD", "Fixed Income"));
            assetRepository.save(new Asset("AGG", "iShares Core U.S. Aggregate Bond ETF", "BOND", new BigDecimal("97.83"), "USD", "Fixed Income"));
            assetRepository.save(new Asset("TLT", "iShares 20+ Year Treasury Bond ETF", "BOND", new BigDecimal("91.45"), "USD", "Treasury"));
            
            // Mutual Funds
            assetRepository.save(new Asset("VFIAX", "Vanguard 500 Index Fund", "MUTUAL_FUND", new BigDecimal("411.27"), "USD", "Large Cap"));
            assetRepository.save(new Asset("FMAGX", "Fidelity Magellan Fund", "MUTUAL_FUND", new BigDecimal("112.56"), "USD", "Large Growth"));
            
            // Cryptocurrencies
            assetRepository.save(new Asset("BTC", "Bitcoin", "CRYPTO", new BigDecimal("43250.75"), "USD", "Cryptocurrency"));
            assetRepository.save(new Asset("ETH", "Ethereum", "CRYPTO", new BigDecimal("2380.42"), "USD", "Cryptocurrency"));
            assetRepository.save(new Asset("ADA", "Cardano", "CRYPTO", new BigDecimal("0.5123"), "USD", "Cryptocurrency"));
            
            System.out.println("Sample assets loaded: " + assetRepository.count() + " assets created");
        }
    }
    
    private void loadSamplePortfoliosAndTransactions() {
        User investor = userRepository.findByUsername("investor").orElse(null);
        if (investor == null) return;
        
        if (portfolioRepository.findByUserId(investor.getId()).isEmpty()) {
            // Create sample portfolios
            Portfolio retirementPortfolio = new Portfolio();
            retirementPortfolio.setName("Retirement Fund");
            retirementPortfolio.setDescription("Long-term retirement investment portfolio");
            retirementPortfolio.setStrategyType("BALANCED");
            retirementPortfolio.setUser(investor);
            retirementPortfolio.setCreatedAt(LocalDateTime.now());
            portfolioRepository.save(retirementPortfolio);
            
            Portfolio growthPortfolio = new Portfolio();
            growthPortfolio.setName("Growth Portfolio");
            growthPortfolio.setDescription("Aggressive growth-focused investments");
            growthPortfolio.setStrategyType("GROWTH");
            growthPortfolio.setUser(investor);
            growthPortfolio.setCreatedAt(LocalDateTime.now());
            portfolioRepository.save(growthPortfolio);
            
            // Get sample assets
            Asset aapl = assetRepository.findBySymbol("AAPL").orElse(null);
            Asset googl = assetRepository.findBySymbol("GOOGL").orElse(null);
            Asset msft = assetRepository.findBySymbol("MSFT").orElse(null);
            Asset bnd = assetRepository.findBySymbol("BND").orElse(null);
            Asset vti = assetRepository.findBySymbol("VTI").orElse(null);
            
            if (aapl != null && googl != null && msft != null && bnd != null && vti != null) {
                // Create sample transactions for retirement portfolio
                createTransaction(retirementPortfolio, aapl, "BUY", new BigDecimal("10"), new BigDecimal("150.00"), new BigDecimal("0.00"), "Initial purchase");
                createTransaction(retirementPortfolio, googl, "BUY", new BigDecimal("5"), new BigDecimal("120.00"), new BigDecimal("0.00"), "Initial purchase");
                createTransaction(retirementPortfolio, bnd, "BUY", new BigDecimal("100"), new BigDecimal("72.00"), new BigDecimal("0.00"), "Bond allocation");
                createTransaction(retirementPortfolio, vti, "BUY", new BigDecimal("25"), new BigDecimal("220.00"), new BigDecimal("0.00"), "ETF diversification");
                
                // Create sample transactions for growth portfolio
                createTransaction(growthPortfolio, msft, "BUY", new BigDecimal("15"), new BigDecimal("300.00"), new BigDecimal("0.00"), "Tech growth");
                createTransaction(growthPortfolio, aapl, "BUY", new BigDecimal("8"), new BigDecimal("170.00"), new BigDecimal("0.00"), "Additional Apple");
                createTransaction(growthPortfolio, googl, "BUY", new BigDecimal("12"), new BigDecimal("125.00"), new BigDecimal("0.00"), "Google position");
                
                System.out.println("Sample portfolios and transactions created");
                
                // Create sample holdings (optional - comment out if you want to skip)
                createHoldings(retirementPortfolio);
                createHoldings(growthPortfolio);
            }
        }
    }
    
    private void createTransaction(Portfolio portfolio, Asset asset, String type, 
                                 BigDecimal quantity, BigDecimal price, BigDecimal commission, String notes) {
        Transaction transaction = new Transaction();
        transaction.setPortfolio(portfolio);
        transaction.setAsset(asset);
        transaction.setTransactionType(type);
        transaction.setQuantity(quantity);
        transaction.setPrice(price);
        transaction.setCommission(commission);
        transaction.setTotalAmount(quantity.multiply(price).add(commission));
        transaction.setNotes(notes);
        transaction.setTransactionDate(LocalDateTime.now().minusDays(30)); // Set to 30 days ago
        transactionRepository.save(transaction);
    }
    
    private void createHoldings(Portfolio portfolio) {
        // This would normally be calculated from transactions
        // For demo purposes, we'll create some sample holdings
        Asset aapl = assetRepository.findBySymbol("AAPL").orElse(null);
        Asset googl = assetRepository.findBySymbol("GOOGL").orElse(null);
        Asset msft = assetRepository.findBySymbol("MSFT").orElse(null);
        
        if (portfolio.getName().equals("Retirement Fund") && aapl != null && googl != null) {
            Holding holding1 = new Holding();
            holding1.setPortfolio(portfolio);
            holding1.setAsset(aapl);
            holding1.setQuantity(new BigDecimal("10"));
            holding1.setAveragePrice(new BigDecimal("150.00"));
            
            // Calculate values safely
            BigDecimal currentPrice = aapl.getCurrentPrice() != null ? aapl.getCurrentPrice() : BigDecimal.ZERO;
            BigDecimal currentValue = holding1.getQuantity().multiply(currentPrice);
            BigDecimal costBasis = holding1.getQuantity().multiply(holding1.getAveragePrice());
            BigDecimal unrealizedPL = currentValue.subtract(costBasis);
            
            holding1.setCurrentValue(currentValue);
            holding1.setUnrealizedPL(unrealizedPL);
            holding1.setAllocationPercentage(new BigDecimal("35.50"));
            holdingRepository.save(holding1);
            
            Holding holding2 = new Holding();
            holding2.setPortfolio(portfolio);
            holding2.setAsset(googl);
            holding2.setQuantity(new BigDecimal("5"));
            holding2.setAveragePrice(new BigDecimal("120.00"));
            
            // Calculate values safely
            BigDecimal googlPrice = googl.getCurrentPrice() != null ? googl.getCurrentPrice() : BigDecimal.ZERO;
            BigDecimal googlValue = holding2.getQuantity().multiply(googlPrice);
            BigDecimal googlCost = holding2.getQuantity().multiply(holding2.getAveragePrice());
            BigDecimal googlPL = googlValue.subtract(googlCost);
            
            holding2.setCurrentValue(googlValue);
            holding2.setUnrealizedPL(googlPL);
            holding2.setAllocationPercentage(new BigDecimal("13.45"));
            holdingRepository.save(holding2);
        }
        
        if (portfolio.getName().equals("Growth Portfolio") && msft != null && aapl != null) {
            Holding holding1 = new Holding();
            holding1.setPortfolio(portfolio);
            holding1.setAsset(msft);
            holding1.setQuantity(new BigDecimal("15"));
            holding1.setAveragePrice(new BigDecimal("300.00"));
            
            // Calculate values safely
            BigDecimal msftPrice = msft.getCurrentPrice() != null ? msft.getCurrentPrice() : BigDecimal.ZERO;
            BigDecimal msftValue = holding1.getQuantity().multiply(msftPrice);
            BigDecimal msftCost = holding1.getQuantity().multiply(holding1.getAveragePrice());
            BigDecimal msftPL = msftValue.subtract(msftCost);
            
            holding1.setCurrentValue(msftValue);
            holding1.setUnrealizedPL(msftPL);
            holding1.setAllocationPercentage(new BigDecimal("48.75"));
            holdingRepository.save(holding1);
            
            Holding holding2 = new Holding();
            holding2.setPortfolio(portfolio);
            holding2.setAsset(aapl);
            holding2.setQuantity(new BigDecimal("8"));
            holding2.setAveragePrice(new BigDecimal("170.00"));
            
            // Calculate values safely
            BigDecimal aaplPrice = aapl.getCurrentPrice() != null ? aapl.getCurrentPrice() : BigDecimal.ZERO;
            BigDecimal aaplValue = holding2.getQuantity().multiply(aaplPrice);
            BigDecimal aaplCost = holding2.getQuantity().multiply(holding2.getAveragePrice());
            BigDecimal aaplPL = aaplValue.subtract(aaplCost);
            
            holding2.setCurrentValue(aaplValue);
            holding2.setUnrealizedPL(aaplPL);
            holding2.setAllocationPercentage(new BigDecimal("12.55"));
            holdingRepository.save(holding2);
        }
    }
}