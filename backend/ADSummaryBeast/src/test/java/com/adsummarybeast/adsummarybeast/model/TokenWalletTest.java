package com.adsummarybeast.adsummarybeast.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import static org.junit.jupiter.api.Assertions.*;

class TokenWalletTest {

    private final Long TEST_USER_ID = 1L;
    private final Long TEST_ORG_ID = 100L;

    // ========== Constructor Tests ==========

    @Test
    void noArgsConstructor_initializesDefaultValues() {
        // When
        TokenWallet wallet = new TokenWallet();

        // Then
        assertNotNull(wallet);
        assertNull(wallet.getWalletId());
        assertNull(wallet.getUserId());
        assertNull(wallet.getOrganizationId());
        assertNull(wallet.getVersion());
        
        // Verify balance is initialized to ZERO
        assertNotNull(wallet.getBalance());
        assertEquals(BigDecimal.ZERO, wallet.getBalance());
        assertEquals(0, BigDecimal.ZERO.compareTo(wallet.getBalance()));
        
        // Verify updatedAt is set to current time (within 1 second tolerance)
        assertNotNull(wallet.getUpdatedAt());
        LocalDateTime now = LocalDateTime.now();
        long secondsDiff = ChronoUnit.SECONDS.between(wallet.getUpdatedAt(), now);
        assertTrue(Math.abs(secondsDiff) <= 1,
                "UpdatedAt should be set to current time within 1 second tolerance");
    }

    @Test
    void parameterizedConstructor_setsFieldsCorrectly() {
        // When
        TokenWallet wallet = new TokenWallet(TEST_USER_ID, TEST_ORG_ID);

        // Then
        assertNotNull(wallet);
        assertNull(wallet.getWalletId()); // ID is null until persisted
        assertEquals(TEST_USER_ID, wallet.getUserId());
        assertEquals(TEST_ORG_ID, wallet.getOrganizationId());
        assertNull(wallet.getVersion());
        
        // Verify default values are set
        assertEquals(BigDecimal.ZERO, wallet.getBalance());
        assertNotNull(wallet.getUpdatedAt());
        
        // Verify updatedAt is current time
        LocalDateTime now = LocalDateTime.now();
        long secondsDiff = ChronoUnit.SECONDS.between(wallet.getUpdatedAt(), now);
        assertTrue(Math.abs(secondsDiff) <= 1);
    }

    @Test
    void parameterizedConstructor_withNullValues_acceptsNulls() {
        // When
        TokenWallet wallet = new TokenWallet(null, null);

        // Then
        assertNotNull(wallet);
        assertNull(wallet.getUserId());
        assertNull(wallet.getOrganizationId());
        
        // Even with null parameters, balance and updatedAt should be initialized
        assertEquals(BigDecimal.ZERO, wallet.getBalance());
        assertNotNull(wallet.getUpdatedAt());
    }

    // ========== Getter and Setter Tests ==========

    @Test
    void setAndGetWalletId_worksCorrectly() {
        // Given
        TokenWallet wallet = new TokenWallet();
        Long expectedId = 123L;

        // When
        wallet.setWalletId(expectedId);

        // Then
        assertEquals(expectedId, wallet.getWalletId());
    }

    @Test
    void setAndGetUserId_worksCorrectly() {
        // Given
        TokenWallet wallet = new TokenWallet();
        Long expectedUserId = 456L;

        // When
        wallet.setUserId(expectedUserId);

        // Then
        assertEquals(expectedUserId, wallet.getUserId());
    }

    @Test
    void setAndGetOrganizationId_worksCorrectly() {
        // Given
        TokenWallet wallet = new TokenWallet();
        Long expectedOrgId = 789L;

        // When
        wallet.setOrganizationId(expectedOrgId);

        // Then
        assertEquals(expectedOrgId, wallet.getOrganizationId());
    }

    @Test
    void setAndGetBalance_worksCorrectly() {
        // Given
        TokenWallet wallet = new TokenWallet();
        BigDecimal expectedBalance = new BigDecimal("250.50");

        // When
        wallet.setBalance(expectedBalance);

        // Then
        assertEquals(expectedBalance, wallet.getBalance());
        assertEquals(0, expectedBalance.compareTo(wallet.getBalance()));
    }

    @Test
    void setAndGetUpdatedAt_worksCorrectly() {
        // Given
        TokenWallet wallet = new TokenWallet();
        LocalDateTime expectedDateTime = LocalDateTime.of(2024, 6, 15, 10, 30, 0);

        // When
        wallet.setUpdatedAt(expectedDateTime);

        // Then
        assertEquals(expectedDateTime, wallet.getUpdatedAt());
    }

    @Test
    void setAndGetVersion_worksCorrectly() {
        // Given
        TokenWallet wallet = new TokenWallet();
        Long expectedVersion = 5L;

        // When
        wallet.setVersion(expectedVersion);

        // Then
        assertEquals(expectedVersion, wallet.getVersion());
    }

    // ========== Default Values Tests ==========

    @Test
    void defaultBalance_isZero() {
        // When
        TokenWallet wallet1 = new TokenWallet();
        TokenWallet wallet2 = new TokenWallet(TEST_USER_ID, TEST_ORG_ID);

        // Then
        assertEquals(BigDecimal.ZERO, wallet1.getBalance());
        assertEquals(0, BigDecimal.ZERO.compareTo(wallet1.getBalance()));
        
        assertEquals(BigDecimal.ZERO, wallet2.getBalance());
        assertEquals(0, BigDecimal.ZERO.compareTo(wallet2.getBalance()));
    }

    @Test
    void defaultUpdatedAt_isCurrentTime() {
        // When
        LocalDateTime before = LocalDateTime.now();
        TokenWallet wallet = new TokenWallet();
        LocalDateTime after = LocalDateTime.now();

        // Then
        assertNotNull(wallet.getUpdatedAt());
        assertFalse(wallet.getUpdatedAt().isBefore(before));
        assertFalse(wallet.getUpdatedAt().isAfter(after));
    }

    @Test
    void defaultVersion_isNull() {
        // When
        TokenWallet wallet1 = new TokenWallet();
        TokenWallet wallet2 = new TokenWallet(TEST_USER_ID, TEST_ORG_ID);

        // Then
        assertNull(wallet1.getVersion());
        assertNull(wallet2.getVersion());
    }

    // ========== Balance Tests (BigDecimal) ==========

    @Test
    void balance_preservesPrecision() {
        // Given
        TokenWallet wallet = new TokenWallet();
        BigDecimal preciseBalance = new BigDecimal("123.4567890123456789");

        // When
        wallet.setBalance(preciseBalance);

        // Then
        assertEquals(preciseBalance, wallet.getBalance());
        assertEquals(0, preciseBalance.compareTo(wallet.getBalance()));
    }

    @Test
    void balance_handlesZero() {
        // Given
        TokenWallet wallet = new TokenWallet(TEST_USER_ID, TEST_ORG_ID);
        wallet.setBalance(new BigDecimal("100.00"));

        // When
        wallet.setBalance(BigDecimal.ZERO);

        // Then
        assertEquals(BigDecimal.ZERO, wallet.getBalance());
        assertEquals(0, BigDecimal.ZERO.compareTo(wallet.getBalance()));
    }

    @Test
    void balance_handlesPositiveValues() {
        // Given
        TokenWallet wallet = new TokenWallet();
        BigDecimal positiveBalance = new BigDecimal("999.99");

        // When
        wallet.setBalance(positiveBalance);

        // Then
        assertEquals(positiveBalance, wallet.getBalance());
        assertTrue(wallet.getBalance().compareTo(BigDecimal.ZERO) > 0);
    }

    @Test
    void balance_canBeNegative() {
        // Given
        TokenWallet wallet = new TokenWallet();
        BigDecimal negativeBalance = new BigDecimal("-50.00");

        // When
        wallet.setBalance(negativeBalance);

        // Then
        assertEquals(negativeBalance, wallet.getBalance());
        assertTrue(wallet.getBalance().compareTo(BigDecimal.ZERO) < 0);
    }

    @Test
    void balance_handlesLargeValues() {
        // Given
        TokenWallet wallet = new TokenWallet();
        BigDecimal largeBalance = new BigDecimal("999999999999999.99");

        // When
        wallet.setBalance(largeBalance);

        // Then
        assertEquals(largeBalance, wallet.getBalance());
        assertEquals(0, largeBalance.compareTo(wallet.getBalance()));
    }

    @Test
    void balance_handlesSmallValues() {
        // Given
        TokenWallet wallet = new TokenWallet();
        BigDecimal smallBalance = new BigDecimal("0.01");

        // When
        wallet.setBalance(smallBalance);

        // Then
        assertEquals(smallBalance, wallet.getBalance());
        assertEquals(0, smallBalance.compareTo(wallet.getBalance()));
    }

    @Test
    void balance_canBeIncremented() {
        // Given
        TokenWallet wallet = new TokenWallet(TEST_USER_ID, TEST_ORG_ID);
        wallet.setBalance(new BigDecimal("100.00"));

        // When
        BigDecimal increment = new BigDecimal("50.00");
        wallet.setBalance(wallet.getBalance().add(increment));

        // Then
        assertEquals(new BigDecimal("150.00"), wallet.getBalance());
        assertEquals(0, new BigDecimal("150.00").compareTo(wallet.getBalance()));
    }

    @Test
    void balance_canBeDecremented() {
        // Given
        TokenWallet wallet = new TokenWallet(TEST_USER_ID, TEST_ORG_ID);
        wallet.setBalance(new BigDecimal("100.00"));

        // When
        BigDecimal decrement = new BigDecimal("30.00");
        wallet.setBalance(wallet.getBalance().subtract(decrement));

        // Then
        assertEquals(new BigDecimal("70.00"), wallet.getBalance());
        assertEquals(0, new BigDecimal("70.00").compareTo(wallet.getBalance()));
    }

    // ========== PreUpdate Method Tests ==========

    @Test
    void preUpdate_updatesTimestamp() {
        // Given
        TokenWallet wallet = new TokenWallet(TEST_USER_ID, TEST_ORG_ID);
        LocalDateTime originalTime = wallet.getUpdatedAt();
        
        // Wait a tiny bit to ensure time difference
        try {
            Thread.sleep(10);
        } catch (InterruptedException e) {
            // Ignore
        }

        // When
        wallet.preUpdate();

        // Then
        assertNotNull(wallet.getUpdatedAt());
        assertTrue(wallet.getUpdatedAt().isAfter(originalTime) || 
                   wallet.getUpdatedAt().isEqual(originalTime));
    }

    @Test
    void preUpdate_canBeCalledMultipleTimes() {
        // Given
        TokenWallet wallet = new TokenWallet(TEST_USER_ID, TEST_ORG_ID);

        // When
        LocalDateTime time1 = wallet.getUpdatedAt();
        wallet.preUpdate();
        LocalDateTime time2 = wallet.getUpdatedAt();
        wallet.preUpdate();
        LocalDateTime time3 = wallet.getUpdatedAt();

        // Then
        assertNotNull(time1);
        assertNotNull(time2);
        assertNotNull(time3);
        // Each call should update or maintain the timestamp
        assertFalse(time2.isBefore(time1));
        assertFalse(time3.isBefore(time2));
    }

    // ========== Version (Optimistic Locking) Tests ==========

    @Test
    void version_startsAsNull() {
        // When
        TokenWallet wallet = new TokenWallet(TEST_USER_ID, TEST_ORG_ID);

        // Then
        assertNull(wallet.getVersion());
    }

    @Test
    void version_canBeSet() {
        // Given
        TokenWallet wallet = new TokenWallet();

        // When
        wallet.setVersion(1L);

        // Then
        assertEquals(1L, wallet.getVersion());
    }

    @Test
    void version_canBeIncremented() {
        // Given
        TokenWallet wallet = new TokenWallet(TEST_USER_ID, TEST_ORG_ID);
        wallet.setVersion(1L);

        // When
        wallet.setVersion(wallet.getVersion() + 1);

        // Then
        assertEquals(2L, wallet.getVersion());
    }

    @Test
    void version_supportsLargeValues() {
        // Given
        TokenWallet wallet = new TokenWallet();
        Long largeVersion = Long.MAX_VALUE;

        // When
        wallet.setVersion(largeVersion);

        // Then
        assertEquals(largeVersion, wallet.getVersion());
    }

    // ========== Null Handling Tests ==========

    @Test
    void allSetters_acceptNullValues() {
        // Given
        TokenWallet wallet = new TokenWallet(TEST_USER_ID, TEST_ORG_ID);

        // When
        wallet.setWalletId(null);
        wallet.setUserId(null);
        wallet.setOrganizationId(null);
        wallet.setBalance(null);
        wallet.setUpdatedAt(null);
        wallet.setVersion(null);

        // Then
        assertNull(wallet.getWalletId());
        assertNull(wallet.getUserId());
        assertNull(wallet.getOrganizationId());
        assertNull(wallet.getBalance());
        assertNull(wallet.getUpdatedAt());
        assertNull(wallet.getVersion());
    }

    // ========== Complete Object Tests ==========

    @Test
    void completeWallet_allFieldsSet_retrievesCorrectly() {
        // Given
        TokenWallet wallet = new TokenWallet(TEST_USER_ID, TEST_ORG_ID);
        
        Long walletId = 999L;
        BigDecimal balance = new BigDecimal("500.00");
        LocalDateTime updatedAt = LocalDateTime.of(2024, 6, 15, 14, 30, 0);
        Long version = 3L;

        // When
        wallet.setWalletId(walletId);
        wallet.setBalance(balance);
        wallet.setUpdatedAt(updatedAt);
        wallet.setVersion(version);

        // Then
        assertEquals(walletId, wallet.getWalletId());
        assertEquals(TEST_USER_ID, wallet.getUserId());
        assertEquals(TEST_ORG_ID, wallet.getOrganizationId());
        assertEquals(balance, wallet.getBalance());
        assertEquals(updatedAt, wallet.getUpdatedAt());
        assertEquals(version, wallet.getVersion());
    }

    @Test
    void twoWallets_areIndependent() {
        // Given
        TokenWallet wallet1 = new TokenWallet(TEST_USER_ID, TEST_ORG_ID);
        TokenWallet wallet2 = new TokenWallet(TEST_USER_ID, TEST_ORG_ID);

        // When
        wallet1.setBalance(new BigDecimal("100.00"));
        wallet2.setBalance(new BigDecimal("200.00"));

        // Then
        assertEquals(new BigDecimal("100.00"), wallet1.getBalance());
        assertEquals(new BigDecimal("200.00"), wallet2.getBalance());
        assertNotEquals(wallet1.getBalance(), wallet2.getBalance());
    }

    // ========== Edge Cases ==========

    @Test
    void walletId_supportsLargeValues() {
        // Given
        TokenWallet wallet = new TokenWallet();
        Long largeWalletId = Long.MAX_VALUE;

        // When
        wallet.setWalletId(largeWalletId);

        // Then
        assertEquals(largeWalletId, wallet.getWalletId());
    }

    @Test
    void userId_supportsLargeValues() {
        // Given
        TokenWallet wallet = new TokenWallet();
        Long largeUserId = Long.MAX_VALUE;

        // When
        wallet.setUserId(largeUserId);

        // Then
        assertEquals(largeUserId, wallet.getUserId());
    }

    @Test
    void organizationId_supportsLargeValues() {
        // Given
        TokenWallet wallet = new TokenWallet();
        Long largeOrgId = Long.MAX_VALUE;

        // When
        wallet.setOrganizationId(largeOrgId);

        // Then
        assertEquals(largeOrgId, wallet.getOrganizationId());
    }

    @Test
    void updatedAt_preservesNanosecondPrecision() {
        // Given
        TokenWallet wallet = new TokenWallet();
        LocalDateTime preciseTime = LocalDateTime.of(2024, 1, 1, 12, 0, 0, 123456789);

        // When
        wallet.setUpdatedAt(preciseTime);

        // Then
        assertEquals(preciseTime, wallet.getUpdatedAt());
        assertEquals(123456789, wallet.getUpdatedAt().getNano());
    }

    // ========== Business Logic Scenarios ==========

    @Test
    void walletLifecycle_createAndAddBalance() {
        // Given - Create a new wallet
        TokenWallet wallet = new TokenWallet(TEST_USER_ID, TEST_ORG_ID);
        assertEquals(BigDecimal.ZERO, wallet.getBalance());

        // When - Add initial balance
        wallet.setBalance(new BigDecimal("100.00"));

        // Then
        assertEquals(new BigDecimal("100.00"), wallet.getBalance());
        assertTrue(wallet.getBalance().compareTo(BigDecimal.ZERO) > 0);
    }

    @Test
    void walletTransactions_purchaseAndConsume() {
        // Given - Wallet with initial balance
        TokenWallet wallet = new TokenWallet(TEST_USER_ID, TEST_ORG_ID);
        wallet.setBalance(new BigDecimal("100.00"));

        // When - Perform purchase (add tokens)
        BigDecimal purchaseAmount = new BigDecimal("50.00");
        wallet.setBalance(wallet.getBalance().add(purchaseAmount));
        assertEquals(new BigDecimal("150.00"), wallet.getBalance());

        // When - Perform consumption (use tokens)
        BigDecimal consumeAmount = new BigDecimal("30.00");
        wallet.setBalance(wallet.getBalance().subtract(consumeAmount));

        // Then
        assertEquals(new BigDecimal("120.00"), wallet.getBalance());
    }

    @Test
    void walletUpdate_triggersPreUpdate() {
        // Given
        TokenWallet wallet = new TokenWallet(TEST_USER_ID, TEST_ORG_ID);
        LocalDateTime originalTime = wallet.getUpdatedAt();

        // When - Simulate an update operation
        wallet.setBalance(new BigDecimal("50.00"));
        wallet.preUpdate(); // In real JPA, this would be called automatically

        // Then
        LocalDateTime newTime = wallet.getUpdatedAt();
        assertNotNull(newTime);
        assertFalse(newTime.isBefore(originalTime));
    }

    @Test
    void multipleWalletsForSameUser_inDifferentOrganizations() {
        // Given
        Long userId = 1L;
        Long org1 = 100L;
        Long org2 = 200L;

        // When
        TokenWallet wallet1 = new TokenWallet(userId, org1);
        TokenWallet wallet2 = new TokenWallet(userId, org2);
        
        wallet1.setBalance(new BigDecimal("100.00"));
        wallet2.setBalance(new BigDecimal("200.00"));

        // Then - Same user can have different wallets in different organizations
        assertEquals(userId, wallet1.getUserId());
        assertEquals(userId, wallet2.getUserId());
        assertEquals(org1, wallet1.getOrganizationId());
        assertEquals(org2, wallet2.getOrganizationId());
        assertNotEquals(wallet1.getBalance(), wallet2.getBalance());
    }

    @Test
    void walletWithOptimisticLocking_versionIncrement() {
        // Given - Simulate a wallet retrieved from database
        TokenWallet wallet = new TokenWallet(TEST_USER_ID, TEST_ORG_ID);
        wallet.setWalletId(1L);
        wallet.setVersion(1L);
        wallet.setBalance(new BigDecimal("100.00"));

        // When - Perform an update operation
        wallet.setBalance(new BigDecimal("150.00"));
        wallet.preUpdate();
        // In real JPA, version would be incremented automatically
        wallet.setVersion(wallet.getVersion() + 1);

        // Then
        assertEquals(2L, wallet.getVersion());
        assertEquals(new BigDecimal("150.00"), wallet.getBalance());
    }

    @Test
    void emptyWallet_hasZeroBalance() {
        // Given
        TokenWallet wallet = new TokenWallet(TEST_USER_ID, TEST_ORG_ID);

        // Then
        assertEquals(BigDecimal.ZERO, wallet.getBalance());
        assertEquals(0, wallet.getBalance().compareTo(BigDecimal.ZERO));
        assertFalse(wallet.getBalance().compareTo(BigDecimal.ZERO) > 0);
    }

    @Test
    void walletBalanceOperations_maintainPrecision() {
        // Given
        TokenWallet wallet = new TokenWallet(TEST_USER_ID, TEST_ORG_ID);
        wallet.setBalance(new BigDecimal("100.00"));

        // When - Multiple operations
        wallet.setBalance(wallet.getBalance().add(new BigDecimal("0.01")));
        wallet.setBalance(wallet.getBalance().add(new BigDecimal("0.02")));
        wallet.setBalance(wallet.getBalance().subtract(new BigDecimal("0.01")));

        // Then - Precision is maintained
        assertEquals(new BigDecimal("100.02"), wallet.getBalance());
        assertEquals(0, new BigDecimal("100.02").compareTo(wallet.getBalance()));
    }
}