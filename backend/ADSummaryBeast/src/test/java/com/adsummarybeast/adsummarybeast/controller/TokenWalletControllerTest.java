package com.adsummarybeast.adsummarybeast.controller;

import com.adsummarybeast.adsummarybeast.model.TokenTransaction;
import com.adsummarybeast.adsummarybeast.model.TokenWallet;
import com.adsummarybeast.adsummarybeast.service.TokenWalletService;
import com.fasterxml.jackson.databind.ObjectMapper;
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
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import javax.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class TokenWalletControllerTest {

    @Mock
    private TokenWalletService walletService;

    @InjectMocks
    private TokenWalletController tokenWalletController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    private final Long TEST_WALLET_ID = 3L;
    private final Long TEST_USER_ID = 1L;
    private final Long TEST_ORG_ID = 100L;
    private final BigDecimal TEST_BALANCE = new BigDecimal("100.00");
    private final BigDecimal TEST_AMOUNT = new BigDecimal("25.00");

    private TokenWallet testWallet;
    private TokenTransaction testTransaction;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(tokenWalletController).build();
        objectMapper = new ObjectMapper();

        // Create test wallet
        testWallet = new TokenWallet(TEST_USER_ID, TEST_ORG_ID);
        testWallet.setWalletId(TEST_WALLET_ID);
        testWallet.setBalance(TEST_BALANCE);

        // Create test transaction
        testTransaction = new TokenTransaction(TEST_WALLET_ID, "PURCHASE", new BigDecimal("50.00"), "ref_123");
        testTransaction.setTxId(1L);
    }

    // ========== getBalance Tests ==========

    @Test
    void getBalance_walletExists_returnsBalanceSuccessfully() throws Exception {
        // Given
        when(walletService.getBalance(TEST_WALLET_ID)).thenReturn(TEST_BALANCE);

        // When & Then
        mockMvc.perform(get("/api/wallet/balance/{walletId}", TEST_WALLET_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.walletId").value(TEST_WALLET_ID))
                .andExpect(jsonPath("$.balance").value(TEST_BALANCE.doubleValue()));

        // Verify service was called with correct parameter
        ArgumentCaptor<Long> walletIdCaptor = ArgumentCaptor.forClass(Long.class);
        verify(walletService, times(1)).getBalance(walletIdCaptor.capture());
        assertEquals(TEST_WALLET_ID, walletIdCaptor.getValue());
    }

    @Test
    void getBalance_walletNotFound_returnsZeroBalance() throws Exception {
        // Given
        Long nonExistentWalletId = 999L;
        when(walletService.getBalance(nonExistentWalletId)).thenReturn(BigDecimal.ZERO);

        // When & Then
        mockMvc.perform(get("/api/wallet/balance/{walletId}", nonExistentWalletId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.walletId").value(nonExistentWalletId))
                .andExpect(jsonPath("$.balance").value(0.0));

        verify(walletService, times(1)).getBalance(nonExistentWalletId);
    }

    @Test
    void getBalance_serviceThrowsException_returnsBadRequest() throws Exception {
        // Given
        String errorMessage = "Database connection failed";
        when(walletService.getBalance(TEST_WALLET_ID))
                .thenThrow(new RuntimeException(errorMessage));

        // When & Then
        mockMvc.perform(get("/api/wallet/balance/{walletId}", TEST_WALLET_ID))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value(errorMessage));

        verify(walletService, times(1)).getBalance(TEST_WALLET_ID);
    }

    @Test
    void getBalance_largeBalance_handlesCorrectly() throws Exception {
        // Given
        BigDecimal largeBalance = new BigDecimal("999999999.99");
        when(walletService.getBalance(TEST_WALLET_ID)).thenReturn(largeBalance);

        // When & Then
        mockMvc.perform(get("/api/wallet/balance/{walletId}", TEST_WALLET_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(largeBalance.doubleValue()));
    }

    // ========== getOrCreateWallet Tests ==========

    @Test
    void getOrCreateWallet_existingWallet_returnsWallet() throws Exception {
        // Given
        when(walletService.createOrGetWallet(TEST_USER_ID, TEST_ORG_ID))
                .thenReturn(testWallet);

        // When & Then
        mockMvc.perform(get("/api/wallet/user/{userId}/org/{organizationId}", 
                        TEST_USER_ID, TEST_ORG_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.walletId").value(TEST_WALLET_ID))
                .andExpect(jsonPath("$.userId").value(TEST_USER_ID))
                .andExpect(jsonPath("$.organizationId").value(TEST_ORG_ID))
                .andExpect(jsonPath("$.balance").value(TEST_BALANCE.doubleValue()));

        // Verify service was called with correct parameters
        ArgumentCaptor<Long> userIdCaptor = ArgumentCaptor.forClass(Long.class);
        ArgumentCaptor<Long> orgIdCaptor = ArgumentCaptor.forClass(Long.class);
        
        verify(walletService, times(1)).createOrGetWallet(
                userIdCaptor.capture(),
                orgIdCaptor.capture()
        );

        assertEquals(TEST_USER_ID, userIdCaptor.getValue());
        assertEquals(TEST_ORG_ID, orgIdCaptor.getValue());
    }

    @Test
    void getOrCreateWallet_newWallet_createsAndReturnsWallet() throws Exception {
        // Given
        TokenWallet newWallet = new TokenWallet(TEST_USER_ID, TEST_ORG_ID);
        newWallet.setWalletId(5L);
        newWallet.setBalance(BigDecimal.ZERO);

        when(walletService.createOrGetWallet(TEST_USER_ID, TEST_ORG_ID))
                .thenReturn(newWallet);

        // When & Then
        mockMvc.perform(get("/api/wallet/user/{userId}/org/{organizationId}", 
                        TEST_USER_ID, TEST_ORG_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.walletId").value(5L))
                .andExpect(jsonPath("$.balance").value(0.0));

        verify(walletService, times(1)).createOrGetWallet(TEST_USER_ID, TEST_ORG_ID);
    }

    @Test
    void getOrCreateWallet_serviceThrowsException_returnsBadRequest() throws Exception {
        // Given
        String errorMessage = "Invalid organization";
        when(walletService.createOrGetWallet(TEST_USER_ID, TEST_ORG_ID))
                .thenThrow(new RuntimeException(errorMessage));

        // When & Then
        mockMvc.perform(get("/api/wallet/user/{userId}/org/{organizationId}", 
                        TEST_USER_ID, TEST_ORG_ID))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value(errorMessage));

        verify(walletService, times(1)).createOrGetWallet(TEST_USER_ID, TEST_ORG_ID);
    }

    @Test
    void getOrCreateWallet_invalidUserId_handlesGracefully() throws Exception {
        // Given
        Long invalidUserId = -1L;
        when(walletService.createOrGetWallet(invalidUserId, TEST_ORG_ID))
                .thenThrow(new IllegalArgumentException("Invalid user ID"));

        // When & Then
        mockMvc.perform(get("/api/wallet/user/{userId}/org/{organizationId}", 
                        invalidUserId, TEST_ORG_ID))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Invalid user ID"));
    }

    // ========== getTransactions Tests ==========

    @Test
    void getTransactions_withCustomPagination_returnsPaginatedTransactions() throws Exception {
        // Given
        int page = 1;
        int size = 20;
        
        List<TokenTransaction> transactions = Arrays.asList(testTransaction);
        Page<TokenTransaction> transactionPage = new PageImpl<>(
                transactions, 
                PageRequest.of(page, size), 
                50
        );

        when(walletService.getTransactionHistory(TEST_WALLET_ID, page, size))
                .thenReturn(transactionPage);

        // When & Then
        mockMvc.perform(get("/api/wallet/transactions/{walletId}", TEST_WALLET_ID)
                        .param("page", String.valueOf(page))
                        .param("size", String.valueOf(size)))
                .andExpect(status().isOk());

        // Verify service was called with correct parameters
        ArgumentCaptor<Long> walletIdCaptor = ArgumentCaptor.forClass(Long.class);
        ArgumentCaptor<Integer> pageCaptor = ArgumentCaptor.forClass(Integer.class);
        ArgumentCaptor<Integer> sizeCaptor = ArgumentCaptor.forClass(Integer.class);

        verify(walletService, times(1)).getTransactionHistory(
                walletIdCaptor.capture(),
                pageCaptor.capture(),
                sizeCaptor.capture()
        );

        assertEquals(TEST_WALLET_ID, walletIdCaptor.getValue());
        assertEquals(page, pageCaptor.getValue());
        assertEquals(size, sizeCaptor.getValue());
    }

    @Test
    void getTransactions_withDefaultPagination_usesDefaults() throws Exception {
        // Given
        Page<TokenTransaction> transactionPage = new PageImpl<>(Collections.emptyList());

        when(walletService.getTransactionHistory(TEST_WALLET_ID, 0, 10))
                .thenReturn(transactionPage);

        // When & Then
        mockMvc.perform(get("/api/wallet/transactions/{walletId}", TEST_WALLET_ID))
                .andExpect(status().isOk());

        verify(walletService, times(1)).getTransactionHistory(TEST_WALLET_ID, 0, 10);
    }

    @Test
    void getTransactions_emptyHistory_returnsEmptyPage() throws Exception {
        // Given
        Page<TokenTransaction> emptyPage = new PageImpl<>(Collections.emptyList());

        when(walletService.getTransactionHistory(TEST_WALLET_ID, 0, 10))
                .thenReturn(emptyPage);

        // When & Then
        mockMvc.perform(get("/api/wallet/transactions/{walletId}", TEST_WALLET_ID))
                .andExpect(status().isOk());

        verify(walletService, times(1)).getTransactionHistory(TEST_WALLET_ID, 0, 10);
    }

    @Test
    void getTransactions_serviceThrowsException_returnsBadRequest() throws Exception {
        // Given
        String errorMessage = "Wallet not found";
        when(walletService.getTransactionHistory(TEST_WALLET_ID, 0, 10))
                .thenThrow(new EntityNotFoundException(errorMessage));

        // When & Then
        mockMvc.perform(get("/api/wallet/transactions/{walletId}", TEST_WALLET_ID))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value(errorMessage));

        verify(walletService, times(1)).getTransactionHistory(TEST_WALLET_ID, 0, 10);
    }

    @Test
    void getTransactions_multipleTransactions_returnsAll() throws Exception {
        // Given
        List<TokenTransaction> transactions = Arrays.asList(
                testTransaction,
                new TokenTransaction(TEST_WALLET_ID, "CONSUME", new BigDecimal("-10.00"), "ref_456"),
                new TokenTransaction(TEST_WALLET_ID, "PURCHASE", new BigDecimal("30.00"), "ref_789")
        );
        Page<TokenTransaction> transactionPage = new PageImpl<>(transactions);

        when(walletService.getTransactionHistory(TEST_WALLET_ID, 0, 10))
                .thenReturn(transactionPage);

        // When & Then
        mockMvc.perform(get("/api/wallet/transactions/{walletId}", TEST_WALLET_ID))
                .andExpect(status().isOk());
    }

    // ========== consumeTokens Tests ==========

    @Test
    void consumeTokens_sufficientBalance_consumesSuccessfully() throws Exception {
        // Given
        Map<String, Object> request = new HashMap<>();
        request.put("walletId", TEST_WALLET_ID);
        request.put("amount", TEST_AMOUNT.toString());
        request.put("reason", "summary_generation");
        request.put("referenceId", "summary_123");

        when(walletService.consumeTokens(
                eq(TEST_WALLET_ID),
                eq(TEST_AMOUNT),
                eq("summary_generation"),
                eq("summary_123")
        )).thenReturn(true);

        // When & Then
        mockMvc.perform(post("/api/wallet/consume")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        // Verify service was called with correct parameters
        ArgumentCaptor<Long> walletIdCaptor = ArgumentCaptor.forClass(Long.class);
        ArgumentCaptor<BigDecimal> amountCaptor = ArgumentCaptor.forClass(BigDecimal.class);
        ArgumentCaptor<String> reasonCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> referenceCaptor = ArgumentCaptor.forClass(String.class);

        verify(walletService, times(1)).consumeTokens(
                walletIdCaptor.capture(),
                amountCaptor.capture(),
                reasonCaptor.capture(),
                referenceCaptor.capture()
        );

        assertEquals(TEST_WALLET_ID, walletIdCaptor.getValue());
        assertEquals(TEST_AMOUNT, amountCaptor.getValue());
        assertEquals("summary_generation", reasonCaptor.getValue());
        assertEquals("summary_123", referenceCaptor.getValue());
    }

    @Test
    void consumeTokens_insufficientBalance_returnsFailure() throws Exception {
        // Given
        Map<String, Object> request = new HashMap<>();
        request.put("walletId", TEST_WALLET_ID);
        request.put("amount", "500.00"); // More than available balance
        request.put("reason", "large_operation");
        request.put("referenceId", "ref_999");

        when(walletService.consumeTokens(
                eq(TEST_WALLET_ID),
                any(BigDecimal.class),
                anyString(),
                anyString()
        )).thenReturn(false);

        // When & Then
        mockMvc.perform(post("/api/wallet/consume")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Insufficient balance"));

        verify(walletService, times(1)).consumeTokens(
                eq(TEST_WALLET_ID),
                any(BigDecimal.class),
                eq("large_operation"),
                eq("ref_999")
        );
    }

    @Test
    void consumeTokens_serviceThrowsException_returnsBadRequest() throws Exception {
        // Given
        Map<String, Object> request = new HashMap<>();
        request.put("walletId", TEST_WALLET_ID);
        request.put("amount", TEST_AMOUNT.toString());
        request.put("reason", "test");
        request.put("referenceId", "ref_123");

        String errorMessage = "Wallet is locked";
        when(walletService.consumeTokens(
                anyLong(),
                any(BigDecimal.class),
                anyString(),
                anyString()
        )).thenThrow(new RuntimeException(errorMessage));

        // When & Then
        mockMvc.perform(post("/api/wallet/consume")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value(errorMessage));

        verify(walletService, times(1)).consumeTokens(
                anyLong(),
                any(BigDecimal.class),
                anyString(),
                anyString()
        );
    }

    @Test
    void consumeTokens_invalidAmount_handlesGracefully() throws Exception {
        // Given
        Map<String, Object> request = new HashMap<>();
        request.put("walletId", TEST_WALLET_ID);
        request.put("amount", "invalid_amount");
        request.put("reason", "test");
        request.put("referenceId", "ref_123");

        // When & Then - NumberFormatException will be caught and return 400
        mockMvc.perform(post("/api/wallet/consume")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(walletService, never()).consumeTokens(
                anyLong(),
                any(BigDecimal.class),
                anyString(),
                anyString()
        );
    }

    @Test
    void consumeTokens_zeroAmount_consumesSuccessfully() throws Exception {
        // Given
        Map<String, Object> request = new HashMap<>();
        request.put("walletId", TEST_WALLET_ID);
        request.put("amount", "0");
        request.put("reason", "test_transaction");
        request.put("referenceId", "ref_000");

        when(walletService.consumeTokens(
                eq(TEST_WALLET_ID),
                eq(BigDecimal.ZERO),
                anyString(),
                anyString()
        )).thenReturn(true);

        // When & Then
        mockMvc.perform(post("/api/wallet/consume")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void consumeTokens_smallAmount_consumesSuccessfully() throws Exception {
        // Given
        BigDecimal smallAmount = new BigDecimal("0.01");
        Map<String, Object> request = new HashMap<>();
        request.put("walletId", TEST_WALLET_ID);
        request.put("amount", smallAmount.toString());
        request.put("reason", "micro_transaction");
        request.put("referenceId", "ref_micro");

        when(walletService.consumeTokens(
                eq(TEST_WALLET_ID),
                eq(smallAmount),
                anyString(),
                anyString()
        )).thenReturn(true);

        // When & Then
        mockMvc.perform(post("/api/wallet/consume")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        verify(walletService, times(1)).consumeTokens(
                eq(TEST_WALLET_ID),
                eq(smallAmount),
                eq("micro_transaction"),
                eq("ref_micro")
        );
    }

    @Test
    void consumeTokens_missingRequiredField_returnsBadRequest() throws Exception {
        // Given - missing referenceId
        Map<String, Object> request = new HashMap<>();
        request.put("walletId", TEST_WALLET_ID);
        request.put("amount", TEST_AMOUNT.toString());
        request.put("reason", "test");

        // When & Then - NullPointerException when calling .toString() on null referenceId
        mockMvc.perform(post("/api/wallet/consume")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(walletService, never()).consumeTokens(
                anyLong(),
                any(BigDecimal.class),
                anyString(),
                anyString()
        );
    }

    // ========== Edge Cases and Integration Tests ==========

    @Test
    void getBalance_negativeWalletId_handlesGracefully() throws Exception {
        // Given
        Long negativeId = -1L;
        when(walletService.getBalance(negativeId))
                .thenThrow(new IllegalArgumentException("Invalid wallet ID"));

        // When & Then
        mockMvc.perform(get("/api/wallet/balance/{walletId}", negativeId))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Invalid wallet ID"));
    }

    @Test
    void getTransactions_largePageNumber_handlesGracefully() throws Exception {
        // Given
        int largePage = 10000;
        Page<TokenTransaction> emptyPage = new PageImpl<>(
                Collections.emptyList(),
                PageRequest.of(largePage, 10),
                5
        );

        when(walletService.getTransactionHistory(TEST_WALLET_ID, largePage, 10))
                .thenReturn(emptyPage);

        // When & Then
        mockMvc.perform(get("/api/wallet/transactions/{walletId}", TEST_WALLET_ID)
                        .param("page", String.valueOf(largePage))
                        .param("size", "10"))
                .andExpect(status().isOk());

        verify(walletService, times(1)).getTransactionHistory(TEST_WALLET_ID, largePage, 10);
    }

    @Test
    void consumeTokens_veryLargeAmount_handlesCorrectly() throws Exception {
        // Given
        BigDecimal largeAmount = new BigDecimal("999999999.99");
        Map<String, Object> request = new HashMap<>();
        request.put("walletId", TEST_WALLET_ID);
        request.put("amount", largeAmount.toString());
        request.put("reason", "large_purchase");
        request.put("referenceId", "ref_large");

        when(walletService.consumeTokens(
                eq(TEST_WALLET_ID),
                eq(largeAmount),
                anyString(),
                anyString()
        )).thenReturn(false); // Insufficient balance

        // When & Then
        mockMvc.perform(post("/api/wallet/consume")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Insufficient balance"));
    }
}