package com.adsummarybeast.adsummarybeast.service;

import com.adsummarybeast.adsummarybeast.model.TokenWallet;
import com.adsummarybeast.adsummarybeast.model.TokenTransaction;
import com.adsummarybeast.adsummarybeast.repository.TokenWalletRepository;
import com.adsummarybeast.adsummarybeast.repository.TokenTransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class TokenWalletService {

    @Autowired
    private TokenWalletRepository walletRepository;

    @Autowired
    private TokenTransactionRepository transactionRepository;

    @Autowired
    private AuditService auditService;

    /**
     * Create or get a wallet
     */
    @Transactional
    public TokenWallet createOrGetWallet(Long userId, Long organizationId) {
        Optional<TokenWallet> existing = walletRepository
                .findByUserIdAndOrganizationId(userId, organizationId);

        if (existing.isPresent()) {
            return existing.get();
        }

        TokenWallet wallet = new TokenWallet(userId, organizationId);
        wallet = walletRepository.save(wallet);

        // Log audit event
        Map<String, Object> details = new HashMap<>();
        details.put("wallet_id", wallet.getWalletId());
        details.put("user_id", userId);
        details.put("organization_id", organizationId);
        auditService.logEvent("WALLET_CREATE", userId, organizationId, details, null);

        return wallet;
    }

    /**
     * Add tokens (supports purchases, rewards, etc.)
     */
    @Transactional
    public TokenTransaction addTokens(Long walletId, BigDecimal amount, String txType,
                                      String reference, Map<String, Object> metadata) {
        // Use pessimistic lock to prevent concurrency issues
        TokenWallet wallet = walletRepository.findByIdWithLock(walletId)
                .orElseThrow(() -> new EntityNotFoundException("Wallet not found: " + walletId));

        BigDecimal newBalance = wallet.getBalance().add(amount);
        if (newBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalStateException("Insufficient balance");
        }

        wallet.setBalance(newBalance);
        wallet = walletRepository.save(wallet);

        // Create transaction record
        TokenTransaction transaction = new TokenTransaction(walletId, txType, amount, reference);
        transaction.setMetadata(metadata);
        transaction = transactionRepository.save(transaction);

        // Log audit event
        Map<String, Object> auditDetails = new HashMap<>();
        auditDetails.put("wallet_id", walletId);
        auditDetails.put("amount", amount.toString());
        auditDetails.put("type", txType);
        auditDetails.put("reference", reference);
        auditDetails.put("new_balance", newBalance.toString());

        auditService.logEvent("TOKEN_TRANSACTION",
                wallet.getUserId(),
                wallet.getOrganizationId(),
                auditDetails, null);

        return transaction;
    }

    /**
     * Consume tokens
     */
    @Transactional
    public boolean consumeTokens(Long walletId, BigDecimal amount, String reason, String referenceId) {
        try {
            TokenWallet wallet = walletRepository.findById(walletId)
                    .orElseThrow(() -> new EntityNotFoundException("Wallet not found"));

            if (wallet.getBalance().compareTo(amount) < 0) {
                return false; // Insufficient balance
            }

            Map<String, Object> metadata = new HashMap<>();
            metadata.put("reason", reason);
            metadata.put("timestamp", LocalDateTime.now().toString());

            addTokens(walletId, amount.negate(), "CONSUME", referenceId, metadata);
            return true;
        } catch (IllegalStateException e) {
            return false;
        }
    }

    /**
     * Get wallet balance
     */
    @Transactional(readOnly = true)
    public BigDecimal getBalance(Long walletId) {
        return walletRepository.findById(walletId)
                .map(TokenWallet::getBalance)
                .orElse(BigDecimal.ZERO);
    }

    /**
     * Get transaction history
     */
    @Transactional(readOnly = true)
    public Page<TokenTransaction> getTransactionHistory(Long walletId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return transactionRepository.findByWalletIdOrderByCreatedAtDesc(walletId, pageable);
    }

    /**
     * Get all wallets in an organization
     */
    @Transactional(readOnly = true)
    public List<TokenWallet> getOrganizationWallets(Long organizationId) {
        return walletRepository.findByOrganizationId(organizationId);
    }

    /**
     * Get transaction statistics
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getTransactionStats(Long walletId) {
        Map<String, Object> stats = new HashMap<>();

        BigDecimal totalPurchased = transactionRepository.sumAmountByWalletAndType(walletId, "PURCHASE");
        BigDecimal totalConsumed = transactionRepository.sumAmountByWalletAndType(walletId, "CONSUME");
        Long purchaseCount = transactionRepository.countByWalletAndType(walletId, "PURCHASE");
        Long consumeCount = transactionRepository.countByWalletAndType(walletId, "CONSUME");

        stats.put("total_purchased", totalPurchased != null ? totalPurchased : BigDecimal.ZERO);
        stats.put("total_consumed", totalConsumed != null ? totalConsumed.abs() : BigDecimal.ZERO);
        stats.put("purchase_count", purchaseCount);
        stats.put("consume_count", consumeCount);
        stats.put("current_balance", getBalance(walletId));

        return stats;
    }
}