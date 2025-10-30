package com.example.portfolio.service;

import com.example.portfolio.model.Holding;
import com.example.portfolio.model.Portfolio;
import com.example.portfolio.model.Transaction;
import com.example.portfolio.repository.HoldingRepository;
import com.example.portfolio.repository.PortfolioRepository;
import com.example.portfolio.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AnalyticsService {
    
    @Autowired
    private PortfolioRepository portfolioRepository;
    
    @Autowired
    private HoldingRepository holdingRepository;
    
    @Autowired
    private TransactionRepository transactionRepository;
    
    public Map<String, Object> getPortfolioAnalytics(Long portfolioId) {
        Map<String, Object> analytics = new HashMap<>();
        
        Optional<Portfolio> portfolioOpt = portfolioRepository.findById(portfolioId);
        if (portfolioOpt.isEmpty()) {
            throw new RuntimeException("Portfolio not found with id: " + portfolioId);
        }
        
        Portfolio portfolio = portfolioOpt.get();
        List<Holding> holdings = holdingRepository.findByPortfolioId(portfolioId);
        List<Transaction> transactions = transactionRepository.findByPortfolioId(portfolioId);
        
        // Basic metrics
        PortfolioMetrics metrics = calculatePortfolioMetrics(holdings, transactions);
        
        // Advanced analytics
        Map<String, Object> advancedAnalytics = calculateAdvancedAnalytics(holdings, transactions, portfolio);
        
        // Performance data for charts
        Map<String, Object> performanceData = generatePerformanceData(portfolioId, transactions);
        
        analytics.putAll(metrics.toMap());
        analytics.putAll(advancedAnalytics);
        analytics.put("performanceData", performanceData);
        analytics.put("portfolioId", portfolioId);
        analytics.put("portfolioName", portfolio.getName());
        analytics.put("analysisDate", LocalDateTime.now());
        
        return analytics;
    }
    
    private PortfolioMetrics calculatePortfolioMetrics(List<Holding> holdings, List<Transaction> transactions) {
        BigDecimal totalValue = BigDecimal.ZERO;
        BigDecimal totalCost = BigDecimal.ZERO;
        BigDecimal totalInvested = BigDecimal.ZERO;
        BigDecimal realizedPL = BigDecimal.ZERO;
        
        // Calculate from holdings
        for (Holding holding : holdings) {
            if (holding.getCurrentValue() != null) {
                totalValue = totalValue.add(holding.getCurrentValue());
            }
            if (holding.getQuantity() != null && holding.getAveragePrice() != null) {
                BigDecimal cost = holding.getQuantity().multiply(holding.getAveragePrice());
                totalCost = totalCost.add(cost);
            }
        }
        
        // Calculate realized P&L from transactions
        realizedPL = calculateRealizedProfitLoss(transactions);
        
        // Total invested is the sum of all BUY transactions
        totalInvested = calculateTotalInvested(transactions);
        
        BigDecimal totalProfitLoss = totalValue.subtract(totalCost).add(realizedPL);
        BigDecimal returnPercentage = totalCost.compareTo(BigDecimal.ZERO) > 0 ?
            totalProfitLoss.divide(totalCost, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100)) :
            BigDecimal.ZERO;
        
        // Calculate daily change (simplified - in reality you'd compare with previous day)
        BigDecimal dailyChange = calculateDailyChange(holdings);
        BigDecimal dailyChangePercent = totalValue.compareTo(BigDecimal.ZERO) > 0 ?
            dailyChange.divide(totalValue, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100)) :
            BigDecimal.ZERO;
        
        return new PortfolioMetrics(
            totalValue, totalCost, totalInvested, totalProfitLoss, realizedPL,
            returnPercentage, dailyChange, dailyChangePercent, holdings.size()
        );
    }
    
    private BigDecimal calculateRealizedProfitLoss(List<Transaction> transactions) {
        // Group transactions by asset and calculate realized P&L
        // This is a simplified implementation
        Map<Long, List<Transaction>> transactionsByAsset = transactions.stream()
            .collect(Collectors.groupingBy(t -> t.getAsset().getId()));
        
        BigDecimal totalRealizedPL = BigDecimal.ZERO;
        
        for (List<Transaction> assetTransactions : transactionsByAsset.values()) {
            // Sort by date to implement FIFO
            assetTransactions.sort(Comparator.comparing(Transaction::getTransactionDate));
            
            // Simplified FIFO calculation
            BigDecimal remainingQuantity = BigDecimal.ZERO;
            BigDecimal averageCost = BigDecimal.ZERO;
            
            for (Transaction transaction : assetTransactions) {
                if ("BUY".equals(transaction.getTransactionType())) {
                    BigDecimal newTotalQuantity = remainingQuantity.add(transaction.getQuantity());
                    BigDecimal newTotalCost = averageCost.multiply(remainingQuantity)
                        .add(transaction.getTotalAmount());
                    
                    averageCost = newTotalCost.divide(newTotalQuantity, 4, RoundingMode.HALF_UP);
                    remainingQuantity = newTotalQuantity;
                    
                } else if ("SELL".equals(transaction.getTransactionType())) {
                    if (remainingQuantity.compareTo(transaction.getQuantity()) >= 0) {
                        BigDecimal realizedGain = transaction.getTotalAmount()
                            .subtract(averageCost.multiply(transaction.getQuantity()));
                        totalRealizedPL = totalRealizedPL.add(realizedGain);
                        remainingQuantity = remainingQuantity.subtract(transaction.getQuantity());
                    }
                }
            }
        }
        
        return totalRealizedPL;
    }
    
    private BigDecimal calculateTotalInvested(List<Transaction> transactions) {
        return transactions.stream()
            .filter(t -> "BUY".equals(t.getTransactionType()))
            .map(Transaction::getTotalAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    private BigDecimal calculateDailyChange(List<Holding> holdings) {
        // Simplified daily change calculation
        // In reality, you'd compare with previous day's values
        BigDecimal dailyChange = BigDecimal.ZERO;
        for (Holding holding : holdings) {
            if (holding.getUnrealizedPL() != null) {
                // Assume 0.1% daily change on unrealized P&L for demonstration
                BigDecimal holdingDailyChange = holding.getUnrealizedPL()
                    .multiply(BigDecimal.valueOf(0.001));
                dailyChange = dailyChange.add(holdingDailyChange);
            }
        }
        return dailyChange.setScale(2, RoundingMode.HALF_UP);
    }
    
    private Map<String, Object> calculateAdvancedAnalytics(List<Holding> holdings, 
                                                         List<Transaction> transactions, 
                                                         Portfolio portfolio) {
        Map<String, Object> advancedAnalytics = new HashMap<>();
        
        // Asset allocation
        List<Object[]> allocationData = holdingRepository.getAssetAllocation(portfolio.getId());
        Map<String, BigDecimal> allocation = new HashMap<>();
        
        // Convert Double to BigDecimal safely
        Double totalValueDouble = holdingRepository.getTotalPortfolioValue(portfolio.getId());
        BigDecimal totalValue = totalValueDouble != null ? 
            BigDecimal.valueOf(totalValueDouble) : BigDecimal.ZERO;
        
        if (totalValue.compareTo(BigDecimal.ZERO) > 0) {
            for (Object[] data : allocationData) {
                String assetType = (String) data[0];
                Double valueDouble = (Double) data[1];
                BigDecimal value = valueDouble != null ? BigDecimal.valueOf(valueDouble) : BigDecimal.ZERO;
                BigDecimal percentage = value.divide(totalValue, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
                allocation.put(assetType, percentage);
            }
        }
        
        // Risk metrics
        BigDecimal volatility = calculateVolatility(holdings, transactions);
        BigDecimal sharpeRatio = calculateSharpeRatio(holdings, volatility);
        BigDecimal beta = calculateBeta(holdings);
        BigDecimal alpha = calculateAlpha(holdings, beta);
        
        // Diversification score
        BigDecimal diversificationScore = calculateDiversificationScore(allocation);
        
        // Portfolio health indicators
        Map<String, Object> healthIndicators = calculateHealthIndicators(holdings, transactions);
        
        advancedAnalytics.put("assetAllocation", allocation);
        advancedAnalytics.put("volatility", volatility);
        advancedAnalytics.put("sharpeRatio", sharpeRatio);
        advancedAnalytics.put("beta", beta);
        advancedAnalytics.put("alpha", alpha);
        advancedAnalytics.put("diversificationScore", diversificationScore);
        advancedAnalytics.put("healthIndicators", healthIndicators);
        
        return advancedAnalytics;
    }
    
    private BigDecimal calculateVolatility(List<Holding> holdings, List<Transaction> transactions) {
        // Simplified volatility calculation based on asset types and weights
        // In reality, you'd use historical price data
        BigDecimal weightedVolatility = BigDecimal.ZERO;
        
        for (Holding holding : holdings) {
            if (holding.getCurrentValue() != null && holding.getAllocationPercentage() != null) {
                BigDecimal assetVolatility = getAssetTypeVolatility(holding.getAsset().getAssetType());
                BigDecimal weight = holding.getAllocationPercentage().divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
                weightedVolatility = weightedVolatility.add(assetVolatility.multiply(weight));
            }
        }
        
        return weightedVolatility.setScale(2, RoundingMode.HALF_UP);
    }
    
    private BigDecimal getAssetTypeVolatility(String assetType) {
        // Mock volatility values by asset type
        return switch (assetType) {
            case "STOCK" -> BigDecimal.valueOf(20.0);
            case "ETF" -> BigDecimal.valueOf(15.0);
            case "BOND" -> BigDecimal.valueOf(5.0);
            case "MUTUAL_FUND" -> BigDecimal.valueOf(12.0);
            case "CRYPTO" -> BigDecimal.valueOf(40.0);
            default -> BigDecimal.valueOf(10.0);
        };
    }
    
    private BigDecimal calculateSharpeRatio(List<Holding> holdings, BigDecimal volatility) {
        if (volatility.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        
        // Assume risk-free rate of 2% and portfolio return of 8% for demonstration
        BigDecimal riskFreeRate = BigDecimal.valueOf(2.0);
        BigDecimal portfolioReturn = BigDecimal.valueOf(8.0);
        
        return portfolioReturn.subtract(riskFreeRate)
            .divide(volatility, 2, RoundingMode.HALF_UP);
    }
    
    private BigDecimal calculateBeta(List<Holding> holdings) {
        // Simplified beta calculation
        // In reality, you'd compare portfolio returns to market returns
        return BigDecimal.valueOf(1.05); // Slightly aggressive portfolio
    }
    
    private BigDecimal calculateAlpha(List<Holding> holdings, BigDecimal beta) {
        // Simplified alpha calculation
        // Alpha = Portfolio Return - (Risk Free Rate + Beta * (Market Return - Risk Free Rate))
        BigDecimal portfolioReturn = BigDecimal.valueOf(8.0);
        BigDecimal riskFreeRate = BigDecimal.valueOf(2.0);
        BigDecimal marketReturn = BigDecimal.valueOf(7.0);
        
        BigDecimal expectedReturn = riskFreeRate.add(
            beta.multiply(marketReturn.subtract(riskFreeRate))
        );
        
        return portfolioReturn.subtract(expectedReturn);
    }
    
    private BigDecimal calculateDiversificationScore(Map<String, BigDecimal> allocation) {
        if (allocation.isEmpty()) return BigDecimal.ZERO;
        
        // Herfindahl-Hirschman Index for diversification
        BigDecimal hhi = allocation.values().stream()
            .map(percent -> percent.divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP))
            .map(weight -> weight.pow(2))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        // Convert to diversification score (0-100)
        // Perfect diversification score = 100 when HHI = 1/n
        BigDecimal perfectHhi = BigDecimal.ONE.divide(
            BigDecimal.valueOf(allocation.size()), 4, RoundingMode.HALF_UP
        );
        
        BigDecimal diversity = (perfectHhi.subtract(hhi))
            .divide(perfectHhi, 4, RoundingMode.HALF_UP)
            .multiply(BigDecimal.valueOf(100));
        
        return diversity.max(BigDecimal.ZERO).min(BigDecimal.valueOf(100))
            .setScale(1, RoundingMode.HALF_UP);
    }
    
    private Map<String, Object> calculateHealthIndicators(List<Holding> holdings, List<Transaction> transactions) {
        Map<String, Object> healthIndicators = new HashMap<>();
        
        // Concentration risk
        BigDecimal concentrationRisk = calculateConcentrationRisk(holdings);
        
        // Turnover ratio (simplified)
        BigDecimal turnoverRatio = calculateTurnoverRatio(holdings, transactions);
        
        // Cost efficiency
        BigDecimal costEfficiency = calculateCostEfficiency(transactions);
        
        // Performance consistency
        BigDecimal performanceConsistency = calculatePerformanceConsistency(holdings);
        
        healthIndicators.put("concentrationRisk", concentrationRisk);
        healthIndicators.put("turnoverRatio", turnoverRatio);
        healthIndicators.put("costEfficiency", costEfficiency);
        healthIndicators.put("performanceConsistency", performanceConsistency);
        healthIndicators.put("overallHealth", calculateOverallHealth(healthIndicators));
        
        return healthIndicators;
    }
    
    private BigDecimal calculateConcentrationRisk(List<Holding> holdings) {
        if (holdings.isEmpty()) return BigDecimal.ZERO;
        
        // Calculate if any single holding is too large (>20% of portfolio)
        long concentratedHoldings = holdings.stream()
            .filter(h -> h.getAllocationPercentage() != null && 
                        h.getAllocationPercentage().compareTo(BigDecimal.valueOf(20)) > 0)
            .count();
        
        BigDecimal riskScore = BigDecimal.valueOf(concentratedHoldings)
            .divide(BigDecimal.valueOf(holdings.size()), 2, RoundingMode.HALF_UP)
            .multiply(BigDecimal.valueOf(100));
        
        return BigDecimal.valueOf(100).subtract(riskScore); // Invert so higher is better
    }
    
    private BigDecimal calculateTurnoverRatio(List<Holding> holdings, List<Transaction> transactions) {
        // Simplified turnover calculation
        if (holdings.isEmpty()) return BigDecimal.ZERO;
        
        // Convert Double to BigDecimal safely
        Double totalValueDouble = holdingRepository.getTotalPortfolioValue(holdings.get(0).getPortfolio().getId());
        BigDecimal totalValue = totalValueDouble != null ? 
            BigDecimal.valueOf(totalValueDouble) : BigDecimal.ZERO;
            
        if (totalValue.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        
        // Sum of all transaction amounts (absolute value)
        BigDecimal totalTrading = transactions.stream()
            .map(Transaction::getTotalAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        return totalTrading.divide(totalValue, 4, RoundingMode.HALF_UP)
            .multiply(BigDecimal.valueOf(100))
            .setScale(1, RoundingMode.HALF_UP);
    }
    
    private BigDecimal calculateCostEfficiency(List<Transaction> transactions) {
        if (transactions.isEmpty()) return BigDecimal.valueOf(100);
        
        // Calculate average commission as percentage of transaction amount
        BigDecimal totalCommission = transactions.stream()
            .map(t -> t.getCommission() != null ? t.getCommission() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal totalAmount = transactions.stream()
            .map(Transaction::getTotalAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        if (totalAmount.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.valueOf(100);
        }
        
        BigDecimal commissionRatio = totalCommission.divide(totalAmount, 4, RoundingMode.HALF_UP)
            .multiply(BigDecimal.valueOf(100));
        
        // Higher score for lower commission ratio
        return BigDecimal.valueOf(100).subtract(commissionRatio.multiply(BigDecimal.valueOf(10)))
            .max(BigDecimal.ZERO);
    }
    
    private BigDecimal calculatePerformanceConsistency(List<Holding> holdings) {
        if (holdings.isEmpty()) return BigDecimal.ZERO;
        
        // Count holdings with positive unrealized P&L
        long profitableHoldings = holdings.stream()
            .filter(h -> h.getUnrealizedPL() != null && h.getUnrealizedPL().compareTo(BigDecimal.ZERO) > 0)
            .count();
        
        return BigDecimal.valueOf(profitableHoldings)
            .divide(BigDecimal.valueOf(holdings.size()), 2, RoundingMode.HALF_UP)
            .multiply(BigDecimal.valueOf(100));
    }
    
    private BigDecimal calculateOverallHealth(Map<String, Object> healthIndicators) {
        BigDecimal concentrationRisk = (BigDecimal) healthIndicators.get("concentrationRisk");
        BigDecimal costEfficiency = (BigDecimal) healthIndicators.get("costEfficiency");
        BigDecimal performanceConsistency = (BigDecimal) healthIndicators.get("performanceConsistency");
        
        // Simple weighted average
        return concentrationRisk.multiply(BigDecimal.valueOf(0.4))
            .add(costEfficiency.multiply(BigDecimal.valueOf(0.3)))
            .add(performanceConsistency.multiply(BigDecimal.valueOf(0.3)))
            .setScale(1, RoundingMode.HALF_UP);
    }
    
    private Map<String, Object> generatePerformanceData(Long portfolioId, List<Transaction> transactions) {
        Map<String, Object> performanceData = new HashMap<>();
        
        // Generate mock performance data for different time periods
        performanceData.put("daily", generateTimeSeriesData(30, 10000, 0.02));
        performanceData.put("weekly", generateTimeSeriesData(52, 10000, 0.05));
        performanceData.put("monthly", generateTimeSeriesData(36, 10000, 0.08));
        performanceData.put("yearly", generateTimeSeriesData(5, 10000, 0.10));
        
        return performanceData;
    }
    
    private List<BigDecimal> generateTimeSeriesData(int periods, double startValue, double volatility) {
        List<BigDecimal> data = new ArrayList<>();
        Random random = new Random();
        double value = startValue;
        
        for (int i = 0; i < periods; i++) {
            // Random walk with drift
            double change = (random.nextDouble() - 0.5) * 2 * volatility;
            value = value * (1 + change);
            data.add(BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP));
        }
        
        return data;
    }
    
    // Portfolio Metrics DTO
    private static class PortfolioMetrics {
        private final BigDecimal totalValue;
        private final BigDecimal totalCost;
        private final BigDecimal totalInvested;
        private final BigDecimal totalProfitLoss;
        private final BigDecimal realizedPL;
        private final BigDecimal returnPercentage;
        private final BigDecimal dailyChange;
        private final BigDecimal dailyChangePercent;
        private final int holdingsCount;
        
        public PortfolioMetrics(BigDecimal totalValue, BigDecimal totalCost, BigDecimal totalInvested,
                              BigDecimal totalProfitLoss, BigDecimal realizedPL, BigDecimal returnPercentage,
                              BigDecimal dailyChange, BigDecimal dailyChangePercent, int holdingsCount) {
            this.totalValue = totalValue;
            this.totalCost = totalCost;
            this.totalInvested = totalInvested;
            this.totalProfitLoss = totalProfitLoss;
            this.realizedPL = realizedPL;
            this.returnPercentage = returnPercentage;
            this.dailyChange = dailyChange;
            this.dailyChangePercent = dailyChangePercent;
            this.holdingsCount = holdingsCount;
        }
        
        public Map<String, Object> toMap() {
            Map<String, Object> map = new HashMap<>();
            map.put("totalValue", totalValue);
            map.put("totalCost", totalCost);
            map.put("totalInvested", totalInvested);
            map.put("totalProfitLoss", totalProfitLoss);
            map.put("realizedPL", realizedPL);
            map.put("returnPercentage", returnPercentage);
            map.put("dailyChange", dailyChange);
            map.put("dailyChangePercent", dailyChangePercent);
            map.put("holdingsCount", holdingsCount);
            return map;
        }
    }
    
    // Public method to get comprehensive portfolio report
    public Map<String, Object> generateComprehensiveReport(Long portfolioId) {
        Map<String, Object> report = new HashMap<>();
        
        Map<String, Object> analytics = getPortfolioAnalytics(portfolioId);
        List<Transaction> transactions = transactionRepository.findByPortfolioId(portfolioId);
        List<Holding> holdings = holdingRepository.findByPortfolioId(portfolioId);
        
        report.put("analytics", analytics);
        report.put("transactionSummary", generateTransactionSummary(transactions));
        report.put("holdingDetails", generateHoldingDetails(holdings));
        report.put("riskAssessment", generateRiskAssessment(analytics));
        report.put("recommendations", generateRecommendations(analytics));
        report.put("reportGenerated", LocalDateTime.now());
        
        return report;
    }
    
    private Map<String, Object> generateTransactionSummary(List<Transaction> transactions) {
        Map<String, Object> summary = new HashMap<>();
        
        long totalTransactions = transactions.size();
        long buyTransactions = transactions.stream()
            .filter(t -> "BUY".equals(t.getTransactionType()))
            .count();
        long sellTransactions = transactions.stream()
            .filter(t -> "SELL".equals(t.getTransactionType()))
            .count();
        
        BigDecimal totalVolume = transactions.stream()
            .map(Transaction::getTotalAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        summary.put("totalTransactions", totalTransactions);
        summary.put("buyTransactions", buyTransactions);
        summary.put("sellTransactions", sellTransactions);
        summary.put("totalVolume", totalVolume);
        summary.put("averageTransactionSize", 
            totalVolume.divide(BigDecimal.valueOf(totalTransactions), 2, RoundingMode.HALF_UP));
        
        return summary;
    }
    
    private List<Map<String, Object>> generateHoldingDetails(List<Holding> holdings) {
        return holdings.stream()
            .map(holding -> {
                Map<String, Object> detail = new HashMap<>();
                detail.put("assetName", holding.getAsset().getName());
                detail.put("symbol", holding.getAsset().getSymbol());
                detail.put("quantity", holding.getQuantity());
                detail.put("averagePrice", holding.getAveragePrice());
                detail.put("currentPrice", holding.getAsset().getCurrentPrice());
                detail.put("currentValue", holding.getCurrentValue());
                detail.put("unrealizedPL", holding.getUnrealizedPL());
                detail.put("allocation", holding.getAllocationPercentage());
                return detail;
            })
            .collect(Collectors.toList());
    }
    
    private Map<String, Object> generateRiskAssessment(Map<String, Object> analytics) {
        Map<String, Object> assessment = new HashMap<>();
        
        BigDecimal volatility = (BigDecimal) analytics.get("volatility");
        BigDecimal diversificationScore = (BigDecimal) analytics.get("diversificationScore");
        
        String riskLevel = "LOW";
        if (volatility != null && volatility.compareTo(BigDecimal.valueOf(15)) > 0) {
            riskLevel = "HIGH";
        } else if (volatility != null && volatility.compareTo(BigDecimal.valueOf(8)) > 0) {
            riskLevel = "MEDIUM";
        }
        
        assessment.put("riskLevel", riskLevel);
        assessment.put("volatilityAssessment", 
            volatility != null && volatility.compareTo(BigDecimal.valueOf(10)) > 0 ? 
            "Above average volatility" : "Below average volatility");
        assessment.put("diversificationAssessment", 
            diversificationScore != null && diversificationScore.compareTo(BigDecimal.valueOf(70)) > 0 ?
            "Well diversified" : "Consider diversifying further");
        
        return assessment;
    }
    
    // FIXED: Removed duplicate variable declaration
    private List<String> generateRecommendations(Map<String, Object> analytics) {
        List<String> recommendations = new ArrayList<>();
        
        BigDecimal diversificationScore = (BigDecimal) analytics.get("diversificationScore");
        
        // Get health indicators safely - only declare once
        Map<String, Object> healthIndicators = null;
        Object advancedAnalyticsObj = analytics.get("advancedAnalytics");
        if (advancedAnalyticsObj instanceof Map) {
            Map<String, Object> advancedAnalytics = (Map<String, Object>) advancedAnalyticsObj;
            Object healthIndicatorsObj = advancedAnalytics.get("healthIndicators");
            if (healthIndicatorsObj instanceof Map) {
                healthIndicators = (Map<String, Object>) healthIndicatorsObj;
            }
        }
        
        BigDecimal turnoverRatio = BigDecimal.ZERO;
        BigDecimal costEfficiency = BigDecimal.ZERO;
        
        if (healthIndicators != null) {
            turnoverRatio = (BigDecimal) healthIndicators.get("turnoverRatio");
            costEfficiency = (BigDecimal) healthIndicators.get("costEfficiency");
        }
        
        if (diversificationScore != null && diversificationScore.compareTo(BigDecimal.valueOf(70)) < 0) {
            recommendations.add("Consider diversifying your portfolio across more asset classes");
        }
        
        if (turnoverRatio != null && turnoverRatio.compareTo(BigDecimal.valueOf(50)) > 0) {
            recommendations.add("High turnover ratio detected. Consider longer holding periods to reduce trading costs");
        }
        
        if (costEfficiency != null && costEfficiency.compareTo(BigDecimal.valueOf(80)) < 0) {
            recommendations.add("Review trading costs and consider cost-efficient investment vehicles");
        }
        
        if (recommendations.isEmpty()) {
            recommendations.add("Portfolio appears well-balanced. Continue with current strategy");
        }
        
        return recommendations;
    }
}