package com.example.portfolio.repository;

import com.example.portfolio.model.Asset;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface AssetRepository extends JpaRepository<Asset, Long> {
    Optional<Asset> findBySymbol(String symbol);
    List<Asset> findByAssetType(String assetType);
    List<Asset> findBySector(String sector);
    
    @Query("SELECT a FROM Asset a WHERE a.symbol LIKE %:keyword% OR a.name LIKE %:keyword%")
    List<Asset> searchBySymbolOrName(@Param("keyword") String keyword);
}