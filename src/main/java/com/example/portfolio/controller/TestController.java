// src/main/java/com/example/portfolio/controller/TestController.java
package com.example.portfolio.controller;

import com.example.portfolio.model.*;
import com.example.portfolio.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/test")
public class TestController {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private PortfolioService portfolioService;
    
    @Autowired
    private AssetService assetService;
    
    @Autowired
    private TransactionService transactionService;
    
    @Autowired
    private AnalyticsService analyticsService;
    
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "OK");
        response.put("message", "Portfolio Management System is running");
        response.put("timestamp", java.time.LocalDateTime.now().toString());
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/assets")
    public ResponseEntity<List<Asset>> getAllAssets() {
        try {
            List<Asset> assets = assetService.getAllAssets();
            return ResponseEntity.ok(assets);
        } catch (Exception e) {
            throw new RuntimeException("Error fetching assets: " + e.getMessage());
        }
    }
    
    @PostMapping("/assets")
    public ResponseEntity<?> createAsset(@RequestBody Asset asset) {
        try {
            Asset createdAsset = assetService.createAsset(asset);
            return ResponseEntity.ok(createdAsset);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to create asset: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @GetMapping("/portfolios/user/{userId}")
    public ResponseEntity<List<Portfolio>> getUserPortfolios(@PathVariable Long userId) {
        try {
            List<Portfolio> portfolios = portfolioService.getUserPortfolios(userId);
            return ResponseEntity.ok(portfolios);
        } catch (Exception e) {
            throw new RuntimeException("Error fetching portfolios: " + e.getMessage());
        }
    }
    
    @PostMapping("/portfolios/user/{userId}")
    public ResponseEntity<?> createPortfolio(@RequestBody Portfolio portfolio, @PathVariable Long userId) {
        try {
            Portfolio createdPortfolio = portfolioService.createPortfolio(portfolio, userId);
            return ResponseEntity.ok(createdPortfolio);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to create portfolio: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @GetMapping("/transactions/portfolio/{portfolioId}")
    public ResponseEntity<List<Transaction>> getPortfolioTransactions(@PathVariable Long portfolioId) {
        try {
            List<Transaction> transactions = transactionService.getPortfolioTransactions(portfolioId);
            return ResponseEntity.ok(transactions);
        } catch (Exception e) {
            throw new RuntimeException("Error fetching transactions: " + e.getMessage());
        }
    }
    
   @PostMapping("/transactions")
public ResponseEntity<?> createTransaction(@RequestBody Map<String, Object> transactionData) {
    try {
        Long portfolioId = Long.valueOf(transactionData.get("portfolioId").toString());
        Long assetId = Long.valueOf(transactionData.get("assetId").toString());
        String transactionType = transactionData.get("transactionType").toString();
        Double quantity = Double.valueOf(transactionData.get("quantity").toString());
        Double price = Double.valueOf(transactionData.get("price").toString());
        String notes = transactionData.get("notes") != null ? transactionData.get("notes").toString() : "";
        
        Transaction transaction = transactionService.createTransaction(
            portfolioId, assetId, transactionType, quantity, price, notes);
        
        return ResponseEntity.ok(transaction);
    } catch (Exception e) {
        Map<String, String> error = new HashMap<>();
        error.put("error", "Failed to create transaction: " + e.getMessage());
        return ResponseEntity.badRequest().body(error);
    }
}
    
    @GetMapping("/analytics/portfolio/{portfolioId}")
    public ResponseEntity<Map<String, Object>> getPortfolioAnalytics(@PathVariable Long portfolioId) {
        try {
            Map<String, Object> analytics = analyticsService.getPortfolioAnalytics(portfolioId);
            return ResponseEntity.ok(analytics);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Error fetching analytics: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllUsers() {
        try {
            List<User> users = userService.getAllUsers();
            return ResponseEntity.ok(users);
        } catch (Exception e) {
            throw new RuntimeException("Error fetching users: " + e.getMessage());
        }
    }
}