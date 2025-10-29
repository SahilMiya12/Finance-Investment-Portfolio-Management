package com.example.portfolio.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/market")
public class MarketDataController {
    
    @GetMapping("/overview")
    public ResponseEntity<Map<String, Object>> getMarketOverview() {
        Map<String, Object> overview = Map.of(
            "sp500", Map.of("price", 4780.35, "change", 12.45, "changePercent", 0.26),
            "nasdaq", Map.of("price", 16835.25, "change", 45.67, "changePercent", 0.27),
            "dowjones", Map.of("price", 37592.98, "change", -23.45, "changePercent", -0.06)
        );
        return ResponseEntity.ok(overview);
    }
}