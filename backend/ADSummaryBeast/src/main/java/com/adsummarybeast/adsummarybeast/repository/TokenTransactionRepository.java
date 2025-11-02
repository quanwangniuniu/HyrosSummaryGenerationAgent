package com.adsummarybeast.adsummarybeast.repository;

import com.adsummarybeast.adsummarybeast.model.TokenTransaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;


import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TokenTransactionRepository extends JpaRepository<TokenTransaction, Long> {

    Page<TokenTransaction> findByWalletIdOrderByCreatedAtDesc(Long walletId, Pageable pageable);

    List<TokenTransaction> findByWalletIdAndCreatedAtBetween(
            Long walletId,
            LocalDateTime startDate,
            LocalDateTime endDate
    );

    @Query("SELECT SUM(tt.amount) FROM TokenTransaction tt WHERE tt.walletId = :walletId AND tt.txType = :type")
    BigDecimal sumAmountByWalletAndType(@Param("walletId") Long walletId, @Param("type") String type);

    @Query("SELECT tt FROM TokenTransaction tt WHERE tt.reference = :reference")
    Optional<TokenTransaction> findByReference(@Param("reference") String reference);

    @Query("SELECT COUNT(tt) FROM TokenTransaction tt WHERE tt.walletId = :walletId AND tt.txType = :type")
    Long countByWalletAndType(@Param("walletId") Long walletId, @Param("type") String type);
}