// src/main/java/com/example/portfolio/service/AssetService.java
package com.example.portfolio.service;

import com.example.portfolio.model.Asset;
import com.example.portfolio.repository.AssetRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class AssetService {
    
    @Autowired
    private AssetRepository assetRepository;
    
    public Asset createAsset(Asset asset) {
        return assetRepository.save(asset);
    }
    
    public List<Asset> getAllAssets() {
        return assetRepository.findAll();
    }
    
    public Optional<Asset> getAssetById(Long id) {
        return assetRepository.findById(id);
    }
    
    public Optional<Asset> getAssetBySymbol(String symbol) {
        return assetRepository.findBySymbol(symbol);
    }
    
    public List<Asset> getAssetsByType(String assetType) {
        return assetRepository.findByAssetType(assetType);
    }
    
    public Asset updateAsset(Asset asset) {
        return assetRepository.save(asset);
    }
    
    public void deleteAsset(Long id) {
        assetRepository.deleteById(id);
    }
}