package com.example.portfolio.repository;

import com.example.portfolio.model.Holding;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface HoldingRepository extends JpaRepository<Holding, Long> {
    List<Holding> findByPortfolioId(Long portfolioId);
    Optional<Holding> findByPortfolioIdAndAssetId(Long portfolioId, Long assetId);
    
    @Query("SELECT SUM(h.currentValue) FROM Holding h WHERE h.portfolio.id = :portfolioId")
    Double getTotalPortfolioValue(@Param("portfolioId") Long portfolioId);
    
    @Query("SELECT h.asset.assetType, SUM(h.currentValue) FROM Holding h WHERE h.portfolio.id = :portfolioId GROUP BY h.asset.assetType")
    List<Object[]> getAssetAllocation(@Param("portfolioId") Long portfolioId);
    
    @Query("SELECT COUNT(h) FROM Holding h WHERE h.portfolio.id = :portfolioId")
    Long countByPortfolioId(@Param("portfolioId") Long portfolioId);
}