package com.example.portfolio.controller;

import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/portfolios")
public class PortfolioController {
    
    private List<Map<String, Object>> portfolios = new ArrayList<>();
    
    public PortfolioController() {
        // Add sample data
        Map<String, Object> sample1 = new HashMap<>();
        sample1.put("id", 1L);
        sample1.put("name", "Retirement Fund");
        sample1.put("description", "Long term savings");
        sample1.put("strategyType", "BALANCED");
        sample1.put("createdAt", new Date());
        
        Map<String, Object> sample2 = new HashMap<>();
        sample2.put("id", 2L);
        sample2.put("name", "Growth Portfolio");
        sample2.put("description", "High risk investments");
        sample2.put("strategyType", "GROWTH");
        sample2.put("createdAt", new Date());
        
        portfolios.add(sample1);
        portfolios.add(sample2);
    }
    
    @GetMapping
    public Map<String, Object> getAllPortfolios() {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("portfolios", portfolios);
        response.put("count", portfolios.size());
        return response;
    }
    
    @GetMapping("/health")
    public Map<String, String> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "OK");
        response.put("message", "Portfolio controller is working");
        return response;
    }
    
    @GetMapping("/test")
    public Map<String, String> test() {
        Map<String, String> response = new HashMap<>();
        response.put("message", "Test endpoint is working!");
        response.put("status", "success");
        return response;
    }
    
    @GetMapping("/user/{userId}")
    public Map<String, Object> getUserPortfolios(@PathVariable Long userId) {
        System.out.println("GET /api/portfolios/user/" + userId);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("portfolios", portfolios);
        response.put("count", portfolios.size());
        response.put("userId", userId);
        
        return response;
    }
    
    @PostMapping("/user/{userId}")
    public Map<String, Object> createPortfolioForUser(@PathVariable Long userId, @RequestBody Map<String, String> request) {
        try {
            System.out.println("POST /api/portfolios/user/" + userId);
            System.out.println("Request: " + request);
            
            String name = request.get("name");
            String description = request.get("description");
            String strategyType = request.get("strategyType");
            
            if (name == null || name.trim().isEmpty()) {
                throw new RuntimeException("Portfolio name is required");
            }
            
            // Create new portfolio
            Map<String, Object> newPortfolio = new HashMap<>();
            long newId = portfolios.size() + 1L;
            newPortfolio.put("id", newId);
            newPortfolio.put("name", name.trim());
            newPortfolio.put("description", description != null ? description.trim() : "");
            newPortfolio.put("strategyType", strategyType != null ? strategyType : "BALANCED");
            newPortfolio.put("createdAt", new Date());
            
            portfolios.add(newPortfolio);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Portfolio created successfully");
            response.put("portfolio", newPortfolio);
            
            System.out.println("Created portfolio: " + newPortfolio);
            return response;
            
        } catch (Exception e) {
            System.err.println("Error creating portfolio: " + e.getMessage());
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", e.getMessage());
            return errorResponse;
        }
    }
}