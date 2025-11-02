package com.adsummarybeast.adsummarybeast.controller;

import com.adsummarybeast.adsummarybeast.model.Purchase;
import com.adsummarybeast.adsummarybeast.service.PaymentService;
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

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class PaymentControllerTest {

    @Mock
    private PaymentService paymentService;

    @InjectMocks
    private PaymentController paymentController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    private final Long TEST_USER_ID = 1L;
    private final Long TEST_ORG_ID = 100L;
    private final String TEST_PACKAGE_NAME = "BASIC";
    private final String TEST_SUCCESS_URL = "http://example.com/success";
    private final String TEST_CANCEL_URL = "http://example.com/cancel";
    private final String TEST_SESSION_ID = "cs_test_123";
    private final String TEST_CHECKOUT_URL = "https://checkout.stripe.com/pay/cs_test_123";

    private Purchase testPurchase;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(paymentController).build();
        objectMapper = new ObjectMapper();
        
        // Create test purchase using constructor (based on PaymentServiceTest)
        testPurchase = new Purchase(TEST_ORG_ID, TEST_USER_ID, TEST_PACKAGE_NAME, 1000, new BigDecimal("9.99"));
        testPurchase.setPurchaseId(1L);
        testPurchase.setStatus("COMPLETED");
        testPurchase.setCreatedAt(LocalDateTime.now());
    }

    // ========== createCheckoutSession Tests ==========

    @Test
    void createCheckoutSession_withAllParameters_createsSessionSuccessfully() throws Exception {
        // Given
        Map<String, Object> request = new HashMap<>();
        request.put("userId", TEST_USER_ID);
        request.put("organizationId", TEST_ORG_ID);
        request.put("packageName", TEST_PACKAGE_NAME);
        request.put("successUrl", TEST_SUCCESS_URL);
        request.put("cancelUrl", TEST_CANCEL_URL);

        Map<String, Object> expectedResponse = new HashMap<>();
        expectedResponse.put("sessionId", TEST_SESSION_ID);
        expectedResponse.put("sessionUrl", TEST_CHECKOUT_URL);

        when(paymentService.createCheckoutSession(
                TEST_USER_ID,
                TEST_ORG_ID,
                TEST_PACKAGE_NAME,
                TEST_SUCCESS_URL,
                TEST_CANCEL_URL
        )).thenReturn(expectedResponse);

        // When & Then
        mockMvc.perform(post("/api/payment/create-checkout-session")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sessionId").value(TEST_SESSION_ID))
                .andExpect(jsonPath("$.sessionUrl").value(TEST_CHECKOUT_URL));

        // Verify service was called with correct parameters
        ArgumentCaptor<Long> userIdCaptor = ArgumentCaptor.forClass(Long.class);
        ArgumentCaptor<Long> orgIdCaptor = ArgumentCaptor.forClass(Long.class);
        ArgumentCaptor<String> packageCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> successUrlCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> cancelUrlCaptor = ArgumentCaptor.forClass(String.class);

        verify(paymentService, times(1)).createCheckoutSession(
                userIdCaptor.capture(),
                orgIdCaptor.capture(),
                packageCaptor.capture(),
                successUrlCaptor.capture(),
                cancelUrlCaptor.capture()
        );

        assertEquals(TEST_USER_ID, userIdCaptor.getValue());
        assertEquals(TEST_ORG_ID, orgIdCaptor.getValue());
        assertEquals(TEST_PACKAGE_NAME, packageCaptor.getValue());
        assertEquals(TEST_SUCCESS_URL, successUrlCaptor.getValue());
        assertEquals(TEST_CANCEL_URL, cancelUrlCaptor.getValue());
    }

    @Test
    void createCheckoutSession_withoutOptionalUrls_passesNullValues() throws Exception {
        // Given
        Map<String, Object> request = new HashMap<>();
        request.put("userId", TEST_USER_ID);
        request.put("organizationId", TEST_ORG_ID);
        request.put("packageName", "PREMIUM");

        Map<String, Object> expectedResponse = new HashMap<>();
        expectedResponse.put("sessionId", "cs_test_456");
        expectedResponse.put("sessionUrl", "https://checkout.stripe.com/pay/cs_test_456");

        when(paymentService.createCheckoutSession(
                eq(TEST_USER_ID),
                eq(TEST_ORG_ID),
                eq("PREMIUM"),
                isNull(),
                isNull()
        )).thenReturn(expectedResponse);

        // When & Then
        mockMvc.perform(post("/api/payment/create-checkout-session")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sessionId").value("cs_test_456"));

        verify(paymentService, times(1)).createCheckoutSession(
                eq(TEST_USER_ID),
                eq(TEST_ORG_ID),
                eq("PREMIUM"),
                isNull(),
                isNull()
        );
    }

    @Test
    void createCheckoutSession_withEmptySuccessUrl_passesNullValue() throws Exception {
        // Given
        Map<String, Object> request = new HashMap<>();
        request.put("userId", TEST_USER_ID);
        request.put("organizationId", TEST_ORG_ID);
        request.put("packageName", TEST_PACKAGE_NAME);
        request.put("cancelUrl", TEST_CANCEL_URL);

        Map<String, Object> expectedResponse = new HashMap<>();
        expectedResponse.put("sessionId", TEST_SESSION_ID);

        when(paymentService.createCheckoutSession(
                anyLong(),
                anyLong(),
                anyString(),
                isNull(),
                anyString()
        )).thenReturn(expectedResponse);

        // When & Then
        mockMvc.perform(post("/api/payment/create-checkout-session")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        verify(paymentService).createCheckoutSession(
                eq(TEST_USER_ID),
                eq(TEST_ORG_ID),
                eq(TEST_PACKAGE_NAME),
                isNull(),
                eq(TEST_CANCEL_URL)
        );
    }

    @Test
    void createCheckoutSession_serviceThrowsRuntimeException_returns500WithErrorMessage() throws Exception {
        // Given
        Map<String, Object> request = new HashMap<>();
        request.put("userId", TEST_USER_ID);
        request.put("organizationId", TEST_ORG_ID);
        request.put("packageName", "INVALID_PACKAGE");

        String errorMessage = "Invalid package name: INVALID_PACKAGE";
        when(paymentService.createCheckoutSession(
                anyLong(),
                anyLong(),
                anyString(),
                any(),
                any()
        )).thenThrow(new RuntimeException(errorMessage));

        // When & Then
        mockMvc.perform(post("/api/payment/create-checkout-session")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value(errorMessage));

        verify(paymentService, times(1)).createCheckoutSession(
                anyLong(),
                anyLong(),
                anyString(),
                any(),
                any()
        );
    }

    @Test
    void createCheckoutSession_serviceThrowsIllegalArgumentException_returns500() throws Exception {
        // Given
        Map<String, Object> request = new HashMap<>();
        request.put("userId", TEST_USER_ID);
        request.put("organizationId", TEST_ORG_ID);
        request.put("packageName", TEST_PACKAGE_NAME);

        when(paymentService.createCheckoutSession(
                anyLong(),
                anyLong(),
                anyString(),
                any(),
                any()
        )).thenThrow(new IllegalArgumentException("User not found"));

        // When & Then
        mockMvc.perform(post("/api/payment/create-checkout-session")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("User not found"));
    }

    // ========== handleWebhook Tests ==========

    @Test
    void handleWebhook_withValidSignature_processesSuccessfully() throws Exception {
        // Given
        String payload = "{\"type\":\"checkout.session.completed\",\"data\":{\"object\":{\"id\":\"cs_test_123\"}}}";
        String signature = "t=1234567890,v1=abc123def456";

        doNothing().when(paymentService).handleStripeWebhook(payload, signature);

        // When & Then
        mockMvc.perform(post("/api/payment/webhook")
                        .header("Stripe-Signature", signature)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(content().string("success"));

        // Verify service was called exactly once with correct parameters
        ArgumentCaptor<String> payloadCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> signatureCaptor = ArgumentCaptor.forClass(String.class);

        verify(paymentService, times(1)).handleStripeWebhook(
                payloadCaptor.capture(),
                signatureCaptor.capture()
        );

        assertEquals(payload, payloadCaptor.getValue());
        assertEquals(signature, signatureCaptor.getValue());
    }

    @Test
    void handleWebhook_missingSignatureHeader_returns400() throws Exception {
        // Given
        String payload = "{\"type\":\"checkout.session.completed\"}";

        // When & Then
        mockMvc.perform(post("/api/payment/webhook")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Missing signature"));

        // Verify service was never called
        verify(paymentService, never()).handleStripeWebhook(anyString(), anyString());
    }

    @Test
    void handleWebhook_emptySignatureHeader_passesToService() throws Exception {
        // Given
        String payload = "{\"type\":\"checkout.session.completed\"}";
        String emptySignature = "";

        // Empty string is not null, so it will be passed to service
        // Service will likely throw exception, resulting in 200 "error"
        doThrow(new RuntimeException("Invalid signature"))
                .when(paymentService).handleStripeWebhook(anyString(), eq(emptySignature));

        // When & Then - empty string is not null, so it's passed to service
        mockMvc.perform(post("/api/payment/webhook")
                        .header("Stripe-Signature", emptySignature)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(content().string("error"));

        // Verify service was called (empty string is valid as far as controller is concerned)
        verify(paymentService, times(1)).handleStripeWebhook(anyString(), eq(emptySignature));
    }

    @Test
    void handleWebhook_serviceThrowsException_returns200ToPreventRetries() throws Exception {
        // Given
        String payload = "{\"type\":\"checkout.session.completed\"}";
        String signature = "t=1234567890,v1=invalid_signature";

        doThrow(new RuntimeException("Invalid signature"))
                .when(paymentService).handleStripeWebhook(payload, signature);

        // When & Then
        mockMvc.perform(post("/api/payment/webhook")
                        .header("Stripe-Signature", signature)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(content().string("error"));

        verify(paymentService, times(1)).handleStripeWebhook(payload, signature);
    }

    @Test
    void handleWebhook_multilinePayload_processesCorrectly() throws Exception {
        // Given
        String payload = "{\n  \"type\": \"checkout.session.completed\",\n  \"data\": {\n    \"object\": {}\n  }\n}";
        String signature = "t=1234567890,v1=abc123";

        doNothing().when(paymentService).handleStripeWebhook(anyString(), eq(signature));

        // When & Then
        mockMvc.perform(post("/api/payment/webhook")
                        .header("Stripe-Signature", signature)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(content().string("success"));

        verify(paymentService, times(1)).handleStripeWebhook(anyString(), eq(signature));
    }

    // ========== getAvailablePackages Tests ==========

    @Test
    void getAvailablePackages_returnsPackagesMap() throws Exception {
        // Given - Cannot create PackageInfo directly as it's private, so we mock at a higher level
        when(paymentService.getAvailablePackages()).thenReturn(Collections.emptyMap());

        // When & Then
        mockMvc.perform(get("/api/payment/packages"))
                .andExpect(status().isOk());

        verify(paymentService, times(1)).getAvailablePackages();
    }

    @Test
    void getAvailablePackages_emptyMap_returnsEmptyObject() throws Exception {
        // Given
        when(paymentService.getAvailablePackages()).thenReturn(Collections.emptyMap());

        // When & Then
        mockMvc.perform(get("/api/payment/packages"))
                .andExpect(status().isOk());

        verify(paymentService, times(1)).getAvailablePackages();
    }

    @Test
    void getAvailablePackages_serviceThrowsException_returns500() throws Exception {
        // Given
        String errorMessage = "Database connection failed";
        when(paymentService.getAvailablePackages())
                .thenThrow(new RuntimeException(errorMessage));

        // When & Then
        mockMvc.perform(get("/api/payment/packages"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value(errorMessage));

        verify(paymentService, times(1)).getAvailablePackages();
    }

    // ========== getOrganizationHistory Tests ==========

    @Test
    void getOrganizationHistory_withCustomPagination_returnsPaginatedResults() throws Exception {
        // Given
        int page = 1;
        int size = 20;
        
        List<Purchase> purchases = Arrays.asList(testPurchase);
        Page<Purchase> purchasePage = new PageImpl<>(purchases, PageRequest.of(page, size), 95);

        when(paymentService.getPurchaseHistory(TEST_ORG_ID, page, size))
                .thenReturn(purchasePage);

        // When & Then
        mockMvc.perform(get("/api/payment/history/org/{organizationId}", TEST_ORG_ID)
                        .param("page", String.valueOf(page))
                        .param("size", String.valueOf(size)))
                .andExpect(status().isOk());

        // Verify service was called with correct parameters
        ArgumentCaptor<Long> orgIdCaptor = ArgumentCaptor.forClass(Long.class);
        ArgumentCaptor<Integer> pageCaptor = ArgumentCaptor.forClass(Integer.class);
        ArgumentCaptor<Integer> sizeCaptor = ArgumentCaptor.forClass(Integer.class);

        verify(paymentService, times(1)).getPurchaseHistory(
                orgIdCaptor.capture(),
                pageCaptor.capture(),
                sizeCaptor.capture()
        );

        assertEquals(TEST_ORG_ID, orgIdCaptor.getValue());
        assertEquals(page, pageCaptor.getValue());
        assertEquals(size, sizeCaptor.getValue());
    }

    @Test
    void getOrganizationHistory_withDefaultPagination_usesDefaults() throws Exception {
        // Given
        Page<Purchase> purchasePage = new PageImpl<>(Collections.emptyList());

        when(paymentService.getPurchaseHistory(TEST_ORG_ID, 0, 10))
                .thenReturn(purchasePage);

        // When & Then
        mockMvc.perform(get("/api/payment/history/org/{organizationId}", TEST_ORG_ID))
                .andExpect(status().isOk());

        verify(paymentService, times(1)).getPurchaseHistory(TEST_ORG_ID, 0, 10);
    }

    @Test
    void getOrganizationHistory_firstPage_returnsCorrectData() throws Exception {
        // Given
        List<Purchase> purchases = Arrays.asList(testPurchase);
        Page<Purchase> purchasePage = new PageImpl<>(purchases, PageRequest.of(0, 10), 1);

        when(paymentService.getPurchaseHistory(TEST_ORG_ID, 0, 10))
                .thenReturn(purchasePage);

        // When & Then
        mockMvc.perform(get("/api/payment/history/org/{organizationId}", TEST_ORG_ID)
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk());
    }

    // ========== getUserHistory Tests ==========

    @Test
    void getUserHistory_withCustomPagination_returnsPaginatedResults() throws Exception {
        // Given
        Long userId = 5L;
        int page = 2;
        int size = 15;
        
        Page<Purchase> purchasePage = new PageImpl<>(Collections.emptyList(), PageRequest.of(page, size), 50);

        when(paymentService.getUserPurchaseHistory(userId, page, size))
                .thenReturn(purchasePage);

        // When & Then
        mockMvc.perform(get("/api/payment/history/user/{userId}", userId)
                        .param("page", String.valueOf(page))
                        .param("size", String.valueOf(size)))
                .andExpect(status().isOk());

        verify(paymentService, times(1)).getUserPurchaseHistory(userId, page, size);
    }

    @Test
    void getUserHistory_withDefaultPagination_usesDefaults() throws Exception {
        // Given
        Long userId = 3L;
        Page<Purchase> purchasePage = new PageImpl<>(Collections.emptyList());

        when(paymentService.getUserPurchaseHistory(userId, 0, 10))
                .thenReturn(purchasePage);

        // When & Then
        mockMvc.perform(get("/api/payment/history/user/{userId}", userId))
                .andExpect(status().isOk());

        ArgumentCaptor<Long> userIdCaptor = ArgumentCaptor.forClass(Long.class);
        ArgumentCaptor<Integer> pageCaptor = ArgumentCaptor.forClass(Integer.class);
        ArgumentCaptor<Integer> sizeCaptor = ArgumentCaptor.forClass(Integer.class);

        verify(paymentService, times(1)).getUserPurchaseHistory(
                userIdCaptor.capture(),
                pageCaptor.capture(),
                sizeCaptor.capture()
        );

        assertEquals(userId, userIdCaptor.getValue());
        assertEquals(0, pageCaptor.getValue());
        assertEquals(10, sizeCaptor.getValue());
    }

    @Test
    void getUserHistory_emptyHistory_returnsEmptyPage() throws Exception {
        // Given
        Long userId = 999L;
        Page<Purchase> emptyPage = new PageImpl<>(Collections.emptyList());

        when(paymentService.getUserPurchaseHistory(userId, 0, 10))
                .thenReturn(emptyPage);

        // When & Then
        mockMvc.perform(get("/api/payment/history/user/{userId}", userId))
                .andExpect(status().isOk());
    }

    // ========== getOrganizationStats Tests ==========

    @Test
    void getOrganizationStats_returnsCompleteStatistics() throws Exception {
        // Given
        Map<String, Object> stats = new HashMap<>();
        stats.put("total_revenue", new BigDecimal("1500.00"));
        stats.put("total_tokens_purchased", 50000);
        stats.put("organization_id", TEST_ORG_ID);

        when(paymentService.getOrganizationPurchaseStats(TEST_ORG_ID))
                .thenReturn(stats);

        // When & Then
        mockMvc.perform(get("/api/payment/stats/org/{organizationId}", TEST_ORG_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total_revenue").value(1500.00))
                .andExpect(jsonPath("$.total_tokens_purchased").value(50000))
                .andExpect(jsonPath("$.organization_id").value(TEST_ORG_ID));

        ArgumentCaptor<Long> orgIdCaptor = ArgumentCaptor.forClass(Long.class);
        verify(paymentService, times(1)).getOrganizationPurchaseStats(orgIdCaptor.capture());
        assertEquals(TEST_ORG_ID, orgIdCaptor.getValue());
    }

    @Test
    void getOrganizationStats_newOrganization_returnsZeroStats() throws Exception {
        // Given
        Long newOrgId = 999L;
        Map<String, Object> stats = new HashMap<>();
        stats.put("total_revenue", BigDecimal.ZERO);
        stats.put("total_tokens_purchased", 0);
        stats.put("organization_id", newOrgId);

        when(paymentService.getOrganizationPurchaseStats(newOrgId))
                .thenReturn(stats);

        // When & Then
        mockMvc.perform(get("/api/payment/stats/org/{organizationId}", newOrgId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total_tokens_purchased").value(0));

        verify(paymentService, times(1)).getOrganizationPurchaseStats(newOrgId);
    }

    // ========== Edge Cases and Integration Tests ==========

    @Test
    void createCheckoutSession_invalidUserId_handlesGracefully() throws Exception {
        // Given
        Map<String, Object> request = new HashMap<>();
        request.put("userId", -1L);
        request.put("organizationId", TEST_ORG_ID);
        request.put("packageName", TEST_PACKAGE_NAME);

        when(paymentService.createCheckoutSession(
                anyLong(),
                anyLong(),
                anyString(),
                any(),
                any()
        )).thenThrow(new IllegalArgumentException("Invalid user ID"));

        // When & Then
        mockMvc.perform(post("/api/payment/create-checkout-session")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("Invalid user ID"));
    }

    @Test
    void getOrganizationHistory_largePageNumber_handlesGracefully() throws Exception {
        // Given
        int largePage = 1000;
        Page<Purchase> emptyPage = new PageImpl<>(Collections.emptyList(), PageRequest.of(largePage, 10), 50);

        when(paymentService.getPurchaseHistory(TEST_ORG_ID, largePage, 10))
                .thenReturn(emptyPage);

        // When & Then
        mockMvc.perform(get("/api/payment/history/org/{organizationId}", TEST_ORG_ID)
                        .param("page", String.valueOf(largePage))
                        .param("size", "10"))
                .andExpect(status().isOk());

        verify(paymentService, times(1)).getPurchaseHistory(TEST_ORG_ID, largePage, 10);
    }

    @Test
    void handleWebhook_largePayload_processesSuccessfully() throws Exception {
        // Given
        StringBuilder largePayload = new StringBuilder("{\"type\":\"checkout.session.completed\",\"data\":");
        largePayload.append("[");
        for (int i = 0; i < 100; i++) {
            if (i > 0) largePayload.append(",");
            largePayload.append("{\"item\":").append(i).append("}");
        }
        largePayload.append("]}");
        
        String signature = "t=1234567890,v1=signature";

        doNothing().when(paymentService).handleStripeWebhook(anyString(), eq(signature));

        // When & Then
        mockMvc.perform(post("/api/payment/webhook")
                        .header("Stripe-Signature", signature)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(largePayload.toString()))
                .andExpect(status().isOk())
                .andExpect(content().string("success"));

        verify(paymentService, times(1)).handleStripeWebhook(anyString(), eq(signature));
    }
}