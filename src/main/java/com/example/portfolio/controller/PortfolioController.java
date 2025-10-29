// src/main/java/com/example/portfolio/controller/PortfolioController.java
package com.example.portfolio.controller;

import com.example.portfolio.model.Portfolio;
import com.example.portfolio.service.PortfolioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/portfolios")
public class PortfolioController {
    
    @Autowired
    private PortfolioService portfolioService;
    
    @GetMapping
    public ResponseEntity<List<Portfolio>> getAllPortfolios() {
        try {
            List<Portfolio> portfolios = portfolioService.getAllPortfolios();
            return ResponseEntity.ok(portfolios);
        } catch (Exception e) {
            throw new RuntimeException("Error fetching portfolios: " + e.getMessage());
        }
    }
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Portfolio>> getUserPortfolios(@PathVariable Long userId) {
        try {
            List<Portfolio> portfolios = portfolioService.getUserPortfolios(userId);
            return ResponseEntity.ok(portfolios);
        } catch (Exception e) {
            throw new RuntimeException("Error fetching user portfolios: " + e.getMessage());
        }
    }
    
    @PostMapping("/user/{userId}")
    public ResponseEntity<?> createPortfolio(@PathVariable Long userId, @RequestBody Map<String, Object> portfolioData) {
        try {
            System.out.println("Creating portfolio for user: " + userId);
            System.out.println("Portfolio data: " + portfolioData);
            
            String name = (String) portfolioData.get("name");
            String description = (String) portfolioData.get("description");
            String strategyType = (String) portfolioData.get("strategyType");
            
            if (name == null || name.trim().isEmpty()) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "Portfolio name is required");
                return ResponseEntity.badRequest().body(error);
            }
            
            Portfolio portfolio = new Portfolio();
            portfolio.setName(name.trim());
            portfolio.setDescription(description != null ? description.trim() : "");
            portfolio.setStrategyType(strategyType != null ? strategyType : "BALANCED");
            
            Portfolio createdPortfolio = portfolioService.createPortfolio(portfolio, userId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Portfolio created successfully");
            response.put("portfolio", createdPortfolio);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to create portfolio: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @GetMapping("/{portfolioId}")
    public ResponseEntity<?> getPortfolioById(@PathVariable Long portfolioId) {
        try {
            Portfolio portfolio = portfolioService.getPortfolioById(portfolioId)
                .orElseThrow(() -> new RuntimeException("Portfolio not found"));
            return ResponseEntity.ok(portfolio);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Error fetching portfolio: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PutMapping("/{portfolioId}")
    public ResponseEntity<?> updatePortfolio(@PathVariable Long portfolioId, @RequestBody Portfolio portfolio) {
        try {
            portfolio.setId(portfolioId);
            Portfolio updatedPortfolio = portfolioService.updatePortfolio(portfolio);
            return ResponseEntity.ok(updatedPortfolio);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to update portfolio: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @DeleteMapping("/{portfolioId}")
    public ResponseEntity<?> deletePortfolio(@PathVariable Long portfolioId) {
        try {
            portfolioService.deletePortfolio(portfolioId);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Portfolio deleted successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to delete portfolio: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}