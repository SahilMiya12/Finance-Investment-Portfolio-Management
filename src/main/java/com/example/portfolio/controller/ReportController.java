package com.example.portfolio.controller;

import com.example.portfolio.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
public class ReportController {
    
    @Autowired
    private ReportService reportService;
    
    @GetMapping("/portfolio/{portfolioId}")
    public ResponseEntity<?> generatePortfolioReport(@PathVariable Long portfolioId) {
        try {
            Map<String, Object> report = reportService.generatePortfolioReport(portfolioId);
            return ResponseEntity.ok(report);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}