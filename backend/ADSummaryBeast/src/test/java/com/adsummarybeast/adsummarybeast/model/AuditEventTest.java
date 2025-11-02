package com.adsummarybeast.adsummarybeast.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class AuditEventTest {

    private final String TEST_ACTION = "USER_LOGIN";
    private final Long TEST_USER_ID = 1L;
    private final Long TEST_ORG_ID = 100L;
    private final String TEST_IP_ADDRESS = "192.168.1.1";

    // ========== Constructor Tests ==========

    @Test
    void noArgsConstructor_initializesDefaultValues() {
        // When
        AuditEvent event = new AuditEvent();

        // Then
        assertNotNull(event);
        assertNull(event.getAuditId());
        assertNull(event.getAction());
        assertNull(event.getUserId());
        assertNull(event.getOrganizationId());
        assertNull(event.getIpAddress());
        
        // Verify details is initialized as empty HashMap
        assertNotNull(event.getDetails());
        assertTrue(event.getDetails().isEmpty());
        assertTrue(event.getDetails() instanceof HashMap);
        
        // Verify createdAt is set to current time (within 1 second tolerance)
        assertNotNull(event.getCreatedAt());
        LocalDateTime now = LocalDateTime.now();
        long secondsDiff = ChronoUnit.SECONDS.between(event.getCreatedAt(), now);
        assertTrue(Math.abs(secondsDiff) <= 1, 
                "CreatedAt should be set to current time within 1 second tolerance");
    }

    @Test
    void parameterizedConstructor_setsFieldsCorrectly() {
        // When
        AuditEvent event = new AuditEvent(TEST_ACTION, TEST_USER_ID, TEST_ORG_ID);

        // Then
        assertNotNull(event);
        assertNull(event.getAuditId()); // ID is null until persisted
        assertEquals(TEST_ACTION, event.getAction());
        assertEquals(TEST_USER_ID, event.getUserId());
        assertEquals(TEST_ORG_ID, event.getOrganizationId());
        assertNull(event.getIpAddress()); // Not set in constructor
        
        // Verify details is initialized as empty HashMap
        assertNotNull(event.getDetails());
        assertTrue(event.getDetails().isEmpty());
        
        // Verify createdAt is set
        assertNotNull(event.getCreatedAt());
        LocalDateTime now = LocalDateTime.now();
        long secondsDiff = ChronoUnit.SECONDS.between(event.getCreatedAt(), now);
        assertTrue(Math.abs(secondsDiff) <= 1);
    }

    @Test
    void parameterizedConstructor_withNullValues_acceptsNulls() {
        // When
        AuditEvent event = new AuditEvent(null, null, null);

        // Then
        assertNotNull(event);
        assertNull(event.getAction());
        assertNull(event.getUserId());
        assertNull(event.getOrganizationId());
        
        // Even with null parameters, details and createdAt should be initialized
        assertNotNull(event.getDetails());
        assertNotNull(event.getCreatedAt());
    }

    // ========== Getter and Setter Tests ==========

    @Test
    void setAndGetAuditId_worksCorrectly() {
        // Given
        AuditEvent event = new AuditEvent();
        Long expectedId = 123L;

        // When
        event.setAuditId(expectedId);

        // Then
        assertEquals(expectedId, event.getAuditId());
    }

    @Test
    void setAndGetAction_worksCorrectly() {
        // Given
        AuditEvent event = new AuditEvent();
        String expectedAction = "PASSWORD_CHANGE";

        // When
        event.setAction(expectedAction);

        // Then
        assertEquals(expectedAction, event.getAction());
    }

    @Test
    void setAndGetUserId_worksCorrectly() {
        // Given
        AuditEvent event = new AuditEvent();
        Long expectedUserId = 456L;

        // When
        event.setUserId(expectedUserId);

        // Then
        assertEquals(expectedUserId, event.getUserId());
    }

    @Test
    void setAndGetOrganizationId_worksCorrectly() {
        // Given
        AuditEvent event = new AuditEvent();
        Long expectedOrgId = 789L;

        // When
        event.setOrganizationId(expectedOrgId);

        // Then
        assertEquals(expectedOrgId, event.getOrganizationId());
    }

    @Test
    void setAndGetIpAddress_worksCorrectly() {
        // Given
        AuditEvent event = new AuditEvent();

        // When
        event.setIpAddress(TEST_IP_ADDRESS);

        // Then
        assertEquals(TEST_IP_ADDRESS, event.getIpAddress());
    }

    @Test
    void setAndGetDetails_worksCorrectly() {
        // Given
        AuditEvent event = new AuditEvent();
        Map<String, Object> expectedDetails = new HashMap<>();
        expectedDetails.put("key1", "value1");
        expectedDetails.put("key2", 123);
        expectedDetails.put("key3", true);

        // When
        event.setDetails(expectedDetails);

        // Then
        assertEquals(expectedDetails, event.getDetails());
        assertEquals("value1", event.getDetails().get("key1"));
        assertEquals(123, event.getDetails().get("key2"));
        assertEquals(true, event.getDetails().get("key3"));
    }

    @Test
    void setAndGetCreatedAt_worksCorrectly() {
        // Given
        AuditEvent event = new AuditEvent();
        LocalDateTime expectedDateTime = LocalDateTime.of(2024, 1, 15, 10, 30, 0);

        // When
        event.setCreatedAt(expectedDateTime);

        // Then
        assertEquals(expectedDateTime, event.getCreatedAt());
    }

    // ========== Details Map Manipulation Tests ==========

    @Test
    void details_canBeModifiedAfterInitialization() {
        // Given
        AuditEvent event = new AuditEvent();
        Map<String, Object> details = event.getDetails();

        // When
        details.put("field1", "value1");
        details.put("field2", 42);

        // Then
        assertEquals(2, event.getDetails().size());
        assertEquals("value1", event.getDetails().get("field1"));
        assertEquals(42, event.getDetails().get("field2"));
    }

    @Test
    void details_canBeReplacedWithNewMap() {
        // Given
        AuditEvent event = new AuditEvent(TEST_ACTION, TEST_USER_ID, TEST_ORG_ID);
        event.getDetails().put("old_key", "old_value");

        Map<String, Object> newDetails = new HashMap<>();
        newDetails.put("new_key", "new_value");

        // When
        event.setDetails(newDetails);

        // Then
        assertEquals(1, event.getDetails().size());
        assertEquals("new_value", event.getDetails().get("new_key"));
        assertNull(event.getDetails().get("old_key"));
    }

    @Test
    void details_supportsComplexDataTypes() {
        // Given
        AuditEvent event = new AuditEvent();
        Map<String, Object> complexDetails = new HashMap<>();
        
        Map<String, String> nestedMap = new HashMap<>();
        nestedMap.put("nested_key", "nested_value");
        
        complexDetails.put("string", "text");
        complexDetails.put("integer", 123);
        complexDetails.put("double", 45.67);
        complexDetails.put("boolean", true);
        complexDetails.put("nested", nestedMap);

        // When
        event.setDetails(complexDetails);

        // Then
        assertEquals("text", event.getDetails().get("string"));
        assertEquals(123, event.getDetails().get("integer"));
        assertEquals(45.67, event.getDetails().get("double"));
        assertEquals(true, event.getDetails().get("boolean"));
        
        @SuppressWarnings("unchecked")
        Map<String, String> retrievedNested = (Map<String, String>) event.getDetails().get("nested");
        assertEquals("nested_value", retrievedNested.get("nested_key"));
    }

    // ========== Null Handling Tests ==========

    @Test
    void setters_acceptNullValues() {
        // Given
        AuditEvent event = new AuditEvent(TEST_ACTION, TEST_USER_ID, TEST_ORG_ID);

        // When
        event.setAuditId(null);
        event.setAction(null);
        event.setUserId(null);
        event.setOrganizationId(null);
        event.setIpAddress(null);
        event.setDetails(null);
        event.setCreatedAt(null);

        // Then
        assertNull(event.getAuditId());
        assertNull(event.getAction());
        assertNull(event.getUserId());
        assertNull(event.getOrganizationId());
        assertNull(event.getIpAddress());
        assertNull(event.getDetails());
        assertNull(event.getCreatedAt());
    }

    @Test
    void setDetails_withNullMap_acceptsNull() {
        // Given
        AuditEvent event = new AuditEvent();
        assertNotNull(event.getDetails()); // Initially not null

        // When
        event.setDetails(null);

        // Then
        assertNull(event.getDetails());
    }

    // ========== Complete Object Tests ==========

    @Test
    void completeAuditEvent_allFieldsSet_retrievesCorrectly() {
        // Given
        AuditEvent event = new AuditEvent(TEST_ACTION, TEST_USER_ID, TEST_ORG_ID);
        Long auditId = 999L;
        LocalDateTime createdAt = LocalDateTime.of(2024, 6, 15, 14, 30, 0);
        
        Map<String, Object> details = new HashMap<>();
        details.put("operation", "update");
        details.put("resource_id", 456);
        details.put("success", true);

        // When
        event.setAuditId(auditId);
        event.setIpAddress(TEST_IP_ADDRESS);
        event.setDetails(details);
        event.setCreatedAt(createdAt);

        // Then
        assertEquals(auditId, event.getAuditId());
        assertEquals(TEST_ACTION, event.getAction());
        assertEquals(TEST_USER_ID, event.getUserId());
        assertEquals(TEST_ORG_ID, event.getOrganizationId());
        assertEquals(TEST_IP_ADDRESS, event.getIpAddress());
        assertEquals(details, event.getDetails());
        assertEquals(createdAt, event.getCreatedAt());
    }

    @Test
    void twoAuditEvents_withSameData_haveIndependentDetails() {
        // Given
        AuditEvent event1 = new AuditEvent(TEST_ACTION, TEST_USER_ID, TEST_ORG_ID);
        AuditEvent event2 = new AuditEvent(TEST_ACTION, TEST_USER_ID, TEST_ORG_ID);

        // When
        event1.getDetails().put("key1", "value1");
        event2.getDetails().put("key2", "value2");

        // Then
        assertTrue(event1.getDetails().containsKey("key1"));
        assertFalse(event1.getDetails().containsKey("key2"));
        
        assertTrue(event2.getDetails().containsKey("key2"));
        assertFalse(event2.getDetails().containsKey("key1"));
    }

    // ========== IP Address Format Tests ==========

    @Test
    void ipAddress_supportsIPv4Format() {
        // Given
        AuditEvent event = new AuditEvent();
        String ipv4 = "192.168.1.100";

        // When
        event.setIpAddress(ipv4);

        // Then
        assertEquals(ipv4, event.getIpAddress());
    }

    @Test
    void ipAddress_supportsIPv6Format() {
        // Given
        AuditEvent event = new AuditEvent();
        String ipv6 = "2001:0db8:85a3:0000:0000:8a2e:0370:7334";

        // When
        event.setIpAddress(ipv6);

        // Then
        assertEquals(ipv6, event.getIpAddress());
    }

    @Test
    void ipAddress_supportsLocalhostFormat() {
        // Given
        AuditEvent event = new AuditEvent();
        String localhost = "127.0.0.1";

        // When
        event.setIpAddress(localhost);

        // Then
        assertEquals(localhost, event.getIpAddress());
    }

    // ========== Edge Cases ==========

    @Test
    void action_supportsLongStrings() {
        // Given
        AuditEvent event = new AuditEvent();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10; i++) {
            sb.append("VERY_LONG_ACTION_NAME_");
        }
        String longAction = sb.toString();

        // When
        event.setAction(longAction);

        // Then
        assertEquals(longAction, event.getAction());
        assertTrue(event.getAction().length() > 100);
    }

    @Test
    void details_supportsEmptyMap() {
        // Given
        AuditEvent event = new AuditEvent();
        Map<String, Object> emptyDetails = new HashMap<>();

        // When
        event.setDetails(emptyDetails);

        // Then
        assertNotNull(event.getDetails());
        assertTrue(event.getDetails().isEmpty());
        assertEquals(0, event.getDetails().size());
    }

    @Test
    void createdAt_preservesNanosecondPrecision() {
        // Given
        AuditEvent event = new AuditEvent();
        LocalDateTime preciseTime = LocalDateTime.of(2024, 1, 1, 12, 0, 0, 123456789);

        // When
        event.setCreatedAt(preciseTime);

        // Then
        assertEquals(preciseTime, event.getCreatedAt());
        assertEquals(123456789, event.getCreatedAt().getNano());
    }

    @Test
    void userId_supportsLargeValues() {
        // Given
        AuditEvent event = new AuditEvent();
        Long largeUserId = Long.MAX_VALUE;

        // When
        event.setUserId(largeUserId);

        // Then
        assertEquals(largeUserId, event.getUserId());
    }

    @Test
    void organizationId_supportsLargeValues() {
        // Given
        AuditEvent event = new AuditEvent();
        Long largeOrgId = Long.MAX_VALUE;

        // When
        event.setOrganizationId(largeOrgId);

        // Then
        assertEquals(largeOrgId, event.getOrganizationId());
    }
}