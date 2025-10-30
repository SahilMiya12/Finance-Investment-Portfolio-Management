package com.example.portfolio.controller;

import com.example.portfolio.model.Transaction;
import com.example.portfolio.service.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {
    
    @Autowired
    private TransactionService transactionService;
    
    @GetMapping("/portfolio/{portfolioId}")
    public ResponseEntity<?> getPortfolioTransactions(@PathVariable Long portfolioId) {
        try {
            List<Transaction> transactions = transactionService.getPortfolioTransactions(portfolioId);
            return ResponseEntity.ok(transactions);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse("Error fetching transactions: " + e.getMessage()));
        }
    }
    
    @GetMapping("/portfolio/{portfolioId}/recent")
    public ResponseEntity<?> getRecentTransactions(@PathVariable Long portfolioId,
                                                 @RequestParam(defaultValue = "10") int limit) {
        try {
            List<Transaction> transactions = transactionService.getRecentTransactions(portfolioId, limit);
            return ResponseEntity.ok(transactions);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse("Error fetching recent transactions: " + e.getMessage()));
        }
    }
    
    @PostMapping
    public ResponseEntity<?> createTransaction(@RequestBody Map<String, Object> transactionRequest) {
        try {
            Long portfolioId = Long.valueOf(transactionRequest.get("portfolioId").toString());
            Long assetId = Long.valueOf(transactionRequest.get("assetId").toString());
            String transactionType = transactionRequest.get("transactionType").toString();
            BigDecimal quantity = new BigDecimal(transactionRequest.get("quantity").toString());
            BigDecimal price = new BigDecimal(transactionRequest.get("price").toString());
            BigDecimal commission = transactionRequest.get("commission") != null ? 
                new BigDecimal(transactionRequest.get("commission").toString()) : BigDecimal.ZERO;
            String notes = (String) transactionRequest.get("notes");
            
            Transaction transaction = transactionService.createTransaction(
                portfolioId, assetId, transactionType, quantity, price, commission, notes);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Transaction created successfully");
            response.put("transaction", transaction);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse("Error creating transaction: " + e.getMessage()));
        }
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<?> getTransaction(@PathVariable Long id) {
        try {
            return transactionService.getTransactionById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse("Error fetching transaction: " + e.getMessage()));
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTransaction(@PathVariable Long id) {
        try {
            transactionService.deleteTransaction(id);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Transaction deleted successfully");
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse("Error deleting transaction: " + e.getMessage()));
        }
    }
    
    @GetMapping("/portfolio/{portfolioId}/statistics")
    public ResponseEntity<?> getTransactionStatistics(@PathVariable Long portfolioId) {
        try {
            TransactionService.TransactionStatistics statistics = 
                transactionService.getTransactionStatistics(portfolioId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("statistics", statistics);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse("Error fetching statistics: " + e.getMessage()));
        }
    }
    
    private Map<String, String> createErrorResponse(String message) {
        Map<String, String> response = new HashMap<>();
        response.put("error", message);
        return response;
    }
}