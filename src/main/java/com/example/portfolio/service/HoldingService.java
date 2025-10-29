// src/main/java/com/example/portfolio/service/HoldingService.java
package com.example.portfolio.service;

import com.example.portfolio.model.Holding;
import com.example.portfolio.repository.HoldingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class HoldingService {
    
    @Autowired
    private HoldingRepository holdingRepository;
    
    public Holding createHolding(Holding holding) {
        return holdingRepository.save(holding);
    }
    
    public List<Holding> getPortfolioHoldings(Long portfolioId) {
        return holdingRepository.findByPortfolioId(portfolioId);
    }
    
    public Optional<Holding> getHoldingById(Long id) {
        return holdingRepository.findById(id);
    }
    
    public Holding updateHolding(Holding holding) {
        return holdingRepository.save(holding);
    }
    
    public void deleteHolding(Long id) {
        holdingRepository.deleteById(id);
    }
    
    public List<Holding> getAllHoldings() {
        return holdingRepository.findAll();
    }
}