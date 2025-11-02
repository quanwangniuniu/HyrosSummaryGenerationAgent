package com.adsummarybeast.adsummarybeast.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class TokenTransactionTest {

    private final Long TEST_WALLET_ID = 3L;
    private final String TEST_TX_TYPE = "PURCHASE";
    private final BigDecimal TEST_AMOUNT = new BigDecimal("50.00");
    private final String TEST_REFERENCE = "ref_123";

    // ========== Constructor Tests ==========

    @Test
    void noArgsConstructor_initializesDefaultValues() {
        // When
        TokenTransaction transaction = new TokenTransaction();

        // Then
        assertNotNull(transaction);
        assertNull(transaction.getTxId());
        assertNull(transaction.getWalletId());
        assertNull(transaction.getTxType());
        assertNull(transaction.getAmount());
        assertNull(transaction.getReference());
        
        // Verify metadata is initialized as empty HashMap
        assertNotNull(transaction.getMetadata());
        assertTrue(transaction.getMetadata().isEmpty());
        assertTrue(transaction.getMetadata() instanceof HashMap);
        
        // Verify createdAt is set to current time (within 1 second tolerance)
        assertNotNull(transaction.getCreatedAt());
        LocalDateTime now = LocalDateTime.now();
        long secondsDiff = ChronoUnit.SECONDS.between(transaction.getCreatedAt(), now);
        assertTrue(Math.abs(secondsDiff) <= 1,
                "CreatedAt should be set to current time within 1 second tolerance");
    }

    @Test
    void parameterizedConstructor_setsFieldsCorrectly() {
        // When
        TokenTransaction transaction = new TokenTransaction(
                TEST_WALLET_ID, TEST_TX_TYPE, TEST_AMOUNT, TEST_REFERENCE);

        // Then
        assertNotNull(transaction);
        assertNull(transaction.getTxId()); // ID is null until persisted
        assertEquals(TEST_WALLET_ID, transaction.getWalletId());
        assertEquals(TEST_TX_TYPE, transaction.getTxType());
        assertEquals(TEST_AMOUNT, transaction.getAmount());
        assertEquals(0, TEST_AMOUNT.compareTo(transaction.getAmount()));
        assertEquals(TEST_REFERENCE, transaction.getReference());
        
        // Verify metadata is initialized as empty HashMap
        assertNotNull(transaction.getMetadata());
        assertTrue(transaction.getMetadata().isEmpty());
        
        // Verify createdAt is set
        assertNotNull(transaction.getCreatedAt());
        LocalDateTime now = LocalDateTime.now();
        long secondsDiff = ChronoUnit.SECONDS.between(transaction.getCreatedAt(), now);
        assertTrue(Math.abs(secondsDiff) <= 1);
    }

    @Test
    void parameterizedConstructor_withNullValues_acceptsNulls() {
        // When
        TokenTransaction transaction = new TokenTransaction(null, null, null, null);

        // Then
        assertNotNull(transaction);
        assertNull(transaction.getWalletId());
        assertNull(transaction.getTxType());
        assertNull(transaction.getAmount());
        assertNull(transaction.getReference());
        
        // Even with null parameters, metadata and createdAt should be initialized
        assertNotNull(transaction.getMetadata());
        assertNotNull(transaction.getCreatedAt());
    }

    // ========== Getter and Setter Tests ==========

    @Test
    void setAndGetTxId_worksCorrectly() {
        // Given
        TokenTransaction transaction = new TokenTransaction();
        Long expectedId = 123L;

        // When
        transaction.setTxId(expectedId);

        // Then
        assertEquals(expectedId, transaction.getTxId());
    }

    @Test
    void setAndGetWalletId_worksCorrectly() {
        // Given
        TokenTransaction transaction = new TokenTransaction();
        Long expectedWalletId = 456L;

        // When
        transaction.setWalletId(expectedWalletId);

        // Then
        assertEquals(expectedWalletId, transaction.getWalletId());
    }

    @Test
    void setAndGetTxType_worksCorrectly() {
        // Given
        TokenTransaction transaction = new TokenTransaction();
        String expectedType = "CONSUME";

        // When
        transaction.setTxType(expectedType);

        // Then
        assertEquals(expectedType, transaction.getTxType());
    }

    @Test
    void setAndGetAmount_worksCorrectly() {
        // Given
        TokenTransaction transaction = new TokenTransaction();
        BigDecimal expectedAmount = new BigDecimal("125.50");

        // When
        transaction.setAmount(expectedAmount);

        // Then
        assertEquals(expectedAmount, transaction.getAmount());
        assertEquals(0, expectedAmount.compareTo(transaction.getAmount()));
    }

    @Test
    void setAndGetReference_worksCorrectly() {
        // Given
        TokenTransaction transaction = new TokenTransaction();
        String expectedReference = "purchase_789";

        // When
        transaction.setReference(expectedReference);

        // Then
        assertEquals(expectedReference, transaction.getReference());
    }

    @Test
    void setAndGetMetadata_worksCorrectly() {
        // Given
        TokenTransaction transaction = new TokenTransaction();
        Map<String, Object> expectedMetadata = new HashMap<>();
        expectedMetadata.put("key1", "value1");
        expectedMetadata.put("key2", 123);
        expectedMetadata.put("key3", true);

        // When
        transaction.setMetadata(expectedMetadata);

        // Then
        assertEquals(expectedMetadata, transaction.getMetadata());
        assertEquals("value1", transaction.getMetadata().get("key1"));
        assertEquals(123, transaction.getMetadata().get("key2"));
        assertEquals(true, transaction.getMetadata().get("key3"));
    }

    @Test
    void setAndGetCreatedAt_worksCorrectly() {
        // Given
        TokenTransaction transaction = new TokenTransaction();
        LocalDateTime expectedDateTime = LocalDateTime.of(2024, 1, 15, 10, 30, 0);

        // When
        transaction.setCreatedAt(expectedDateTime);

        // Then
        assertEquals(expectedDateTime, transaction.getCreatedAt());
    }

    // ========== Transaction Type Tests ==========

    @Test
    void txType_supportsPurchaseType() {
        // Given
        TokenTransaction transaction = new TokenTransaction();

        // When
        transaction.setTxType("PURCHASE");

        // Then
        assertEquals("PURCHASE", transaction.getTxType());
    }

    @Test
    void txType_supportsConsumeType() {
        // Given
        TokenTransaction transaction = new TokenTransaction();

        // When
        transaction.setTxType("CONSUME");

        // Then
        assertEquals("CONSUME", transaction.getTxType());
    }

    @Test
    void txType_supportsRefundType() {
        // Given
        TokenTransaction transaction = new TokenTransaction();

        // When
        transaction.setTxType("REFUND");

        // Then
        assertEquals("REFUND", transaction.getTxType());
    }

    @Test
    void txType_supportsAdjustmentType() {
        // Given
        TokenTransaction transaction = new TokenTransaction();

        // When
        transaction.setTxType("ADJUSTMENT");

        // Then
        assertEquals("ADJUSTMENT", transaction.getTxType());
    }

    // ========== Amount Tests (BigDecimal) ==========

    @Test
    void amount_preservesPrecision() {
        // Given
        TokenTransaction transaction = new TokenTransaction();
        BigDecimal preciseAmount = new BigDecimal("123.4567890123456789");

        // When
        transaction.setAmount(preciseAmount);

        // Then
        assertEquals(preciseAmount, transaction.getAmount());
        assertEquals(0, preciseAmount.compareTo(transaction.getAmount()));
    }

    @Test
    void amount_handlesZero() {
        // Given
        TokenTransaction transaction = new TokenTransaction();

        // When
        transaction.setAmount(BigDecimal.ZERO);

        // Then
        assertEquals(BigDecimal.ZERO, transaction.getAmount());
        assertEquals(0, BigDecimal.ZERO.compareTo(transaction.getAmount()));
    }

    @Test
    void amount_handlesPositiveValues() {
        // Given
        TokenTransaction transaction = new TokenTransaction();
        BigDecimal positiveAmount = new BigDecimal("999.99");

        // When
        transaction.setAmount(positiveAmount);

        // Then
        assertEquals(positiveAmount, transaction.getAmount());
        assertTrue(transaction.getAmount().compareTo(BigDecimal.ZERO) > 0);
    }

    @Test
    void amount_handlesNegativeValues() {
        // Given
        TokenTransaction transaction = new TokenTransaction();
        BigDecimal negativeAmount = new BigDecimal("-50.00");

        // When
        transaction.setAmount(negativeAmount);

        // Then
        assertEquals(negativeAmount, transaction.getAmount());
        assertTrue(transaction.getAmount().compareTo(BigDecimal.ZERO) < 0);
    }

    @Test
    void amount_handlesLargeValues() {
        // Given
        TokenTransaction transaction = new TokenTransaction();
        BigDecimal largeAmount = new BigDecimal("999999999999999.99");

        // When
        transaction.setAmount(largeAmount);

        // Then
        assertEquals(largeAmount, transaction.getAmount());
        assertEquals(0, largeAmount.compareTo(transaction.getAmount()));
    }

    @Test
    void amount_handlesSmallValues() {
        // Given
        TokenTransaction transaction = new TokenTransaction();
        BigDecimal smallAmount = new BigDecimal("0.01");

        // When
        transaction.setAmount(smallAmount);

        // Then
        assertEquals(smallAmount, transaction.getAmount());
        assertEquals(0, smallAmount.compareTo(transaction.getAmount()));
    }

    // ========== Metadata Map Manipulation Tests ==========

    @Test
    void metadata_canBeModifiedAfterInitialization() {
        // Given
        TokenTransaction transaction = new TokenTransaction();
        Map<String, Object> metadata = transaction.getMetadata();

        // When
        metadata.put("field1", "value1");
        metadata.put("field2", 42);

        // Then
        assertEquals(2, transaction.getMetadata().size());
        assertEquals("value1", transaction.getMetadata().get("field1"));
        assertEquals(42, transaction.getMetadata().get("field2"));
    }

    @Test
    void metadata_canBeReplacedWithNewMap() {
        // Given
        TokenTransaction transaction = new TokenTransaction(
                TEST_WALLET_ID, TEST_TX_TYPE, TEST_AMOUNT, TEST_REFERENCE);
        transaction.getMetadata().put("old_key", "old_value");

        Map<String, Object> newMetadata = new HashMap<>();
        newMetadata.put("new_key", "new_value");

        // When
        transaction.setMetadata(newMetadata);

        // Then
        assertEquals(1, transaction.getMetadata().size());
        assertEquals("new_value", transaction.getMetadata().get("new_key"));
        assertNull(transaction.getMetadata().get("old_key"));
    }

    @Test
    void metadata_supportsComplexDataTypes() {
        // Given
        TokenTransaction transaction = new TokenTransaction();
        Map<String, Object> complexMetadata = new HashMap<>();
        
        Map<String, String> nestedMap = new HashMap<>();
        nestedMap.put("nested_key", "nested_value");
        
        complexMetadata.put("string", "text");
        complexMetadata.put("integer", 123);
        complexMetadata.put("double", 45.67);
        complexMetadata.put("boolean", true);
        complexMetadata.put("nested", nestedMap);

        // When
        transaction.setMetadata(complexMetadata);

        // Then
        assertEquals("text", transaction.getMetadata().get("string"));
        assertEquals(123, transaction.getMetadata().get("integer"));
        assertEquals(45.67, transaction.getMetadata().get("double"));
        assertEquals(true, transaction.getMetadata().get("boolean"));
        
        @SuppressWarnings("unchecked")
        Map<String, String> retrievedNested = (Map<String, String>) transaction.getMetadata().get("nested");
        assertEquals("nested_value", retrievedNested.get("nested_key"));
    }

    @Test
    void metadata_supportsEmptyMap() {
        // Given
        TokenTransaction transaction = new TokenTransaction();
        Map<String, Object> emptyMetadata = new HashMap<>();

        // When
        transaction.setMetadata(emptyMetadata);

        // Then
        assertNotNull(transaction.getMetadata());
        assertTrue(transaction.getMetadata().isEmpty());
        assertEquals(0, transaction.getMetadata().size());
    }

    // ========== Null Handling Tests ==========

    @Test
    void allSetters_acceptNullValues() {
        // Given
        TokenTransaction transaction = new TokenTransaction(
                TEST_WALLET_ID, TEST_TX_TYPE, TEST_AMOUNT, TEST_REFERENCE);

        // When
        transaction.setTxId(null);
        transaction.setWalletId(null);
        transaction.setTxType(null);
        transaction.setAmount(null);
        transaction.setReference(null);
        transaction.setMetadata(null);
        transaction.setCreatedAt(null);

        // Then
        assertNull(transaction.getTxId());
        assertNull(transaction.getWalletId());
        assertNull(transaction.getTxType());
        assertNull(transaction.getAmount());
        assertNull(transaction.getReference());
        assertNull(transaction.getMetadata());
        assertNull(transaction.getCreatedAt());
    }

    @Test
    void setMetadata_withNullMap_acceptsNull() {
        // Given
        TokenTransaction transaction = new TokenTransaction();
        assertNotNull(transaction.getMetadata()); // Initially not null

        // When
        transaction.setMetadata(null);

        // Then
        assertNull(transaction.getMetadata());
    }

    // ========== Complete Object Tests ==========

    @Test
    void completeTransaction_allFieldsSet_retrievesCorrectly() {
        // Given
        TokenTransaction transaction = new TokenTransaction(
                TEST_WALLET_ID, TEST_TX_TYPE, TEST_AMOUNT, TEST_REFERENCE);
        
        Long txId = 999L;
        LocalDateTime createdAt = LocalDateTime.of(2024, 6, 15, 14, 30, 0);
        
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("reason", "purchase");
        metadata.put("user_id", 123);
        metadata.put("ip_address", "192.168.1.1");

        // When
        transaction.setTxId(txId);
        transaction.setMetadata(metadata);
        transaction.setCreatedAt(createdAt);

        // Then
        assertEquals(txId, transaction.getTxId());
        assertEquals(TEST_WALLET_ID, transaction.getWalletId());
        assertEquals(TEST_TX_TYPE, transaction.getTxType());
        assertEquals(TEST_AMOUNT, transaction.getAmount());
        assertEquals(TEST_REFERENCE, transaction.getReference());
        assertEquals(metadata, transaction.getMetadata());
        assertEquals(createdAt, transaction.getCreatedAt());
    }

    @Test
    void twoTransactions_withSameData_haveIndependentMetadata() {
        // Given
        TokenTransaction transaction1 = new TokenTransaction(
                TEST_WALLET_ID, TEST_TX_TYPE, TEST_AMOUNT, TEST_REFERENCE);
        TokenTransaction transaction2 = new TokenTransaction(
                TEST_WALLET_ID, TEST_TX_TYPE, TEST_AMOUNT, TEST_REFERENCE);

        // When
        transaction1.getMetadata().put("key1", "value1");
        transaction2.getMetadata().put("key2", "value2");

        // Then
        assertTrue(transaction1.getMetadata().containsKey("key1"));
        assertFalse(transaction1.getMetadata().containsKey("key2"));
        
        assertTrue(transaction2.getMetadata().containsKey("key2"));
        assertFalse(transaction2.getMetadata().containsKey("key1"));
    }

    // ========== Edge Cases ==========

    @Test
    void walletId_supportsLargeValues() {
        // Given
        TokenTransaction transaction = new TokenTransaction();
        Long largeWalletId = Long.MAX_VALUE;

        // When
        transaction.setWalletId(largeWalletId);

        // Then
        assertEquals(largeWalletId, transaction.getWalletId());
    }

    @Test
    void txType_supportsLongStrings() {
        // Given
        TokenTransaction transaction = new TokenTransaction();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 5; i++) {
            sb.append("VERY_LONG_TYPE_");
        }
        String longType = sb.toString();

        // When
        transaction.setTxType(longType);

        // Then
        assertEquals(longType, transaction.getTxType());
        assertTrue(transaction.getTxType().length() > 50);
    }

    @Test
    void reference_supportsLongStrings() {
        // Given - reference field has length limit of 100
        TokenTransaction transaction = new TokenTransaction();
        // Create a string close to the 100 character limit
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 9; i++) {
            sb.append("REF_12345_"); // Each is 10 chars, total will be 90
        }
        String longReference = sb.toString();

        // When
        transaction.setReference(longReference);

        // Then
        assertEquals(longReference, transaction.getReference());
        assertTrue(transaction.getReference().length() <= 100);
        assertTrue(transaction.getReference().length() > 50);
    }

    @Test
    void createdAt_preservesNanosecondPrecision() {
        // Given
        TokenTransaction transaction = new TokenTransaction();
        LocalDateTime preciseTime = LocalDateTime.of(2024, 1, 1, 12, 0, 0, 123456789);

        // When
        transaction.setCreatedAt(preciseTime);

        // Then
        assertEquals(preciseTime, transaction.getCreatedAt());
        assertEquals(123456789, transaction.getCreatedAt().getNano());
    }

    // ========== Business Logic Scenarios ==========

    @Test
    void purchaseTransaction_positiveAmount() {
        // Given
        BigDecimal purchaseAmount = new BigDecimal("100.00");
        
        // When
        TokenTransaction transaction = new TokenTransaction(
                TEST_WALLET_ID, "PURCHASE", purchaseAmount, "purchase_order_123");
        
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("payment_method", "stripe");
        metadata.put("invoice_id", "INV-2024-001");
        transaction.setMetadata(metadata);

        // Then
        assertEquals("PURCHASE", transaction.getTxType());
        assertTrue(transaction.getAmount().compareTo(BigDecimal.ZERO) > 0);
        assertEquals("purchase_order_123", transaction.getReference());
        assertEquals("stripe", transaction.getMetadata().get("payment_method"));
    }

    @Test
    void consumeTransaction_negativeAmount() {
        // Given
        BigDecimal consumeAmount = new BigDecimal("-25.00");
        
        // When
        TokenTransaction transaction = new TokenTransaction(
                TEST_WALLET_ID, "CONSUME", consumeAmount, "usage_123");
        
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("service", "summary_generation");
        metadata.put("document_id", 456);
        transaction.setMetadata(metadata);

        // Then
        assertEquals("CONSUME", transaction.getTxType());
        assertTrue(transaction.getAmount().compareTo(BigDecimal.ZERO) < 0);
        assertEquals("usage_123", transaction.getReference());
        assertEquals("summary_generation", transaction.getMetadata().get("service"));
    }

    @Test
    void refundTransaction_positiveAmount() {
        // Given
        BigDecimal refundAmount = new BigDecimal("50.00");
        
        // When
        TokenTransaction transaction = new TokenTransaction(
                TEST_WALLET_ID, "REFUND", refundAmount, "refund_789");
        
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("original_tx_id", 123L);
        metadata.put("reason", "customer_request");
        transaction.setMetadata(metadata);

        // Then
        assertEquals("REFUND", transaction.getTxType());
        assertTrue(transaction.getAmount().compareTo(BigDecimal.ZERO) > 0);
        assertEquals("refund_789", transaction.getReference());
        assertEquals("customer_request", transaction.getMetadata().get("reason"));
    }

    @Test
    void adjustmentTransaction_canBePositiveOrNegative() {
        // Given
        TokenTransaction positiveAdjustment = new TokenTransaction(
                TEST_WALLET_ID, "ADJUSTMENT", new BigDecimal("10.00"), "adj_001");
        TokenTransaction negativeAdjustment = new TokenTransaction(
                TEST_WALLET_ID, "ADJUSTMENT", new BigDecimal("-5.00"), "adj_002");

        // Then
        assertEquals("ADJUSTMENT", positiveAdjustment.getTxType());
        assertTrue(positiveAdjustment.getAmount().compareTo(BigDecimal.ZERO) > 0);
        
        assertEquals("ADJUSTMENT", negativeAdjustment.getTxType());
        assertTrue(negativeAdjustment.getAmount().compareTo(BigDecimal.ZERO) < 0);
    }

    @Test
    void transactionWithTimestamp_trackingInMetadata() {
        // Given
        TokenTransaction transaction = new TokenTransaction(
                TEST_WALLET_ID, "PURCHASE", TEST_AMOUNT, TEST_REFERENCE);
        
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("timestamp", LocalDateTime.now().toString());
        metadata.put("source", "web_app");
        metadata.put("user_agent", "Mozilla/5.0");
        transaction.setMetadata(metadata);

        // Then
        assertNotNull(transaction.getMetadata().get("timestamp"));
        assertEquals("web_app", transaction.getMetadata().get("source"));
        assertEquals("Mozilla/5.0", transaction.getMetadata().get("user_agent"));
    }

    @Test
    void transactionChain_multipleTransactionsForSameWallet() {
        // Given
        Long walletId = 100L;
        
        TokenTransaction tx1 = new TokenTransaction(
                walletId, "PURCHASE", new BigDecimal("100.00"), "ref_1");
        TokenTransaction tx2 = new TokenTransaction(
                walletId, "CONSUME", new BigDecimal("-20.00"), "ref_2");
        TokenTransaction tx3 = new TokenTransaction(
                walletId, "CONSUME", new BigDecimal("-30.00"), "ref_3");

        // Then - All transactions belong to the same wallet
        assertEquals(walletId, tx1.getWalletId());
        assertEquals(walletId, tx2.getWalletId());
        assertEquals(walletId, tx3.getWalletId());
        
        // Then - Transaction types are correct
        assertEquals("PURCHASE", tx1.getTxType());
        assertEquals("CONSUME", tx2.getTxType());
        assertEquals("CONSUME", tx3.getTxType());
        
        // Then - Amounts are correct
        assertTrue(tx1.getAmount().compareTo(BigDecimal.ZERO) > 0);
        assertTrue(tx2.getAmount().compareTo(BigDecimal.ZERO) < 0);
        assertTrue(tx3.getAmount().compareTo(BigDecimal.ZERO) < 0);
    }
}