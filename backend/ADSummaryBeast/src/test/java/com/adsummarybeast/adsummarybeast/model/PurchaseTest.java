package com.adsummarybeast.adsummarybeast.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import static org.junit.jupiter.api.Assertions.*;

class PurchaseTest {

    private final Long TEST_ORG_ID = 100L;
    private final Long TEST_USER_ID = 1L;
    private final String TEST_PACKAGE_NAME = "BASIC";
    private final Integer TEST_TOKENS = 1000;
    private final BigDecimal TEST_AMOUNT = new BigDecimal("9.99");

    // ========== Constructor Tests ==========

    @Test
    void noArgsConstructor_initializesDefaultValues() {
        // When
        Purchase purchase = new Purchase();

        // Then
        assertNotNull(purchase);
        assertNull(purchase.getPurchaseId());
        assertNull(purchase.getOrganizationId());
        assertNull(purchase.getUserId());
        assertNull(purchase.getPaymentProviderId());
        assertNull(purchase.getPackageName());
        assertNull(purchase.getTokensGranted());
        assertNull(purchase.getAmountPaid());
        assertNull(purchase.getStripeSessionId());
        
        // Verify default values
        assertEquals("USD", purchase.getCurrency());
        assertEquals("PENDING", purchase.getStatus());
        
        // Verify createdAt is set to current time (within 1 second tolerance)
        assertNotNull(purchase.getCreatedAt());
        LocalDateTime now = LocalDateTime.now();
        long secondsDiff = ChronoUnit.SECONDS.between(purchase.getCreatedAt(), now);
        assertTrue(Math.abs(secondsDiff) <= 1,
                "CreatedAt should be set to current time within 1 second tolerance");
    }

    @Test
    void parameterizedConstructor_setsFieldsCorrectly() {
        // When
        Purchase purchase = new Purchase(TEST_ORG_ID, TEST_USER_ID, TEST_PACKAGE_NAME, 
                                        TEST_TOKENS, TEST_AMOUNT);

        // Then
        assertNotNull(purchase);
        assertNull(purchase.getPurchaseId()); // ID is null until persisted
        assertEquals(TEST_ORG_ID, purchase.getOrganizationId());
        assertEquals(TEST_USER_ID, purchase.getUserId());
        assertEquals(TEST_PACKAGE_NAME, purchase.getPackageName());
        assertEquals(TEST_TOKENS, purchase.getTokensGranted());
        assertEquals(TEST_AMOUNT, purchase.getAmountPaid());
        
        // Verify default values are still set
        assertEquals("USD", purchase.getCurrency());
        assertEquals("PENDING", purchase.getStatus());
        assertNotNull(purchase.getCreatedAt());
        
        // Fields not set in constructor should be null
        assertNull(purchase.getPaymentProviderId());
        assertNull(purchase.getStripeSessionId());
    }

    @Test
    void parameterizedConstructor_withNullValues_acceptsNulls() {
        // When
        Purchase purchase = new Purchase(null, null, null, null, null);

        // Then
        assertNotNull(purchase);
        assertNull(purchase.getOrganizationId());
        assertNull(purchase.getUserId());
        assertNull(purchase.getPackageName());
        assertNull(purchase.getTokensGranted());
        assertNull(purchase.getAmountPaid());
        
        // Default values should still be set
        assertEquals("USD", purchase.getCurrency());
        assertEquals("PENDING", purchase.getStatus());
        assertNotNull(purchase.getCreatedAt());
    }

    // ========== Getter and Setter Tests ==========

    @Test
    void setAndGetPurchaseId_worksCorrectly() {
        // Given
        Purchase purchase = new Purchase();
        Long expectedId = 123L;

        // When
        purchase.setPurchaseId(expectedId);

        // Then
        assertEquals(expectedId, purchase.getPurchaseId());
    }

    @Test
    void setAndGetOrganizationId_worksCorrectly() {
        // Given
        Purchase purchase = new Purchase();
        Long expectedOrgId = 456L;

        // When
        purchase.setOrganizationId(expectedOrgId);

        // Then
        assertEquals(expectedOrgId, purchase.getOrganizationId());
    }

    @Test
    void setAndGetUserId_worksCorrectly() {
        // Given
        Purchase purchase = new Purchase();
        Long expectedUserId = 789L;

        // When
        purchase.setUserId(expectedUserId);

        // Then
        assertEquals(expectedUserId, purchase.getUserId());
    }

    @Test
    void setAndGetPaymentProviderId_worksCorrectly() {
        // Given
        Purchase purchase = new Purchase();
        String expectedProviderId = "pi_1234567890";

        // When
        purchase.setPaymentProviderId(expectedProviderId);

        // Then
        assertEquals(expectedProviderId, purchase.getPaymentProviderId());
    }

    @Test
    void setAndGetPackageName_worksCorrectly() {
        // Given
        Purchase purchase = new Purchase();
        String expectedPackage = "PREMIUM";

        // When
        purchase.setPackageName(expectedPackage);

        // Then
        assertEquals(expectedPackage, purchase.getPackageName());
    }

    @Test
    void setAndGetTokensGranted_worksCorrectly() {
        // Given
        Purchase purchase = new Purchase();
        Integer expectedTokens = 5000;

        // When
        purchase.setTokensGranted(expectedTokens);

        // Then
        assertEquals(expectedTokens, purchase.getTokensGranted());
    }

    @Test
    void setAndGetAmountPaid_worksCorrectly() {
        // Given
        Purchase purchase = new Purchase();
        BigDecimal expectedAmount = new BigDecimal("49.99");

        // When
        purchase.setAmountPaid(expectedAmount);

        // Then
        assertEquals(expectedAmount, purchase.getAmountPaid());
        assertEquals(0, expectedAmount.compareTo(purchase.getAmountPaid()));
    }

    @Test
    void setAndGetCurrency_worksCorrectly() {
        // Given
        Purchase purchase = new Purchase();
        String expectedCurrency = "EUR";

        // When
        purchase.setCurrency(expectedCurrency);

        // Then
        assertEquals(expectedCurrency, purchase.getCurrency());
    }

    @Test
    void setAndGetStatus_worksCorrectly() {
        // Given
        Purchase purchase = new Purchase();
        String expectedStatus = "COMPLETED";

        // When
        purchase.setStatus(expectedStatus);

        // Then
        assertEquals(expectedStatus, purchase.getStatus());
    }

    @Test
    void setAndGetStripeSessionId_worksCorrectly() {
        // Given
        Purchase purchase = new Purchase();
        String expectedSessionId = "cs_test_abc123";

        // When
        purchase.setStripeSessionId(expectedSessionId);

        // Then
        assertEquals(expectedSessionId, purchase.getStripeSessionId());
    }

    @Test
    void setAndGetCreatedAt_worksCorrectly() {
        // Given
        Purchase purchase = new Purchase();
        LocalDateTime expectedDateTime = LocalDateTime.of(2024, 6, 15, 10, 30, 0);

        // When
        purchase.setCreatedAt(expectedDateTime);

        // Then
        assertEquals(expectedDateTime, purchase.getCreatedAt());
    }

    // ========== Default Values Tests ==========

    @Test
    void defaultCurrency_isUSD() {
        // When
        Purchase purchase1 = new Purchase();
        Purchase purchase2 = new Purchase(TEST_ORG_ID, TEST_USER_ID, TEST_PACKAGE_NAME, 
                                         TEST_TOKENS, TEST_AMOUNT);

        // Then
        assertEquals("USD", purchase1.getCurrency());
        assertEquals("USD", purchase2.getCurrency());
    }

    @Test
    void defaultStatus_isPending() {
        // When
        Purchase purchase1 = new Purchase();
        Purchase purchase2 = new Purchase(TEST_ORG_ID, TEST_USER_ID, TEST_PACKAGE_NAME, 
                                         TEST_TOKENS, TEST_AMOUNT);

        // Then
        assertEquals("PENDING", purchase1.getStatus());
        assertEquals("PENDING", purchase2.getStatus());
    }

    @Test
    void defaultCreatedAt_isCurrentTime() {
        // When
        LocalDateTime before = LocalDateTime.now();
        Purchase purchase = new Purchase();
        LocalDateTime after = LocalDateTime.now();

        // Then
        assertNotNull(purchase.getCreatedAt());
        assertFalse(purchase.getCreatedAt().isBefore(before));
        assertFalse(purchase.getCreatedAt().isAfter(after));
    }

    // ========== Status Workflow Tests ==========

    @Test
    void statusTransition_pendingToCompleted() {
        // Given
        Purchase purchase = new Purchase();
        assertEquals("PENDING", purchase.getStatus());

        // When
        purchase.setStatus("COMPLETED");

        // Then
        assertEquals("COMPLETED", purchase.getStatus());
    }

    @Test
    void statusTransition_pendingToFailed() {
        // Given
        Purchase purchase = new Purchase();
        assertEquals("PENDING", purchase.getStatus());

        // When
        purchase.setStatus("FAILED");

        // Then
        assertEquals("FAILED", purchase.getStatus());
    }

    @Test
    void statusTransition_pendingToCancelled() {
        // Given
        Purchase purchase = new Purchase();
        assertEquals("PENDING", purchase.getStatus());

        // When
        purchase.setStatus("CANCELLED");

        // Then
        assertEquals("CANCELLED", purchase.getStatus());
    }

    // ========== Currency Tests ==========

    @Test
    void currency_supportsStandardCodes() {
        // Given
        Purchase purchase = new Purchase();
        String[] currencies = {"USD", "EUR", "GBP", "JPY", "CNY", "AUD", "CAD"};

        // When & Then
        for (String currency : currencies) {
            purchase.setCurrency(currency);
            assertEquals(currency, purchase.getCurrency());
            assertEquals(3, purchase.getCurrency().length());
        }
    }

    @Test
    void currency_canBeOverridden() {
        // Given
        Purchase purchase = new Purchase();
        assertEquals("USD", purchase.getCurrency());

        // When
        purchase.setCurrency("EUR");

        // Then
        assertEquals("EUR", purchase.getCurrency());
    }

    // ========== BigDecimal Amount Tests ==========

    @Test
    void amountPaid_preservesPrecision() {
        // Given
        Purchase purchase = new Purchase();
        BigDecimal preciseAmount = new BigDecimal("123.4567890123456789");

        // When
        purchase.setAmountPaid(preciseAmount);

        // Then
        assertEquals(preciseAmount, purchase.getAmountPaid());
        assertEquals(0, preciseAmount.compareTo(purchase.getAmountPaid()));
    }

    @Test
    void amountPaid_handlesZero() {
        // Given
        Purchase purchase = new Purchase();

        // When
        purchase.setAmountPaid(BigDecimal.ZERO);

        // Then
        assertEquals(BigDecimal.ZERO, purchase.getAmountPaid());
        assertEquals(0, BigDecimal.ZERO.compareTo(purchase.getAmountPaid()));
    }

    @Test
    void amountPaid_handlesLargeValues() {
        // Given
        Purchase purchase = new Purchase();
        BigDecimal largeAmount = new BigDecimal("999999999999999.99");

        // When
        purchase.setAmountPaid(largeAmount);

        // Then
        assertEquals(largeAmount, purchase.getAmountPaid());
        assertEquals(0, largeAmount.compareTo(purchase.getAmountPaid()));
    }

    @Test
    void amountPaid_handlesSmallValues() {
        // Given
        Purchase purchase = new Purchase();
        BigDecimal smallAmount = new BigDecimal("0.01");

        // When
        purchase.setAmountPaid(smallAmount);

        // Then
        assertEquals(smallAmount, purchase.getAmountPaid());
        assertEquals(0, smallAmount.compareTo(purchase.getAmountPaid()));
    }

    // ========== Null Handling Tests ==========

    @Test
    void allSetters_acceptNullValues() {
        // Given
        Purchase purchase = new Purchase(TEST_ORG_ID, TEST_USER_ID, TEST_PACKAGE_NAME, 
                                        TEST_TOKENS, TEST_AMOUNT);

        // When
        purchase.setPurchaseId(null);
        purchase.setOrganizationId(null);
        purchase.setUserId(null);
        purchase.setPaymentProviderId(null);
        purchase.setPackageName(null);
        purchase.setTokensGranted(null);
        purchase.setAmountPaid(null);
        purchase.setCurrency(null);
        purchase.setStatus(null);
        purchase.setStripeSessionId(null);
        purchase.setCreatedAt(null);

        // Then
        assertNull(purchase.getPurchaseId());
        assertNull(purchase.getOrganizationId());
        assertNull(purchase.getUserId());
        assertNull(purchase.getPaymentProviderId());
        assertNull(purchase.getPackageName());
        assertNull(purchase.getTokensGranted());
        assertNull(purchase.getAmountPaid());
        assertNull(purchase.getCurrency());
        assertNull(purchase.getStatus());
        assertNull(purchase.getStripeSessionId());
        assertNull(purchase.getCreatedAt());
    }

    // ========== Complete Object Tests ==========

    @Test
    void completePurchase_allFieldsSet_retrievesCorrectly() {
        // Given
        Purchase purchase = new Purchase(TEST_ORG_ID, TEST_USER_ID, TEST_PACKAGE_NAME, 
                                        TEST_TOKENS, TEST_AMOUNT);
        
        Long purchaseId = 999L;
        String paymentProviderId = "pi_abc123";
        String stripeSessionId = "cs_test_xyz789";
        String status = "COMPLETED";
        String currency = "EUR";
        LocalDateTime createdAt = LocalDateTime.of(2024, 6, 15, 14, 30, 0);

        // When
        purchase.setPurchaseId(purchaseId);
        purchase.setPaymentProviderId(paymentProviderId);
        purchase.setStripeSessionId(stripeSessionId);
        purchase.setStatus(status);
        purchase.setCurrency(currency);
        purchase.setCreatedAt(createdAt);

        // Then
        assertEquals(purchaseId, purchase.getPurchaseId());
        assertEquals(TEST_ORG_ID, purchase.getOrganizationId());
        assertEquals(TEST_USER_ID, purchase.getUserId());
        assertEquals(paymentProviderId, purchase.getPaymentProviderId());
        assertEquals(TEST_PACKAGE_NAME, purchase.getPackageName());
        assertEquals(TEST_TOKENS, purchase.getTokensGranted());
        assertEquals(TEST_AMOUNT, purchase.getAmountPaid());
        assertEquals(currency, purchase.getCurrency());
        assertEquals(status, purchase.getStatus());
        assertEquals(stripeSessionId, purchase.getStripeSessionId());
        assertEquals(createdAt, purchase.getCreatedAt());
    }

    @Test
    void twoPurchases_areIndependent() {
        // Given
        Purchase purchase1 = new Purchase(TEST_ORG_ID, TEST_USER_ID, "BASIC", 1000, new BigDecimal("9.99"));
        Purchase purchase2 = new Purchase(TEST_ORG_ID, TEST_USER_ID, "PREMIUM", 5000, new BigDecimal("49.99"));

        // When
        purchase1.setStatus("COMPLETED");
        purchase2.setStatus("PENDING");

        // Then
        assertEquals("COMPLETED", purchase1.getStatus());
        assertEquals("PENDING", purchase2.getStatus());
        assertNotEquals(purchase1.getPackageName(), purchase2.getPackageName());
        assertNotEquals(purchase1.getTokensGranted(), purchase2.getTokensGranted());
        assertNotEquals(purchase1.getAmountPaid(), purchase2.getAmountPaid());
    }

    // ========== Edge Cases ==========

    @Test
    void tokensGranted_supportsZero() {
        // Given
        Purchase purchase = new Purchase();

        // When
        purchase.setTokensGranted(0);

        // Then
        assertEquals(0, purchase.getTokensGranted());
    }

    @Test
    void tokensGranted_supportsLargeValues() {
        // Given
        Purchase purchase = new Purchase();
        Integer largeTokens = Integer.MAX_VALUE;

        // When
        purchase.setTokensGranted(largeTokens);

        // Then
        assertEquals(largeTokens, purchase.getTokensGranted());
    }

    @Test
    void packageName_supportsLongStrings() {
        // Given
        Purchase purchase = new Purchase();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10; i++) {
            sb.append("VERY_LONG_PACKAGE_NAME_");
        }
        String longPackageName = sb.toString();

        // When
        purchase.setPackageName(longPackageName);

        // Then
        assertEquals(longPackageName, purchase.getPackageName());
        assertTrue(purchase.getPackageName().length() > 100);
    }

    @Test
    void stripeSessionId_supportsStandardFormat() {
        // Given
        Purchase purchase = new Purchase();
        String[] validSessionIds = {
            "cs_test_a1b2c3d4e5f6g7h8i9j0",
            "cs_live_a1b2c3d4e5f6g7h8i9j0",
            "cs_1234567890abcdefghij"
        };

        // When & Then
        for (String sessionId : validSessionIds) {
            purchase.setStripeSessionId(sessionId);
            assertEquals(sessionId, purchase.getStripeSessionId());
        }
    }

    @Test
    void paymentProviderId_supportsStandardFormat() {
        // Given
        Purchase purchase = new Purchase();
        String[] validProviderIds = {
            "pi_1234567890",
            "ch_1234567890",
            "in_1234567890"
        };

        // When & Then
        for (String providerId : validProviderIds) {
            purchase.setPaymentProviderId(providerId);
            assertEquals(providerId, purchase.getPaymentProviderId());
        }
    }

    @Test
    void organizationId_supportsLargeValues() {
        // Given
        Purchase purchase = new Purchase();
        Long largeOrgId = Long.MAX_VALUE;

        // When
        purchase.setOrganizationId(largeOrgId);

        // Then
        assertEquals(largeOrgId, purchase.getOrganizationId());
    }

    @Test
    void userId_supportsLargeValues() {
        // Given
        Purchase purchase = new Purchase();
        Long largeUserId = Long.MAX_VALUE;

        // When
        purchase.setUserId(largeUserId);

        // Then
        assertEquals(largeUserId, purchase.getUserId());
    }

    @Test
    void createdAt_preservesNanosecondPrecision() {
        // Given
        Purchase purchase = new Purchase();
        LocalDateTime preciseTime = LocalDateTime.of(2024, 1, 1, 12, 0, 0, 123456789);

        // When
        purchase.setCreatedAt(preciseTime);

        // Then
        assertEquals(preciseTime, purchase.getCreatedAt());
        assertEquals(123456789, purchase.getCreatedAt().getNano());
    }

    // ========== Business Logic Scenarios ==========

    @Test
    void purchaseLifecycle_pendingToCompletedWithPayment() {
        // Given - Create a pending purchase
        Purchase purchase = new Purchase(TEST_ORG_ID, TEST_USER_ID, "PREMIUM", 5000, new BigDecimal("49.99"));
        assertEquals("PENDING", purchase.getStatus());
        assertNull(purchase.getPaymentProviderId());
        assertNull(purchase.getStripeSessionId());

        // When - Complete the payment
        purchase.setStripeSessionId("cs_test_abc123");
        purchase.setPaymentProviderId("pi_xyz789");
        purchase.setStatus("COMPLETED");

        // Then - Verify purchase is completed
        assertEquals("COMPLETED", purchase.getStatus());
        assertEquals("cs_test_abc123", purchase.getStripeSessionId());
        assertEquals("pi_xyz789", purchase.getPaymentProviderId());
    }

    @Test
    void purchaseScenario_freeTokens() {
        // Given - Free tokens purchase
        Purchase purchase = new Purchase(TEST_ORG_ID, TEST_USER_ID, "FREE_TRIAL", 100, BigDecimal.ZERO);

        // Then
        assertEquals("FREE_TRIAL", purchase.getPackageName());
        assertEquals(100, purchase.getTokensGranted().intValue());
        assertEquals(0, BigDecimal.ZERO.compareTo(purchase.getAmountPaid()));
        assertEquals("PENDING", purchase.getStatus());
    }

    @Test
    void purchaseScenario_differentCurrency() {
        // Given - Purchase in EUR
        Purchase purchase = new Purchase(TEST_ORG_ID, TEST_USER_ID, "BASIC", 1000, new BigDecimal("8.99"));
        
        // When
        purchase.setCurrency("EUR");

        // Then
        assertEquals("EUR", purchase.getCurrency());
        assertEquals(new BigDecimal("8.99"), purchase.getAmountPaid());
    }
}