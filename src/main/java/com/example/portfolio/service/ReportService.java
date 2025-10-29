package com.example.portfolio.service;

import com.example.portfolio.model.Portfolio;
import com.example.portfolio.repository.PortfolioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class ReportService {
    
    @Autowired
    private PortfolioRepository portfolioRepository;
    
    @Autowired
    private AnalyticsService analyticsService;
    
    public Map<String, Object> generatePortfolioReport(Long portfolioId) {
        Map<String, Object> report = new HashMap<>();
        
        Optional<Portfolio> portfolioOpt = portfolioRepository.findById(portfolioId);
        if (portfolioOpt.isEmpty()) {
            throw new RuntimeException("Portfolio not found");
        }
        
        Portfolio portfolio = portfolioOpt.get();
        Map<String, Object> analytics = analyticsService.getPortfolioAnalytics(portfolioId);
        
        report.put("portfolio", Map.of(
            "id", portfolio.getId(),
            "name", portfolio.getName(),
            "strategy", portfolio.getStrategyType(),
            "createdDate", portfolio.getCreatedAt()
        ));
        
        report.put("analytics", analytics);
        report.put("generatedDate", LocalDate.now());
        report.put("reportType", "Portfolio Performance");
        
        return report;
    }
    
    public Map<String, Object> generateRiskReport(Long portfolioId) {
        Map<String, Object> report = new HashMap<>();
        
        Map<String, Object> analytics = analyticsService.getPortfolioAnalytics(portfolioId);
        
        report.put("riskMetrics", Map.of(
            "volatility", analytics.get("volatility"),
            "sharpeRatio", analytics.get("sharpeRatio"),
            "diversificationScore", analytics.get("diversificationScore")
        ));
        
        report.put("generatedDate", LocalDate.now());
        report.put("reportType", "Risk Analysis");
        
        return report;
    }
}