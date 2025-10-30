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
    
    @GetMapping("/portfolio/{portfolioId}/risk")
    public ResponseEntity<?> generateRiskReport(@PathVariable Long portfolioId) {
        try {
            Map<String, Object> report = reportService.generateRiskReport(portfolioId);
            return ResponseEntity.ok(report);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @GetMapping("/portfolio/{portfolioId}/tax")
    public ResponseEntity<?> generateTaxReport(@PathVariable Long portfolioId) {
        try {
            Map<String, Object> report = reportService.generateTaxReport(portfolioId);
            return ResponseEntity.ok(report);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @PostMapping("/portfolio/{portfolioId}/generate")
    public ResponseEntity<?> generateCustomReport(@PathVariable Long portfolioId,
                                                @RequestBody Map<String, String> request) {
        try {
            String reportType = request.get("reportType");
            String format = request.get("format");
            
            if (reportType == null) {
                reportType = "PERFORMANCE";
            }
            if (format == null) {
                format = "JSON";
            }
            
            Map<String, Object> report = reportService.generateReport(portfolioId, reportType, format);
            return ResponseEntity.ok(report);
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @GetMapping("/portfolio/{portfolioId}/available")
    public ResponseEntity<?> getAvailableReports(@PathVariable Long portfolioId) {
        try {
            Map<String, Object> availableReports = Map.of(
                "reports", new String[]{"PERFORMANCE", "RISK", "TAX"},
                "formats", new String[]{"JSON", "PDF", "CSV"},
                "portfolioId", portfolioId
            );
            
            return ResponseEntity.ok(availableReports);
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}