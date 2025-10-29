// src/main/java/com/example/portfolio/controller/AssetController.java
package com.example.portfolio.controller;

import com.example.portfolio.model.Asset;
import com.example.portfolio.service.AssetService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/assets")
public class AssetController {
    
    @Autowired
    private AssetService assetService;
    
    @GetMapping
    public ResponseEntity<List<Asset>> getAllAssets() {
        try {
            List<Asset> assets = assetService.getAllAssets();
            return ResponseEntity.ok(assets);
        } catch (Exception e) {
            throw new RuntimeException("Error fetching assets: " + e.getMessage());
        }
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<?> getAssetById(@PathVariable Long id) {
        try {
            Optional<Asset> asset = assetService.getAssetById(id);
            if (asset.isPresent()) {
                return ResponseEntity.ok(asset.get());
            } else {
                Map<String, String> error = new HashMap<>();
                error.put("error", "Asset not found with id: " + id);
                return ResponseEntity.badRequest().body(error);
            }
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Error fetching asset: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PostMapping
    public ResponseEntity<?> createAsset(@RequestBody Asset asset) {
        try {
            // Validate required fields
            if (asset.getSymbol() == null || asset.getSymbol().trim().isEmpty()) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "Asset symbol is required");
                return ResponseEntity.badRequest().body(error);
            }
            if (asset.getName() == null || asset.getName().trim().isEmpty()) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "Asset name is required");
                return ResponseEntity.badRequest().body(error);
            }
            
            Asset createdAsset = assetService.createAsset(asset);
            return ResponseEntity.ok(createdAsset);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to create asset: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<?> updateAsset(@PathVariable Long id, @RequestBody Asset asset) {
        try {
            asset.setId(id);
            Asset updatedAsset = assetService.updateAsset(asset);
            return ResponseEntity.ok(updatedAsset);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to update asset: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteAsset(@PathVariable Long id) {
        try {
            assetService.deleteAsset(id);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Asset deleted successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to delete asset: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @GetMapping("/symbol/{symbol}")
    public ResponseEntity<?> getAssetBySymbol(@PathVariable String symbol) {
        try {
            Optional<Asset> asset = assetService.getAssetBySymbol(symbol);
            if (asset.isPresent()) {
                return ResponseEntity.ok(asset.get());
            } else {
                Map<String, String> error = new HashMap<>();
                error.put("error", "Asset not found with symbol: " + symbol);
                return ResponseEntity.badRequest().body(error);
            }
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Error fetching asset: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @GetMapping("/type/{assetType}")
    public ResponseEntity<List<Asset>> getAssetsByType(@PathVariable String assetType) {
        try {
            List<Asset> assets = assetService.getAssetsByType(assetType);
            return ResponseEntity.ok(assets);
        } catch (Exception e) {
            throw new RuntimeException("Error fetching assets by type: " + e.getMessage());
        }
    }
}