package com.adsummarybeast.adsummarybeast.service;

import com.adsummarybeast.adsummarybeast.model.AuditEvent;
import com.adsummarybeast.adsummarybeast.repository.AuditEventRepository;
import com.adsummarybeast.adsummarybeast.service.AuditService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuditServiceTest {

    @Mock
    private AuditEventRepository auditEventRepository;

    @Mock
    private HttpServletRequest httpServletRequest;

    @Mock
    private ServletRequestAttributes servletRequestAttributes;

    @InjectMocks
    private AuditService auditService;

    private AuditEvent testAuditEvent;
    private final Long TEST_USER_ID = 1L;
    private final Long TEST_ORG_ID = 2L;
    private final String TEST_ACTION = "LOGIN";
    private final String TEST_IP = "192.168.1.1";

    @BeforeEach
    void setUp() {
        testAuditEvent = new AuditEvent(TEST_ACTION, TEST_USER_ID, TEST_ORG_ID);
        testAuditEvent.setAuditId(1L);
        testAuditEvent.setIpAddress(TEST_IP);
        
        Map<String, Object> details = new HashMap<>();
        details.put("login_method", "email");
        details.put("success", true);
        testAuditEvent.setDetails(details);
    }

    // ========== logEvent Tests ==========

    @Test
    void logEvent_withProvidedIpAddress_savesEventWithCorrectData() {
        // Given
        Map<String, Object> details = new HashMap<>();
        details.put("test_key", "test_value");
        String providedIp = "10.0.0.1";

        when(auditEventRepository.save(any(AuditEvent.class))).thenReturn(testAuditEvent);

        // When
        auditService.logEvent(TEST_ACTION, TEST_USER_ID, TEST_ORG_ID, details, providedIp);

        // Then
        ArgumentCaptor<AuditEvent> eventCaptor = ArgumentCaptor.forClass(AuditEvent.class);
        verify(auditEventRepository).save(eventCaptor.capture());
        
        AuditEvent savedEvent = eventCaptor.getValue();
        assertEquals(TEST_ACTION, savedEvent.getAction());
        assertEquals(TEST_USER_ID, savedEvent.getUserId());
        assertEquals(TEST_ORG_ID, savedEvent.getOrganizationId());
        assertEquals(providedIp, savedEvent.getIpAddress());
        assertEquals(details, savedEvent.getDetails());
        assertNotNull(savedEvent.getCreatedAt());
    }

    @Test
    void logEvent_withoutIpAddress_getsIpFromRequest() {
        // Given
        Map<String, Object> details = new HashMap<>();
        details.put("test_key", "test_value");

        when(auditEventRepository.save(any(AuditEvent.class))).thenReturn(testAuditEvent);
        when(httpServletRequest.getHeader("X-Forwarded-For")).thenReturn(TEST_IP);

        try (MockedStatic<RequestContextHolder> requestContextHolder = mockStatic(RequestContextHolder.class)) {
            requestContextHolder.when(RequestContextHolder::getRequestAttributes).thenReturn(servletRequestAttributes);
            when(servletRequestAttributes.getRequest()).thenReturn(httpServletRequest);

            // When
            auditService.logEvent(TEST_ACTION, TEST_USER_ID, TEST_ORG_ID, details, null);

            // Then
            ArgumentCaptor<AuditEvent> eventCaptor = ArgumentCaptor.forClass(AuditEvent.class);
            verify(auditEventRepository).save(eventCaptor.capture());
            
            AuditEvent savedEvent = eventCaptor.getValue();
            assertEquals(TEST_IP, savedEvent.getIpAddress());
        }
    }

    @Test
    void logEvent_withoutRequestContext_handlesGracefully() {
        // Given
        Map<String, Object> details = new HashMap<>();
        details.put("test_key", "test_value");

        when(auditEventRepository.save(any(AuditEvent.class))).thenReturn(testAuditEvent);

        try (MockedStatic<RequestContextHolder> requestContextHolder = mockStatic(RequestContextHolder.class)) {
            requestContextHolder.when(RequestContextHolder::getRequestAttributes).thenReturn(null);

            // When
            auditService.logEvent(TEST_ACTION, TEST_USER_ID, TEST_ORG_ID, details, null);

            // Then
            ArgumentCaptor<AuditEvent> eventCaptor = ArgumentCaptor.forClass(AuditEvent.class);
            verify(auditEventRepository).save(eventCaptor.capture());
            
            AuditEvent savedEvent = eventCaptor.getValue();
            assertNull(savedEvent.getIpAddress());
        }
    }

    @Test
    void logEvent_withMultipleIpHeaders_usesFirstValidIp() {
        // Given
        Map<String, Object> details = new HashMap<>();
        String firstIp = "192.168.1.1";
        String secondIp = "10.0.0.1";

        when(auditEventRepository.save(any(AuditEvent.class))).thenReturn(testAuditEvent);
        when(httpServletRequest.getHeader("X-Forwarded-For")).thenReturn(firstIp + "," + secondIp);

        try (MockedStatic<RequestContextHolder> requestContextHolder = mockStatic(RequestContextHolder.class)) {
            requestContextHolder.when(RequestContextHolder::getRequestAttributes).thenReturn(servletRequestAttributes);
            when(servletRequestAttributes.getRequest()).thenReturn(httpServletRequest);

            // When
            auditService.logEvent(TEST_ACTION, TEST_USER_ID, TEST_ORG_ID, details, null);

            // Then
            ArgumentCaptor<AuditEvent> eventCaptor = ArgumentCaptor.forClass(AuditEvent.class);
            verify(auditEventRepository).save(eventCaptor.capture());
            
            AuditEvent savedEvent = eventCaptor.getValue();
            assertEquals(firstIp, savedEvent.getIpAddress());
        }
    }

    @Test
    void logEvent_withUnknownIpHeader_usesRemoteAddr() {
        // Given
        Map<String, Object> details = new HashMap<>();
        String remoteAddr = "127.0.0.1";

        when(auditEventRepository.save(any(AuditEvent.class))).thenReturn(testAuditEvent);
        when(httpServletRequest.getHeader("X-Forwarded-For")).thenReturn("unknown");
        when(httpServletRequest.getRemoteAddr()).thenReturn(remoteAddr);

        try (MockedStatic<RequestContextHolder> requestContextHolder = mockStatic(RequestContextHolder.class)) {
            requestContextHolder.when(RequestContextHolder::getRequestAttributes).thenReturn(servletRequestAttributes);
            when(servletRequestAttributes.getRequest()).thenReturn(httpServletRequest);

            // When
            auditService.logEvent(TEST_ACTION, TEST_USER_ID, TEST_ORG_ID, details, null);

            // Then
            ArgumentCaptor<AuditEvent> eventCaptor = ArgumentCaptor.forClass(AuditEvent.class);
            verify(auditEventRepository).save(eventCaptor.capture());
            
            AuditEvent savedEvent = eventCaptor.getValue();
            assertEquals(remoteAddr, savedEvent.getIpAddress());
        }
    }

    @Test
    void logEvent_withNullDetails_setsNullDetails() {
        // Given
        when(auditEventRepository.save(any(AuditEvent.class))).thenReturn(testAuditEvent);

        // When
        auditService.logEvent(TEST_ACTION, TEST_USER_ID, TEST_ORG_ID, null, TEST_IP);

        // Then
        ArgumentCaptor<AuditEvent> eventCaptor = ArgumentCaptor.forClass(AuditEvent.class);
        verify(auditEventRepository).save(eventCaptor.capture());
        
        AuditEvent savedEvent = eventCaptor.getValue();
        assertNull(savedEvent.getDetails()); // Service directly sets null details
    }

    // ========== getOrganizationAuditLogs Tests ==========

    @Test
    void getOrganizationAuditLogs_returnsPagedResults() {
        // Given
        List<AuditEvent> events = Arrays.asList(testAuditEvent);
        Page<AuditEvent> page = new PageImpl<>(events);
        Pageable pageable = PageRequest.of(0, 10);

        when(auditEventRepository.findByOrganizationIdOrderByCreatedAtDesc(TEST_ORG_ID, pageable))
                .thenReturn(page);

        // When
        Page<AuditEvent> result = auditService.getOrganizationAuditLogs(TEST_ORG_ID, 0, 10);

        // Then
        assertSame(page, result);
        verify(auditEventRepository).findByOrganizationIdOrderByCreatedAtDesc(TEST_ORG_ID, pageable);
    }

    @Test
    void getOrganizationAuditLogs_withDifferentPageSize_usesCorrectPageable() {
        // Given
        Page<AuditEvent> page = new PageImpl<>(Collections.emptyList());
        Pageable expectedPageable = PageRequest.of(2, 5);

        when(auditEventRepository.findByOrganizationIdOrderByCreatedAtDesc(TEST_ORG_ID, expectedPageable))
                .thenReturn(page);

        // When
        Page<AuditEvent> result = auditService.getOrganizationAuditLogs(TEST_ORG_ID, 2, 5);

        // Then
        assertSame(page, result);
        verify(auditEventRepository).findByOrganizationIdOrderByCreatedAtDesc(TEST_ORG_ID, expectedPageable);
    }

    // ========== getUserAuditLogs Tests ==========

    @Test
    void getUserAuditLogs_returnsPagedResults() {
        // Given
        List<AuditEvent> events = Arrays.asList(testAuditEvent);
        Page<AuditEvent> page = new PageImpl<>(events);
        Pageable pageable = PageRequest.of(0, 10);

        when(auditEventRepository.findByUserIdOrderByCreatedAtDesc(TEST_USER_ID, pageable))
                .thenReturn(page);

        // When
        Page<AuditEvent> result = auditService.getUserAuditLogs(TEST_USER_ID, 0, 10);

        // Then
        assertSame(page, result);
        verify(auditEventRepository).findByUserIdOrderByCreatedAtDesc(TEST_USER_ID, pageable);
    }

    // ========== getAuditLogsByDateRange Tests ==========

    @Test
    void getAuditLogsByDateRange_returnsEventsInRange() {
        // Given
        LocalDateTime start = LocalDateTime.now().minusDays(7);
        LocalDateTime end = LocalDateTime.now();
        List<AuditEvent> events = Arrays.asList(testAuditEvent);

        when(auditEventRepository.findByUserIdAndCreatedAtBetween(TEST_USER_ID, start, end))
                .thenReturn(events);

        // When
        List<AuditEvent> result = auditService.getAuditLogsByDateRange(TEST_USER_ID, start, end);

        // Then
        assertSame(events, result);
        verify(auditEventRepository).findByUserIdAndCreatedAtBetween(TEST_USER_ID, start, end);
    }

    @Test
    void getAuditLogsByDateRange_withEmptyRange_returnsEmptyList() {
        // Given
        LocalDateTime start = LocalDateTime.now();
        LocalDateTime end = LocalDateTime.now().minusDays(1); // Invalid range

        when(auditEventRepository.findByUserIdAndCreatedAtBetween(TEST_USER_ID, start, end))
                .thenReturn(Collections.emptyList());

        // When
        List<AuditEvent> result = auditService.getAuditLogsByDateRange(TEST_USER_ID, start, end);

        // Then
        assertTrue(result.isEmpty());
        verify(auditEventRepository).findByUserIdAndCreatedAtBetween(TEST_USER_ID, start, end);
    }

    // ========== getAuditLogsByActions Tests ==========

    @Test
    void getAuditLogsByActions_returnsMatchingEvents() {
        // Given
        String[] actions = {"LOGIN", "LOGOUT", "PURCHASE"};
        List<AuditEvent> events = Arrays.asList(testAuditEvent);

        when(auditEventRepository.findByOrganizationAndActions(TEST_ORG_ID, Arrays.asList(actions)))
                .thenReturn(events);

        // When
        List<AuditEvent> result = auditService.getAuditLogsByActions(TEST_ORG_ID, actions);

        // Then
        assertSame(events, result);
        verify(auditEventRepository).findByOrganizationAndActions(TEST_ORG_ID, Arrays.asList(actions));
    }

    @Test
    void getAuditLogsByActions_withSingleAction_returnsMatchingEvents() {
        // Given
        String[] actions = {"LOGIN"};
        List<AuditEvent> events = Arrays.asList(testAuditEvent);

        when(auditEventRepository.findByOrganizationAndActions(TEST_ORG_ID, Arrays.asList(actions)))
                .thenReturn(events);

        // When
        List<AuditEvent> result = auditService.getAuditLogsByActions(TEST_ORG_ID, actions);

        // Then
        assertSame(events, result);
        verify(auditEventRepository).findByOrganizationAndActions(TEST_ORG_ID, Arrays.asList(actions));
    }

    @Test
    void getAuditLogsByActions_withNoMatchingActions_returnsEmptyList() {
        // Given
        String[] actions = {"NONEXISTENT_ACTION"};

        when(auditEventRepository.findByOrganizationAndActions(TEST_ORG_ID, Arrays.asList(actions)))
                .thenReturn(Collections.emptyList());

        // When
        List<AuditEvent> result = auditService.getAuditLogsByActions(TEST_ORG_ID, actions);

        // Then
        assertTrue(result.isEmpty());
        verify(auditEventRepository).findByOrganizationAndActions(TEST_ORG_ID, Arrays.asList(actions));
    }

    // ========== searchAuditLogsByDetails Tests ==========

    @Test
    void searchAuditLogsByDetails_returnsMatchingEvents() {
        // Given
        String jsonFilter = "{\"login_method\": \"email\"}";
        List<AuditEvent> events = Arrays.asList(testAuditEvent);

        when(auditEventRepository.findByDetailsContaining(jsonFilter))
                .thenReturn(events);

        // When
        List<AuditEvent> result = auditService.searchAuditLogsByDetails(jsonFilter);

        // Then
        assertSame(events, result);
        verify(auditEventRepository).findByDetailsContaining(jsonFilter);
    }

    @Test
    void searchAuditLogsByDetails_withComplexJsonFilter_returnsMatchingEvents() {
        // Given
        String jsonFilter = "{\"success\": true, \"login_method\": \"email\"}";
        List<AuditEvent> events = Arrays.asList(testAuditEvent);

        when(auditEventRepository.findByDetailsContaining(jsonFilter))
                .thenReturn(events);

        // When
        List<AuditEvent> result = auditService.searchAuditLogsByDetails(jsonFilter);

        // Then
        assertSame(events, result);
        verify(auditEventRepository).findByDetailsContaining(jsonFilter);
    }

    @Test
    void searchAuditLogsByDetails_withNoMatches_returnsEmptyList() {
        // Given
        String jsonFilter = "{\"nonexistent_field\": \"value\"}";

        when(auditEventRepository.findByDetailsContaining(jsonFilter))
                .thenReturn(Collections.emptyList());

        // When
        List<AuditEvent> result = auditService.searchAuditLogsByDetails(jsonFilter);

        // Then
        assertTrue(result.isEmpty());
        verify(auditEventRepository).findByDetailsContaining(jsonFilter);
    }

    // ========== Edge Cases and Error Scenarios ==========

    @Test
    void logEvent_withExceptionInIpDetection_handlesGracefully() {
        // Given
        Map<String, Object> details = new HashMap<>();
        details.put("test_key", "test_value");

        when(auditEventRepository.save(any(AuditEvent.class))).thenReturn(testAuditEvent);

        try (MockedStatic<RequestContextHolder> requestContextHolder = mockStatic(RequestContextHolder.class)) {
            requestContextHolder.when(RequestContextHolder::getRequestAttributes)
                    .thenThrow(new RuntimeException("Request context error"));

            // When
            auditService.logEvent(TEST_ACTION, TEST_USER_ID, TEST_ORG_ID, details, null);

            // Then
            ArgumentCaptor<AuditEvent> eventCaptor = ArgumentCaptor.forClass(AuditEvent.class);
            verify(auditEventRepository).save(eventCaptor.capture());
            
            AuditEvent savedEvent = eventCaptor.getValue();
            assertNull(savedEvent.getIpAddress());
        }
    }

    @Test
    void logEvent_withNullAction_createsEventWithNullAction() {
        // Given
        Map<String, Object> details = new HashMap<>();

        when(auditEventRepository.save(any(AuditEvent.class))).thenReturn(testAuditEvent);

        // When
        auditService.logEvent(null, TEST_USER_ID, TEST_ORG_ID, details, TEST_IP);

        // Then
        ArgumentCaptor<AuditEvent> eventCaptor = ArgumentCaptor.forClass(AuditEvent.class);
        verify(auditEventRepository).save(eventCaptor.capture());
        
        AuditEvent savedEvent = eventCaptor.getValue();
        assertNull(savedEvent.getAction());
    }

    @Test
    void logEvent_withNullUserId_createsEventWithNullUserId() {
        // Given
        Map<String, Object> details = new HashMap<>();

        when(auditEventRepository.save(any(AuditEvent.class))).thenReturn(testAuditEvent);

        // When
        auditService.logEvent(TEST_ACTION, null, TEST_ORG_ID, details, TEST_IP);

        // Then
        ArgumentCaptor<AuditEvent> eventCaptor = ArgumentCaptor.forClass(AuditEvent.class);
        verify(auditEventRepository).save(eventCaptor.capture());
        
        AuditEvent savedEvent = eventCaptor.getValue();
        assertNull(savedEvent.getUserId());
    }

    @Test
    void logEvent_withNullOrganizationId_createsEventWithNullOrganizationId() {
        // Given
        Map<String, Object> details = new HashMap<>();

        when(auditEventRepository.save(any(AuditEvent.class))).thenReturn(testAuditEvent);

        // When
        auditService.logEvent(TEST_ACTION, TEST_USER_ID, null, details, TEST_IP);

        // Then
        ArgumentCaptor<AuditEvent> eventCaptor = ArgumentCaptor.forClass(AuditEvent.class);
        verify(auditEventRepository).save(eventCaptor.capture());
        
        AuditEvent savedEvent = eventCaptor.getValue();
        assertNull(savedEvent.getOrganizationId());
    }

    @Test
    void getAuditLogsByDateRange_withNullDates_handlesGracefully() {
        // Given
        when(auditEventRepository.findByUserIdAndCreatedAtBetween(TEST_USER_ID, null, null))
                .thenReturn(Collections.emptyList());

        // When
        List<AuditEvent> result = auditService.getAuditLogsByDateRange(TEST_USER_ID, null, null);

        // Then
        assertTrue(result.isEmpty());
        verify(auditEventRepository).findByUserIdAndCreatedAtBetween(TEST_USER_ID, null, null);
    }

    @Test
    void searchAuditLogsByDetails_withNullFilter_handlesGracefully() {
        // Given
        when(auditEventRepository.findByDetailsContaining(null))
                .thenReturn(Collections.emptyList());

        // When
        List<AuditEvent> result = auditService.searchAuditLogsByDetails(null);

        // Then
        assertTrue(result.isEmpty());
        verify(auditEventRepository).findByDetailsContaining(null);
    }

    @Test
    void logEvent_withEmptyIpHeader_usesRemoteAddr() {
        // Given
        Map<String, Object> details = new HashMap<>();
        String remoteAddr = "127.0.0.1";

        when(auditEventRepository.save(any(AuditEvent.class))).thenReturn(testAuditEvent);
        when(httpServletRequest.getHeader("X-Forwarded-For")).thenReturn("");
        when(httpServletRequest.getRemoteAddr()).thenReturn(remoteAddr);

        try (MockedStatic<RequestContextHolder> requestContextHolder = mockStatic(RequestContextHolder.class)) {
            requestContextHolder.when(RequestContextHolder::getRequestAttributes).thenReturn(servletRequestAttributes);
            when(servletRequestAttributes.getRequest()).thenReturn(httpServletRequest);

            // When
            auditService.logEvent(TEST_ACTION, TEST_USER_ID, TEST_ORG_ID, details, null);

            // Then
            ArgumentCaptor<AuditEvent> eventCaptor = ArgumentCaptor.forClass(AuditEvent.class);
            verify(auditEventRepository).save(eventCaptor.capture());
            
            AuditEvent savedEvent = eventCaptor.getValue();
            assertEquals(remoteAddr, savedEvent.getIpAddress());
        }
    }

    @Test
    void logEvent_withWhitespaceIpHeader_usesWhitespaceIp() {
        // Given
        Map<String, Object> details = new HashMap<>();
        String whitespaceIp = "   ";

        when(auditEventRepository.save(any(AuditEvent.class))).thenReturn(testAuditEvent);
        when(httpServletRequest.getHeader("X-Forwarded-For")).thenReturn(whitespaceIp);

        try (MockedStatic<RequestContextHolder> requestContextHolder = mockStatic(RequestContextHolder.class)) {
            requestContextHolder.when(RequestContextHolder::getRequestAttributes).thenReturn(servletRequestAttributes);
            when(servletRequestAttributes.getRequest()).thenReturn(httpServletRequest);

            // When
            auditService.logEvent(TEST_ACTION, TEST_USER_ID, TEST_ORG_ID, details, null);

            // Then
            ArgumentCaptor<AuditEvent> eventCaptor = ArgumentCaptor.forClass(AuditEvent.class);
            verify(auditEventRepository).save(eventCaptor.capture());
            
            AuditEvent savedEvent = eventCaptor.getValue();
            assertEquals(whitespaceIp, savedEvent.getIpAddress()); // Whitespace string has length > 0, so it's returned
        }
    }
}
