package com.adsummarybeast.adsummarybeast.repository;

import com.adsummarybeast.adsummarybeast.model.Purchase;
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
public interface PurchaseRepository extends JpaRepository<Purchase, Long> {

    Optional<Purchase> findByStripeSessionId(String stripeSessionId);

    Optional<Purchase> findByPaymentProviderId(String paymentProviderId);

    Page<Purchase> findByOrganizationIdOrderByCreatedAtDesc(Long organizationId, Pageable pageable);

    Page<Purchase> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    List<Purchase> findByUserIdAndStatus(Long userId, String status);

    List<Purchase> findByOrganizationIdAndStatus(Long organizationId, String status);

    @Query("SELECT SUM(p.amountPaid) FROM Purchase p WHERE p.organizationId = :orgId AND p.status = 'COMPLETED'")
    BigDecimal getTotalRevenueByOrganization(@Param("orgId") Long organizationId);

    @Query("SELECT SUM(p.tokensGranted) FROM Purchase p WHERE p.organizationId = :orgId AND p.status = 'COMPLETED'")
    Integer getTotalTokensPurchasedByOrganization(@Param("orgId") Long organizationId);

    List<Purchase> findByCreatedAtBetweenAndStatus(LocalDateTime start, LocalDateTime end, String status);
}