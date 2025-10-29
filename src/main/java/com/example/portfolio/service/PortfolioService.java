// src/main/java/com/example/portfolio/service/PortfolioService.java
package com.example.portfolio.service;

import com.example.portfolio.model.*;
import com.example.portfolio.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class PortfolioService {
    
    @Autowired
    private PortfolioRepository portfolioRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private HoldingRepository holdingRepository;
    
    @Autowired
    private TransactionRepository transactionRepository;
    
    public Portfolio createPortfolio(Portfolio portfolio, Long userId) {
        try {
            System.out.println("Creating portfolio for user ID: " + userId);
            
            User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));
            
            System.out.println("Found user: " + user.getUsername());
            
            portfolio.setUser(user);
            Portfolio savedPortfolio = portfolioRepository.save(portfolio);
            
            System.out.println("Portfolio created successfully: " + savedPortfolio.getName());
            return savedPortfolio;
            
        } catch (Exception e) {
            System.err.println("Error creating portfolio: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to create portfolio: " + e.getMessage());
        }
    }
    
    public List<Portfolio> getUserPortfolios(Long userId) {
        try {
            System.out.println("Fetching portfolios for user ID: " + userId);
            List<Portfolio> portfolios = portfolioRepository.findByUserId(userId);
            System.out.println("Found " + portfolios.size() + " portfolios");
            return portfolios;
        } catch (Exception e) {
            System.err.println("Error fetching user portfolios: " + e.getMessage());
            throw new RuntimeException("Error fetching portfolios: " + e.getMessage());
        }
    }
    
    public List<Portfolio> getAllPortfolios() {
        return portfolioRepository.findAll();
    }
    
    public Optional<Portfolio> getPortfolioById(Long id) {
        return portfolioRepository.findById(id);
    }
    
    public Portfolio updatePortfolio(Portfolio portfolio) {
        return portfolioRepository.save(portfolio);
    }
    
    public void deletePortfolio(Long id) {
        portfolioRepository.deleteById(id);
    }
    
    public Holding addHolding(Holding holding) {
        return holdingRepository.save(holding);
    }
    
    public Transaction addTransaction(Transaction transaction) {
        return transactionRepository.save(transaction);
    }
    
    public List<Holding> getPortfolioHoldings(Long portfolioId) {
        return holdingRepository.findByPortfolioId(portfolioId);
    }
    
    public List<Transaction> getPortfolioTransactions(Long portfolioId) {
        return transactionRepository.findByPortfolioId(portfolioId);
    }
}