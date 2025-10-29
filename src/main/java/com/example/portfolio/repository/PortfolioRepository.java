package com.example.portfolio.repository;

import com.example.portfolio.model.Portfolio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface PortfolioRepository extends JpaRepository<Portfolio, Long> {
    List<Portfolio> findByUserId(Long userId);
    
    @Query("SELECT p FROM Portfolio p LEFT JOIN FETCH p.holdings WHERE p.id = :portfolioId")
    Optional<Portfolio> findByIdWithHoldings(@Param("portfolioId") Long portfolioId);
    
    @Query("SELECT p FROM Portfolio p LEFT JOIN FETCH p.transactions WHERE p.id = :portfolioId")
    Optional<Portfolio> findByIdWithTransactions(@Param("portfolioId") Long portfolioId);
}