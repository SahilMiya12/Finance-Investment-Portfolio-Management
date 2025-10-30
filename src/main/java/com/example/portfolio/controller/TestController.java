// src/main/java/com/example/portfolio/controller/TestController.java
package com.example.portfolio.controller;

import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/test")
public class TestController {
    
    // Simple in-memory data for testing
    private List<Map<String, Object>> testPortfolios = new ArrayList<>();
    private List<Map<String, Object>> testAssets = new ArrayList<>();
    private List<Map<String, Object>> testTransactions = new ArrayList<>();
    
    public TestController() {
        // Initialize test portfolios
        Map<String, Object> portfolio1 = new HashMap<>();
        portfolio1.put("id", 1L);
        portfolio1.put("name", "Test Retirement Fund");
        portfolio1.put("description", "Test portfolio");
        portfolio1.put("strategyType", "BALANCED");
        portfolio1.put("userId", 1L);
        
        Map<String, Object> portfolio2 = new HashMap<>();
        portfolio2.put("id", 2L);
        portfolio2.put("name", "Test Growth Portfolio");
        portfolio2.put("description", "Test growth portfolio");
        portfolio2.put("strategyType", "GROWTH");
        portfolio2.put("userId", 1L);
        
        testPortfolios.add(portfolio1);
        testPortfolios.add(portfolio2);
        
        // Initialize test assets
        Map<String, Object> asset1 = new HashMap<>();
        asset1.put("id", 1L);
        asset1.put("symbol", "AAPL");
        asset1.put("name", "Apple Inc.");
        asset1.put("assetType", "STOCK");
        asset1.put("currentPrice", 182.63);
        
        Map<String, Object> asset2 = new HashMap<>();
        asset2.put("id", 2L);
        asset2.put("symbol", "GOOGL");
        asset2.put("name", "Alphabet Inc.");
        asset2.put("assetType", "STOCK");
        asset2.put("currentPrice", 138.21);
        
        testAssets.add(asset1);
        testAssets.add(asset2);
        
        // Initialize test transactions
        Map<String, Object> transaction1 = new HashMap<>();
        transaction1.put("id", 1L);
        transaction1.put("portfolioId", 1L);
        transaction1.put("portfolioName", "Retirement Fund");
        transaction1.put("asset", asset1);
        transaction1.put("transactionType", "BUY");
        transaction1.put("quantity", 10.0);
        transaction1.put("price", 150.0);
        transaction1.put("totalAmount", 1500.0);
        transaction1.put("transactionDate", new Date());
        
        Map<String, Object> transaction2 = new HashMap<>();
        transaction2.put("id", 2L);
        transaction2.put("portfolioId", 1L);
        transaction2.put("portfolioName", "Retirement Fund");
        transaction2.put("asset", asset2);
        transaction2.put("transactionType", "BUY");
        transaction2.put("quantity", 5.0);
        transaction2.put("price", 120.0);
        transaction2.put("totalAmount", 600.0);
        transaction2.put("transactionDate", new Date());
        
        testTransactions.add(transaction1);
        testTransactions.add(transaction2);
    }
    
    @GetMapping("/health")
    public Map<String, String> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "OK");
        response.put("message", "Server is running on port 8082");
        response.put("timestamp", java.time.LocalDateTime.now().toString());
        return response;
    }
    
    @GetMapping("/simple")
    public Map<String, String> simpleTest() {
        Map<String, String> response = new HashMap<>();
        response.put("message", "This is a simple test endpoint");
        response.put("success", "true");
        return response;
    }
    
    // Add the missing endpoints that the frontend is looking for
    @GetMapping("/portfolios/user/{userId}")
    public List<Map<String, Object>> getUserPortfolios(@PathVariable Long userId) {
        System.out.println("GET /api/test/portfolios/user/" + userId);
        
        // Return test portfolios for the user
        List<Map<String, Object>> userPortfolios = new ArrayList<>();
        for (Map<String, Object> portfolio : testPortfolios) {
            if (userId.equals(portfolio.get("userId"))) {
                userPortfolios.add(portfolio);
            }
        }
        
        return userPortfolios;
    }
    
    @GetMapping("/assets")
    public List<Map<String, Object>> getAllAssets() {
        System.out.println("GET /api/test/assets");
        return testAssets;
    }
    
    @GetMapping("/transactions/portfolio/{portfolioId}")
    public List<Map<String, Object>> getPortfolioTransactions(@PathVariable Long portfolioId) {
        System.out.println("GET /api/test/transactions/portfolio/" + portfolioId);
        
        // Return test transactions for the portfolio
        List<Map<String, Object>> portfolioTransactions = new ArrayList<>();
        for (Map<String, Object> transaction : testTransactions) {
            if (portfolioId.equals(transaction.get("portfolioId"))) {
                portfolioTransactions.add(transaction);
            }
        }
        
        return portfolioTransactions;
    }
    
    @PostMapping("/transactions")
    public Map<String, Object> createTransaction(@RequestBody Map<String, Object> transactionData) {
        try {
            System.out.println("POST /api/test/transactions");
            System.out.println("Transaction data: " + transactionData);
            
            // Create new transaction
            Map<String, Object> newTransaction = new HashMap<>();
            long newId = testTransactions.size() + 1L;
            newTransaction.put("id", newId);
            newTransaction.put("portfolioId", transactionData.get("portfolioId"));
            newTransaction.put("assetId", transactionData.get("assetId"));
            newTransaction.put("transactionType", transactionData.get("transactionType"));
            newTransaction.put("quantity", transactionData.get("quantity"));
            newTransaction.put("price", transactionData.get("price"));
            newTransaction.put("totalAmount", Double.parseDouble(transactionData.get("quantity").toString()) * Double.parseDouble(transactionData.get("price").toString()));
            newTransaction.put("transactionDate", new Date());
            newTransaction.put("notes", transactionData.get("notes"));
            
            // Add asset details
            Map<String, Object> asset = new HashMap<>();
            asset.put("id", transactionData.get("assetId"));
            asset.put("symbol", "SYMBOL");
            asset.put("name", "Asset Name");
            newTransaction.put("asset", asset);
            
            testTransactions.add(newTransaction);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Transaction created successfully");
            response.put("transaction", newTransaction);
            
            return response;
            
        } catch (Exception e) {
            System.err.println("Error creating transaction: " + e.getMessage());
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", "Failed to create transaction: " + e.getMessage());
            return errorResponse;
        }
    }
    
    @GetMapping("/analytics/portfolio/{portfolioId}")
    public Map<String, Object> getPortfolioAnalytics(@PathVariable Long portfolioId) {
        System.out.println("GET /api/test/analytics/portfolio/" + portfolioId);
        
        Map<String, Object> analytics = new HashMap<>();
        analytics.put("totalValue", 2500.0);
        analytics.put("totalCost", 2100.0);
        analytics.put("totalProfitLoss", 400.0);
        analytics.put("returnPercentage", 19.05);
        analytics.put("holdingsCount", 2);
        analytics.put("volatility", 12.5);
        analytics.put("sharpeRatio", 1.52);
        analytics.put("diversificationScore", 75.0);
        
        return analytics;
    }
    
    @GetMapping("/users")
    public List<Map<String, Object>> getAllUsers() {
        System.out.println("GET /api/test/users");
        
        List<Map<String, Object>> users = new ArrayList<>();
        
        Map<String, Object> user1 = new HashMap<>();
        user1.put("id", 1L);
        user1.put("username", "investor");
        user1.put("email", "investor@example.com");
        user1.put("role", "INVESTOR");
        
        Map<String, Object> user2 = new HashMap<>();
        user2.put("id", 2L);
        user2.put("username", "advisor");
        user2.put("email", "advisor@example.com");
        user2.put("role", "ADVISOR");
        
        users.add(user1);
        users.add(user2);
        
        return users;
    }
}