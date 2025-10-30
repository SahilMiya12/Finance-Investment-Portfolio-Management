// src/main/java/com/example/portfolio/controller/MarketDataController.java
package com.example.portfolio.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@RestController
@RequestMapping("/api/market")
public class MarketDataController {
    
    private Random random = new Random();
    
    @GetMapping("/overview")
    public Map<String, Object> getMarketOverview() {
        Map<String, Object> overview = new HashMap<>();
        
        // Generate realistic-looking market data with small random changes
        overview.put("sp500", generateMarketData(4780.35));
        overview.put("nasdaq", generateMarketData(16835.25));
        overview.put("dowjones", generateMarketData(37592.98));
        overview.put("timestamp", java.time.LocalDateTime.now().toString());
        
        return overview;
    }
    
    private Map<String, Object> generateMarketData(double basePrice) {
        Map<String, Object> data = new HashMap<>();
        
        // Small random change between -0.5% and +0.5%
        double changePercent = (random.nextDouble() - 0.5) / 100;
        double change = basePrice * changePercent;
        double currentPrice = basePrice + change;
        
        data.put("price", Math.round(currentPrice * 100.0) / 100.0);
        data.put("change", Math.round(change * 100.0) / 100.0);
        data.put("changePercent", Math.round(changePercent * 10000.0) / 100.0);
        
        return data;
    }
}