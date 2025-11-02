package com.adsummarybeast.adsummarybeast.repository;

import com.adsummarybeast.adsummarybeast.model.TokenWallet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.persistence.LockModeType;
import java.util.Optional;
import java.util.List;

@Repository
public interface TokenWalletRepository extends JpaRepository<TokenWallet, Long> {

    Optional<TokenWallet> findByUserIdAndOrganizationId(Long userId, Long organizationId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT tw FROM TokenWallet tw WHERE tw.walletId = :walletId")
    Optional<TokenWallet> findByIdWithLock(@Param("walletId") Long walletId);

    List<TokenWallet> findByOrganizationId(Long organizationId);

    @Query("SELECT tw FROM TokenWallet tw WHERE tw.organizationId = :orgId ORDER BY tw.balance DESC")
    List<TokenWallet> findTopWalletsByOrganization(@Param("orgId") Long organizationId);
}