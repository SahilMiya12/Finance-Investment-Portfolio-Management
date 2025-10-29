package com.example.portfolio.service;

import com.example.portfolio.model.Holding;
import com.example.portfolio.model.Portfolio;
import com.example.portfolio.repository.HoldingRepository;
import com.example.portfolio.repository.PortfolioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class AnalyticsService {
    
    @Autowired
    private PortfolioRepository portfolioRepository;
    
    @Autowired
    private HoldingRepository holdingRepository;
    
    public Map<String, Object> getPortfolioAnalytics(Long portfolioId) {
        Map<String, Object> analytics = new HashMap<>();
        
        Optional<Portfolio> portfolioOpt = portfolioRepository.findById(portfolioId);
        if (portfolioOpt.isEmpty()) {
            throw new RuntimeException("Portfolio not found");
        }
        
        List<Holding> holdings = holdingRepository.findByPortfolioId(portfolioId);
        
        // Calculate basic metrics
        BigDecimal totalValue = BigDecimal.ZERO;
        BigDecimal totalCost = BigDecimal.ZERO;
        
        for (Holding holding : holdings) {
            totalValue = totalValue.add(holding.getCurrentValue());
            totalCost = totalCost.add(holding.getQuantity().multiply(holding.getAveragePrice()));
        }
        
        BigDecimal totalProfitLoss = totalValue.subtract(totalCost);
        BigDecimal returnPercentage = totalCost.compareTo(BigDecimal.ZERO) > 0 ?
            totalProfitLoss.divide(totalCost, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100)) :
            BigDecimal.ZERO;
        
        // Asset allocation
        List<Object[]> allocationData = holdingRepository.getAssetAllocation(portfolioId);
        Map<String, BigDecimal> allocation = new HashMap<>();
        for (Object[] data : allocationData) {
            String assetType = (String) data[0];
            BigDecimal value = (BigDecimal) data[1];
            BigDecimal percentage = totalValue.compareTo(BigDecimal.ZERO) > 0 ?
                value.divide(totalValue, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100)) :
                BigDecimal.ZERO;
            allocation.put(assetType, percentage);
        }
        
        // Risk metrics (simplified)
        BigDecimal volatility = calculateVolatility(holdings);
        BigDecimal sharpeRatio = calculateSharpeRatio(totalProfitLoss, volatility);
        
        analytics.put("totalValue", totalValue);
        analytics.put("totalCost", totalCost);
        analytics.put("totalProfitLoss", totalProfitLoss);
        analytics.put("returnPercentage", returnPercentage);
        analytics.put("holdingsCount", holdings.size());
        analytics.put("assetAllocation", allocation);
        analytics.put("volatility", volatility);
        analytics.put("sharpeRatio", sharpeRatio);
        analytics.put("diversificationScore", calculateDiversificationScore(allocation));
        
        return analytics;
    }
    
    private BigDecimal calculateVolatility(List<Holding> holdings) {
        // Simplified volatility calculation
        // In real implementation, use historical data
        return BigDecimal.valueOf(12.5); // Mock value
    }
    
    private BigDecimal calculateSharpeRatio(BigDecimal returns, BigDecimal volatility) {
        if (volatility.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        // Assuming risk-free rate of 2%
        BigDecimal riskFreeRate = BigDecimal.valueOf(2.0);
        return returns.subtract(riskFreeRate).divide(volatility, 2, RoundingMode.HALF_UP);
    }
    
    private BigDecimal calculateDiversificationScore(Map<String, BigDecimal> allocation) {
        if (allocation.isEmpty()) return BigDecimal.ZERO;
        
        // Herfindahl-Hirschman Index for diversification
        BigDecimal hhi = allocation.values().stream()
            .map(percent -> percent.pow(2))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        // Convert to diversification score (0-100)
        BigDecimal maxHhi = BigDecimal.valueOf(10000); // 100^2
        BigDecimal diversity = maxHhi.subtract(hhi)
            .divide(maxHhi, 4, RoundingMode.HALF_UP)
            .multiply(BigDecimal.valueOf(100));
        
        return diversity.max(BigDecimal.ZERO).min(BigDecimal.valueOf(100));
    }
}