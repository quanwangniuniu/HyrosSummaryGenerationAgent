package com.adsummarybeast.adsummarybeast.service;

import com.adsummarybeast.adsummarybeast.model.TokenWallet;
import com.adsummarybeast.adsummarybeast.model.TokenTransaction;
import com.adsummarybeast.adsummarybeast.repository.TokenWalletRepository;
import com.adsummarybeast.adsummarybeast.repository.TokenTransactionRepository;
import com.adsummarybeast.adsummarybeast.service.AuditService;
import com.adsummarybeast.adsummarybeast.service.TokenWalletService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import javax.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TokenWalletServiceTest {

    @Mock
    private TokenWalletRepository walletRepository;

    @Mock
    private TokenTransactionRepository transactionRepository;

    @Mock
    private AuditService auditService;

    @InjectMocks
    private TokenWalletService tokenWalletService;

    private TokenWallet testWallet;
    private TokenTransaction testTransaction;
    private final Long TEST_USER_ID = 1L;
    private final Long TEST_ORG_ID = 2L;
    private final Long TEST_WALLET_ID = 3L;

    @BeforeEach
    void setUp() {
        testWallet = new TokenWallet(TEST_USER_ID, TEST_ORG_ID);
        testWallet.setWalletId(TEST_WALLET_ID);
        testWallet.setBalance(new BigDecimal("100.00"));

        testTransaction = new TokenTransaction(TEST_WALLET_ID, "PURCHASE", new BigDecimal("50.00"), "ref_123");
        testTransaction.setTxId(1L);
    }

    // ========== createOrGetWallet Tests ==========

    @Test
    void createOrGetWallet_existingWallet_returnsExisting() {
        // Given
        when(walletRepository.findByUserIdAndOrganizationId(TEST_USER_ID, TEST_ORG_ID))
                .thenReturn(Optional.of(testWallet));

        // When
        TokenWallet result = tokenWalletService.createOrGetWallet(TEST_USER_ID, TEST_ORG_ID);

        // Then
        assertSame(testWallet, result);
        verify(walletRepository).findByUserIdAndOrganizationId(TEST_USER_ID, TEST_ORG_ID);
        verify(walletRepository, never()).save(any(TokenWallet.class));
        verify(auditService, never()).logEvent(anyString(), anyLong(), anyLong(), anyMap(), any());
    }

    @Test
    void createOrGetWallet_newWallet_createsAndReturnsNew() {
        // Given
        when(walletRepository.findByUserIdAndOrganizationId(TEST_USER_ID, TEST_ORG_ID))
                .thenReturn(Optional.empty());
        when(walletRepository.save(any(TokenWallet.class))).thenReturn(testWallet);

        // When
        TokenWallet result = tokenWalletService.createOrGetWallet(TEST_USER_ID, TEST_ORG_ID);

        // Then
        assertSame(testWallet, result);
        verify(walletRepository).findByUserIdAndOrganizationId(TEST_USER_ID, TEST_ORG_ID);
        
        ArgumentCaptor<TokenWallet> walletCaptor = ArgumentCaptor.forClass(TokenWallet.class);
        verify(walletRepository).save(walletCaptor.capture());
        TokenWallet savedWallet = walletCaptor.getValue();
        assertEquals(TEST_USER_ID, savedWallet.getUserId());
        assertEquals(TEST_ORG_ID, savedWallet.getOrganizationId());
        assertEquals(BigDecimal.ZERO, savedWallet.getBalance());

        // Verify audit log
        @SuppressWarnings("unchecked")
        ArgumentCaptor<Map<String, Object>> auditDetailsCaptor = ArgumentCaptor.forClass(Map.class);
        verify(auditService).logEvent(eq("WALLET_CREATE"), eq(TEST_USER_ID), eq(TEST_ORG_ID), 
                auditDetailsCaptor.capture(), isNull());
        
        Map<String, Object> auditDetails = auditDetailsCaptor.getValue();
        assertEquals(TEST_WALLET_ID, auditDetails.get("wallet_id"));
        assertEquals(TEST_USER_ID, auditDetails.get("user_id"));
        assertEquals(TEST_ORG_ID, auditDetails.get("organization_id"));
    }

    // ========== addTokens Tests ==========

    @Test
    void addTokens_successfulAddition_updatesBalanceAndCreatesTransaction() {
        // Given
        BigDecimal amount = new BigDecimal("25.00");
        String txType = "PURCHASE";
        String reference = "purchase_123";
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("source", "stripe");

        when(walletRepository.findByIdWithLock(TEST_WALLET_ID)).thenReturn(Optional.of(testWallet));
        when(walletRepository.save(any(TokenWallet.class))).thenReturn(testWallet);
        when(transactionRepository.save(any(TokenTransaction.class))).thenReturn(testTransaction);

        // When
        TokenTransaction result = tokenWalletService.addTokens(TEST_WALLET_ID, amount, txType, reference, metadata);

        // Then
        assertSame(testTransaction, result);
        
        // Verify wallet balance was updated
        ArgumentCaptor<TokenWallet> walletCaptor = ArgumentCaptor.forClass(TokenWallet.class);
        verify(walletRepository).save(walletCaptor.capture());
        TokenWallet updatedWallet = walletCaptor.getValue();
        assertEquals(new BigDecimal("125.00"), updatedWallet.getBalance());

        // Verify transaction was created
        ArgumentCaptor<TokenTransaction> transactionCaptor = ArgumentCaptor.forClass(TokenTransaction.class);
        verify(transactionRepository).save(transactionCaptor.capture());
        TokenTransaction savedTransaction = transactionCaptor.getValue();
        assertEquals(TEST_WALLET_ID, savedTransaction.getWalletId());
        assertEquals(txType, savedTransaction.getTxType());
        assertEquals(amount, savedTransaction.getAmount());
        assertEquals(reference, savedTransaction.getReference());
        assertEquals(metadata, savedTransaction.getMetadata());

        // Verify audit log
        @SuppressWarnings("unchecked")
        ArgumentCaptor<Map<String, Object>> auditDetailsCaptor = ArgumentCaptor.forClass(Map.class);
        verify(auditService).logEvent(eq("TOKEN_TRANSACTION"), eq(TEST_USER_ID), eq(TEST_ORG_ID), 
                auditDetailsCaptor.capture(), isNull());
        
        Map<String, Object> auditDetails = auditDetailsCaptor.getValue();
        assertEquals(TEST_WALLET_ID, auditDetails.get("wallet_id"));
        assertEquals(amount.toString(), auditDetails.get("amount"));
        assertEquals(txType, auditDetails.get("type"));
        assertEquals(reference, auditDetails.get("reference"));
        assertEquals("125.00", auditDetails.get("new_balance"));
    }

    @Test
    void addTokens_negativeAmount_throwsException() {
        // Given
        BigDecimal negativeAmount = new BigDecimal("-150.00"); // More than wallet balance (100.00)
        when(walletRepository.findByIdWithLock(TEST_WALLET_ID)).thenReturn(Optional.of(testWallet));

        // When & Then
        assertThrows(IllegalStateException.class, () -> 
                tokenWalletService.addTokens(TEST_WALLET_ID, negativeAmount, "CONSUME", "ref", null));
        
        verify(walletRepository, never()).save(any(TokenWallet.class));
        verify(transactionRepository, never()).save(any(TokenTransaction.class));
    }

    @Test
    void addTokens_walletNotFound_throwsException() {
        // Given
        when(walletRepository.findByIdWithLock(TEST_WALLET_ID)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(EntityNotFoundException.class, () -> 
                tokenWalletService.addTokens(TEST_WALLET_ID, new BigDecimal("10.00"), "PURCHASE", "ref", null));
        
        verify(walletRepository, never()).save(any(TokenWallet.class));
        verify(transactionRepository, never()).save(any(TokenTransaction.class));
    }

    // ========== consumeTokens Tests ==========

    @Test
    void consumeTokens_sufficientBalance_returnsTrue() {
        // Given
        BigDecimal amount = new BigDecimal("30.00");
        String reason = "summary_generation";
        String referenceId = "summary_123";

        when(walletRepository.findById(TEST_WALLET_ID)).thenReturn(Optional.of(testWallet));
        when(walletRepository.findByIdWithLock(TEST_WALLET_ID)).thenReturn(Optional.of(testWallet));
        when(walletRepository.save(any(TokenWallet.class))).thenReturn(testWallet);
        when(transactionRepository.save(any(TokenTransaction.class))).thenReturn(testTransaction);

        // When
        boolean result = tokenWalletService.consumeTokens(TEST_WALLET_ID, amount, reason, referenceId);

        // Then
        assertTrue(result);
        
        // Verify the consume transaction was created with negative amount
        ArgumentCaptor<TokenTransaction> transactionCaptor = ArgumentCaptor.forClass(TokenTransaction.class);
        verify(transactionRepository).save(transactionCaptor.capture());
        TokenTransaction savedTransaction = transactionCaptor.getValue();
        assertEquals(TEST_WALLET_ID, savedTransaction.getWalletId());
        assertEquals("CONSUME", savedTransaction.getTxType());
        assertEquals(amount.negate(), savedTransaction.getAmount());
        assertEquals(referenceId, savedTransaction.getReference());
        assertTrue(savedTransaction.getMetadata().containsKey("reason"));
        assertTrue(savedTransaction.getMetadata().containsKey("timestamp"));
    }

    @Test
    void consumeTokens_insufficientBalance_returnsFalse() {
        // Given
        BigDecimal amount = new BigDecimal("150.00"); // More than wallet balance
        when(walletRepository.findById(TEST_WALLET_ID)).thenReturn(Optional.of(testWallet));

        // When
        boolean result = tokenWalletService.consumeTokens(TEST_WALLET_ID, amount, "reason", "ref");

        // Then
        assertFalse(result);
        verify(walletRepository, never()).save(any(TokenWallet.class));
        verify(transactionRepository, never()).save(any(TokenTransaction.class));
    }

    @Test
    void consumeTokens_walletNotFound_throwsException() {
        // Given
        when(walletRepository.findById(TEST_WALLET_ID)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(EntityNotFoundException.class, () -> 
                tokenWalletService.consumeTokens(TEST_WALLET_ID, new BigDecimal("10.00"), "reason", "ref"));
        
        verify(walletRepository, never()).save(any(TokenWallet.class));
        verify(transactionRepository, never()).save(any(TokenTransaction.class));
    }

    // ========== getBalance Tests ==========

    @Test
    void getBalance_walletExists_returnsBalance() {
        // Given
        when(walletRepository.findById(TEST_WALLET_ID)).thenReturn(Optional.of(testWallet));

        // When
        BigDecimal result = tokenWalletService.getBalance(TEST_WALLET_ID);

        // Then
        assertEquals(new BigDecimal("100.00"), result);
    }

    @Test
    void getBalance_walletNotFound_returnsZero() {
        // Given
        when(walletRepository.findById(TEST_WALLET_ID)).thenReturn(Optional.empty());

        // When
        BigDecimal result = tokenWalletService.getBalance(TEST_WALLET_ID);

        // Then
        assertEquals(BigDecimal.ZERO, result);
    }

    // ========== getTransactionHistory Tests ==========

    @Test
    void getTransactionHistory_returnsPagedTransactions() {
        // Given
        List<TokenTransaction> transactions = Arrays.asList(testTransaction);
        Page<TokenTransaction> page = new PageImpl<>(transactions);
        Pageable pageable = PageRequest.of(0, 10);

        when(transactionRepository.findByWalletIdOrderByCreatedAtDesc(TEST_WALLET_ID, pageable))
                .thenReturn(page);

        // When
        Page<TokenTransaction> result = tokenWalletService.getTransactionHistory(TEST_WALLET_ID, 0, 10);

        // Then
        assertSame(page, result);
        verify(transactionRepository).findByWalletIdOrderByCreatedAtDesc(TEST_WALLET_ID, pageable);
    }

    // ========== getOrganizationWallets Tests ==========

    @Test
    void getOrganizationWallets_returnsWalletsList() {
        // Given
        List<TokenWallet> wallets = Arrays.asList(testWallet);
        when(walletRepository.findByOrganizationId(TEST_ORG_ID)).thenReturn(wallets);

        // When
        List<TokenWallet> result = tokenWalletService.getOrganizationWallets(TEST_ORG_ID);

        // Then
        assertSame(wallets, result);
        verify(walletRepository).findByOrganizationId(TEST_ORG_ID);
    }

    // ========== getTransactionStats Tests ==========

    @Test
    void getTransactionStats_returnsCompleteStats() {
        // Given
        BigDecimal totalPurchased = new BigDecimal("200.00");
        BigDecimal totalConsumed = new BigDecimal("100.00");
        Long purchaseCount = 5L;
        Long consumeCount = 3L;

        when(transactionRepository.sumAmountByWalletAndType(TEST_WALLET_ID, "PURCHASE"))
                .thenReturn(totalPurchased);
        when(transactionRepository.sumAmountByWalletAndType(TEST_WALLET_ID, "CONSUME"))
                .thenReturn(totalConsumed.negate()); // Repository returns negative for consume
        when(transactionRepository.countByWalletAndType(TEST_WALLET_ID, "PURCHASE"))
                .thenReturn(purchaseCount);
        when(transactionRepository.countByWalletAndType(TEST_WALLET_ID, "CONSUME"))
                .thenReturn(consumeCount);
        when(walletRepository.findById(TEST_WALLET_ID)).thenReturn(Optional.of(testWallet));

        // When
        Map<String, Object> result = tokenWalletService.getTransactionStats(TEST_WALLET_ID);

        // Then
        assertEquals(totalPurchased, result.get("total_purchased"));
        assertEquals(totalConsumed, result.get("total_consumed"));
        assertEquals(purchaseCount, result.get("purchase_count"));
        assertEquals(consumeCount, result.get("consume_count"));
        assertEquals(new BigDecimal("100.00"), result.get("current_balance"));
    }

    @Test
    void getTransactionStats_nullValues_handlesGracefully() {
        // Given
        when(transactionRepository.sumAmountByWalletAndType(TEST_WALLET_ID, "PURCHASE"))
                .thenReturn(null);
        when(transactionRepository.sumAmountByWalletAndType(TEST_WALLET_ID, "CONSUME"))
                .thenReturn(null);
        when(transactionRepository.countByWalletAndType(TEST_WALLET_ID, "PURCHASE"))
                .thenReturn(0L);
        when(transactionRepository.countByWalletAndType(TEST_WALLET_ID, "CONSUME"))
                .thenReturn(0L);
        when(walletRepository.findById(TEST_WALLET_ID)).thenReturn(Optional.of(testWallet));

        // When
        Map<String, Object> result = tokenWalletService.getTransactionStats(TEST_WALLET_ID);

        // Then
        assertEquals(BigDecimal.ZERO, result.get("total_purchased"));
        assertEquals(BigDecimal.ZERO, result.get("total_consumed"));
        assertEquals(0L, result.get("purchase_count"));
        assertEquals(0L, result.get("consume_count"));
        assertEquals(new BigDecimal("100.00"), result.get("current_balance"));
    }

    // ========== Edge Cases and Error Scenarios ==========

    @Test
    void addTokens_zeroAmount_updatesBalance() {
        // Given
        BigDecimal zeroAmount = BigDecimal.ZERO;
        when(walletRepository.findByIdWithLock(TEST_WALLET_ID)).thenReturn(Optional.of(testWallet));
        when(walletRepository.save(any(TokenWallet.class))).thenReturn(testWallet);
        when(transactionRepository.save(any(TokenTransaction.class))).thenReturn(testTransaction);

        // When
        TokenTransaction result = tokenWalletService.addTokens(TEST_WALLET_ID, zeroAmount, "BONUS", "ref", null);

        // Then
        assertSame(testTransaction, result);
        
        ArgumentCaptor<TokenWallet> walletCaptor = ArgumentCaptor.forClass(TokenWallet.class);
        verify(walletRepository).save(walletCaptor.capture());
        TokenWallet updatedWallet = walletCaptor.getValue();
        assertEquals(new BigDecimal("100.00"), updatedWallet.getBalance()); // Balance unchanged
    }

    @Test
    void consumeTokens_exactBalance_returnsTrue() {
        // Given
        BigDecimal exactAmount = new BigDecimal("100.00"); // Exact wallet balance
        when(walletRepository.findById(TEST_WALLET_ID)).thenReturn(Optional.of(testWallet));
        when(walletRepository.findByIdWithLock(TEST_WALLET_ID)).thenReturn(Optional.of(testWallet));
        when(walletRepository.save(any(TokenWallet.class))).thenReturn(testWallet);
        when(transactionRepository.save(any(TokenTransaction.class))).thenReturn(testTransaction);

        // When
        boolean result = tokenWalletService.consumeTokens(TEST_WALLET_ID, exactAmount, "reason", "ref");

        // Then
        assertTrue(result);
    }

    @Test
    void addTokens_largeAmount_handlesCorrectly() {
        // Given
        BigDecimal largeAmount = new BigDecimal("999999.99");
        when(walletRepository.findByIdWithLock(TEST_WALLET_ID)).thenReturn(Optional.of(testWallet));
        when(walletRepository.save(any(TokenWallet.class))).thenReturn(testWallet);
        when(transactionRepository.save(any(TokenTransaction.class))).thenReturn(testTransaction);

        // When
        TokenTransaction result = tokenWalletService.addTokens(TEST_WALLET_ID, largeAmount, "PURCHASE", "ref", null);

        // Then
        assertSame(testTransaction, result);
        
        ArgumentCaptor<TokenWallet> walletCaptor = ArgumentCaptor.forClass(TokenWallet.class);
        verify(walletRepository).save(walletCaptor.capture());
        TokenWallet updatedWallet = walletCaptor.getValue();
        assertEquals(new BigDecimal("1000099.99"), updatedWallet.getBalance());
    }

    @Test
    void getTransactionStats_emptyWallet_returnsZeroStats() {
        // Given
        TokenWallet emptyWallet = new TokenWallet(TEST_USER_ID, TEST_ORG_ID);
        emptyWallet.setWalletId(TEST_WALLET_ID);
        emptyWallet.setBalance(BigDecimal.ZERO);

        when(transactionRepository.sumAmountByWalletAndType(TEST_WALLET_ID, "PURCHASE"))
                .thenReturn(null);
        when(transactionRepository.sumAmountByWalletAndType(TEST_WALLET_ID, "CONSUME"))
                .thenReturn(null);
        when(transactionRepository.countByWalletAndType(TEST_WALLET_ID, "PURCHASE"))
                .thenReturn(0L);
        when(transactionRepository.countByWalletAndType(TEST_WALLET_ID, "CONSUME"))
                .thenReturn(0L);
        when(walletRepository.findById(TEST_WALLET_ID)).thenReturn(Optional.of(emptyWallet));

        // When
        Map<String, Object> result = tokenWalletService.getTransactionStats(TEST_WALLET_ID);

        // Then
        assertEquals(BigDecimal.ZERO, result.get("total_purchased"));
        assertEquals(BigDecimal.ZERO, result.get("total_consumed"));
        assertEquals(0L, result.get("purchase_count"));
        assertEquals(0L, result.get("consume_count"));
        assertEquals(BigDecimal.ZERO, result.get("current_balance"));
    }
}
