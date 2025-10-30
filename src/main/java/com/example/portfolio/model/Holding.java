package com.example.portfolio.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "holdings")
public class Holding {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "portfolio_id")
    private Portfolio portfolio;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "asset_id")
    private Asset asset;
    
    private BigDecimal quantity;
    
    private BigDecimal averagePrice;
    
    private BigDecimal currentValue;
    
    private BigDecimal unrealizedPL;
    
    private BigDecimal allocationPercentage;
    
    private LocalDateTime lastUpdated;
    
    public Holding() {
        this.lastUpdated = LocalDateTime.now();
    }
    
    public Holding(Portfolio portfolio, Asset asset, BigDecimal quantity, BigDecimal averagePrice) {
        this();
        this.portfolio = portfolio;
        this.asset = asset;
        this.quantity = quantity;
        this.averagePrice = averagePrice;
        calculateValues();
    }
    
    private void calculateValues() {
        if (quantity != null && asset != null && asset.getCurrentPrice() != null && averagePrice != null) {
            this.currentValue = quantity.multiply(asset.getCurrentPrice());
            BigDecimal costBasis = quantity.multiply(averagePrice);
            this.unrealizedPL = currentValue.subtract(costBasis);
        } else {
            // Set default values if any required field is null
            this.currentValue = BigDecimal.ZERO;
            this.unrealizedPL = BigDecimal.ZERO;
        }
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public Portfolio getPortfolio() { return portfolio; }
    public void setPortfolio(Portfolio portfolio) { this.portfolio = portfolio; }
    
    public Asset getAsset() { return asset; }
    public void setAsset(Asset asset) { 
        this.asset = asset; 
        calculateValues();
    }
    
    public BigDecimal getQuantity() { return quantity; }
    public void setQuantity(BigDecimal quantity) { 
        this.quantity = quantity; 
        calculateValues();
    }
    
    public BigDecimal getAveragePrice() { return averagePrice; }
    public void setAveragePrice(BigDecimal averagePrice) { 
        this.averagePrice = averagePrice; 
        calculateValues();
    }
    
    public BigDecimal getCurrentValue() { return currentValue; }
    public void setCurrentValue(BigDecimal currentValue) { this.currentValue = currentValue; }
    
    public BigDecimal getUnrealizedPL() { return unrealizedPL; }
    public void setUnrealizedPL(BigDecimal unrealizedPL) { this.unrealizedPL = unrealizedPL; }
    
    public BigDecimal getAllocationPercentage() { return allocationPercentage; }
    public void setAllocationPercentage(BigDecimal allocationPercentage) { this.allocationPercentage = allocationPercentage; }
    
    public LocalDateTime getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(LocalDateTime lastUpdated) { this.lastUpdated = lastUpdated; }
}