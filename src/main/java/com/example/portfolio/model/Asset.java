package com.example.portfolio.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "assets")
public class Asset {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true)
    private String symbol;
    
    private String name;
    
    private String assetType;
    
    private BigDecimal currentPrice;
    
    private String currency;
    
    private String sector;
    
    private LocalDateTime lastUpdated;
    
    public Asset() {
        this.lastUpdated = LocalDateTime.now();
    }
    
    public Asset(String symbol, String name, String assetType, BigDecimal currentPrice, String currency, String sector) {
        this();
        this.symbol = symbol;
        this.name = name;
        this.assetType = assetType;
        this.currentPrice = currentPrice;
        this.currency = currency;
        this.sector = sector;
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getSymbol() { return symbol; }
    public void setSymbol(String symbol) { this.symbol = symbol; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getAssetType() { return assetType; }
    public void setAssetType(String assetType) { this.assetType = assetType; }
    public BigDecimal getCurrentPrice() { return currentPrice; }
    public void setCurrentPrice(BigDecimal currentPrice) { this.currentPrice = currentPrice; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public String getSector() { return sector; }
    public void setSector(String sector) { this.sector = sector; }
    public LocalDateTime getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(LocalDateTime lastUpdated) { this.lastUpdated = lastUpdated; }
}