package com.example.portfolio.repository;

import com.example.portfolio.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByPortfolioId(Long portfolioId);
    List<Transaction> findByPortfolioIdAndTransactionType(Long portfolioId, String transactionType);
    
    @Query("SELECT t FROM Transaction t WHERE t.portfolio.id = :portfolioId ORDER BY t.transactionDate DESC")
    List<Transaction> findRecentTransactions(@Param("portfolioId") Long portfolioId);
    
    @Query("SELECT t FROM Transaction t WHERE t.portfolio.id = :portfolioId AND t.asset.id = :assetId ORDER BY t.transactionDate DESC")
    List<Transaction> findByPortfolioIdAndAssetId(@Param("portfolioId") Long portfolioId, @Param("assetId") Long assetId);
}