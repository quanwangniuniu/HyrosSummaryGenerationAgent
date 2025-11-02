package com.adsummarybeast.adsummarybeast.service;

import com.adsummarybeast.adsummarybeast.model.Purchase;
import com.adsummarybeast.adsummarybeast.model.TokenWallet;
import com.adsummarybeast.adsummarybeast.repository.PurchaseRepository;
import com.adsummarybeast.adsummarybeast.service.AuditService;
import com.adsummarybeast.adsummarybeast.service.PaymentService;
import com.adsummarybeast.adsummarybeast.service.TokenWalletService;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Event;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import com.stripe.param.checkout.SessionCreateParams;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PaymentServiceTest {

    @Mock
    private PurchaseRepository purchaseRepository;

    @Mock
    private TokenWalletService tokenWalletService;

    @Mock
    private AuditService auditService;

    @InjectMocks
    private PaymentService paymentService;

    @BeforeEach
    void setup() {
        // Set fields that normally come from @Value
        TestUtils.setField(paymentService, "webhookSecret", "whsec_test");
        TestUtils.setField(paymentService, "baseUrl", "http://localhost:8080");
        TestUtils.setField(paymentService, "stripeApiKey", "sk_test_123");
    }

    @Test
    void createCheckoutSession_success() throws Exception {
        long userId = 1L;
        long orgId = 2L;
        String packageName = "my-product"; // exists in PaymentService static map

        Purchase saved = new Purchase(orgId, userId, "myproduct", 1, new BigDecimal("15.00"));
        saved.setPurchaseId(99L);

        when(purchaseRepository.save(any(Purchase.class))).thenReturn(saved);

        Session mockSession = new Session();
        TestUtils.setField(mockSession, "id", "cs_test_123");
        TestUtils.setField(mockSession, "url", "https://stripe.test/checkout/cs_test_123");

        try (MockedStatic<Session> sessionStatic = Mockito.mockStatic(Session.class)) {
            sessionStatic.when(() -> Session.create(any(SessionCreateParams.class))).thenReturn(mockSession);

            Map<String, Object> result = paymentService.createCheckoutSession(userId, orgId, packageName, null, null);

            assertEquals("https://stripe.test/checkout/cs_test_123", result.get("sessionUrl"));
            assertEquals("cs_test_123", result.get("sessionId"));
            assertEquals(99L, result.get("purchaseId"));

            // Verify purchase persisted with stripe session id
            ArgumentCaptor<Purchase> purchaseCaptor = ArgumentCaptor.forClass(Purchase.class);
            verify(purchaseRepository, atLeastOnce()).save(purchaseCaptor.capture());
            Purchase created = purchaseCaptor.getAllValues().get(0);
            assertEquals(orgId, created.getOrganizationId());
            assertEquals(userId, created.getUserId());

            // Verify audit called
            verify(auditService).logEvent(eq("PAYMENT_INITIATED"), eq(userId), eq(orgId), anyMap(), isNull());
        }
    }

    @Test
    void createCheckoutSession_invalidPackage_throws() {
        assertThrows(IllegalArgumentException.class, () ->
                paymentService.createCheckoutSession(1L, 2L, "unknown", null, null));
        verifyNoInteractions(purchaseRepository);
    }

    @Test
    void handleStripeWebhook_checkoutCompleted_updatesPurchase_andAddsTokens() throws Exception {
        String payload = "{}";
        String sig = "t=test";

        // Build a mocked Event with type checkout.session.completed and data JSON containing the session id
        Event event = mock(Event.class);
        when(event.getType()).thenReturn("checkout.session.completed");

        // Ensure the deserializer path returns the Session directly so handler obtains the id
        com.stripe.model.EventDataObjectDeserializer deserializer = mock(com.stripe.model.EventDataObjectDeserializer.class);
        when(event.getDataObjectDeserializer()).thenReturn(deserializer);

        // Session ID we will force retrieve to return
        String sessionId = "cs_test_abc";
        // Mock the session object returned by deserializer (minimal, only id is used)
        Session deserializedSession = mock(Session.class);
        when(deserializedSession.getId()).thenReturn(sessionId);
        when(deserializer.getObject()).thenReturn(java.util.Optional.of(deserializedSession));

        Session retrieved = mock(Session.class);
        when(retrieved.getId()).thenReturn(sessionId);
        when(retrieved.getPaymentStatus()).thenReturn("paid");
        when(retrieved.getPaymentIntent()).thenReturn("pi_123");

        Purchase pending = new Purchase(2L, 1L, "myproduct", 5, new BigDecimal("10.00"));
        pending.setPurchaseId(7L);
        pending.setStripeSessionId(sessionId);

        when(purchaseRepository.findByStripeSessionId(sessionId)).thenReturn(Optional.of(pending));
        when(purchaseRepository.save(any(Purchase.class))).thenAnswer(i -> i.getArgument(0));

        TokenWallet wallet = new TokenWallet(1L, 2L);
        TestUtils.setField(wallet, "walletId", 3L);
        when(tokenWalletService.createOrGetWallet(1L, 2L)).thenReturn(wallet);
        when(tokenWalletService.addTokens(eq(3L), any(BigDecimal.class), eq("PURCHASE"), startsWith("purchase_"), anyMap()))
                .thenReturn(null);

        try (MockedStatic<Webhook> webhookStatic = Mockito.mockStatic(Webhook.class);
             MockedStatic<Session> sessionStatic = Mockito.mockStatic(Session.class)) {

            webhookStatic.when(() -> Webhook.constructEvent(eq(payload), eq(sig), anyString())).thenReturn(event);
            // In service, it calls Session.retrieve(sessionId); we return our retrieved
            sessionStatic.when(() -> Session.retrieve(sessionId)).thenReturn(retrieved);

            paymentService.handleStripeWebhook(payload, sig);

            // Purchase updated
            assertEquals("COMPLETED", pending.getStatus());
            assertEquals("pi_123", pending.getPaymentProviderId());

            verify(purchaseRepository).save(pending);
            verify(tokenWalletService).createOrGetWallet(1L, 2L);
            verify(tokenWalletService).addTokens(eq(3L), eq(new BigDecimal(pending.getTokensGranted())), eq("PURCHASE"), eq("purchase_7"), anyMap());
        }
    }

    @Test
    void handleStripeWebhook_signatureError_propagates() throws Exception {
        String payload = "{}";
        String sig = "t=test";

        try (MockedStatic<Webhook> webhookStatic = Mockito.mockStatic(Webhook.class)) {
            webhookStatic.when(() -> Webhook.constructEvent(anyString(), anyString(), anyString()))
                    .thenThrow(new SignatureVerificationException("bad sig", "t=test"));

            assertThrows(SignatureVerificationException.class, () -> paymentService.handleStripeWebhook(payload, sig));
        }
    }

    @Test
    void getOrganizationPurchaseStats_returnsAggregates() {
        when(purchaseRepository.getTotalRevenueByOrganization(10L)).thenReturn(new BigDecimal("123.45"));
        when(purchaseRepository.getTotalTokensPurchasedByOrganization(10L)).thenReturn(42);

        Map<String, Object> stats = paymentService.getOrganizationPurchaseStats(10L);
        assertEquals(new BigDecimal("123.45"), stats.get("total_revenue"));
        assertEquals(42, stats.get("total_tokens_purchased"));
        assertEquals(10L, stats.get("organization_id"));
    }

    @Test
    void getPurchaseHistory_usesRepository() {
        Page<Purchase> page = new PageImpl<>(Collections.emptyList());
        when(purchaseRepository.findByOrganizationIdOrderByCreatedAtDesc(eq(9L), any(PageRequest.class)))
                .thenReturn(page);

        Page<Purchase> result = paymentService.getPurchaseHistory(9L, 0, 10);
        assertSame(page, result);
    }

    // Lightweight reflection helper for setting private fields without Lombok or setters
    static class TestUtils {
        static void setField(Object target, String fieldName, Object value) {
            try {
                java.lang.reflect.Field f = target.getClass().getDeclaredField(fieldName);
                f.setAccessible(true);
                f.set(target, value);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }
}


