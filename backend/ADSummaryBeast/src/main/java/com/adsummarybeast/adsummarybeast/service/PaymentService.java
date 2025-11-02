package com.adsummarybeast.adsummarybeast.service;

import com.adsummarybeast.adsummarybeast.model.Purchase;
import com.adsummarybeast.adsummarybeast.model.TokenWallet;
import com.adsummarybeast.adsummarybeast.repository.PurchaseRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.Event;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import com.stripe.param.checkout.SessionCreateParams;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.PostConstruct;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Arrays;

@Service
public class PaymentService {

    @Value("${stripe.api.key}")
    private String stripeApiKey;

    @Value("${stripe.webhook.secret}")
    private String webhookSecret;

    @Value("${app.base.url:http://localhost:8080}")
    private String baseUrl;

    @Autowired
    private PurchaseRepository purchaseRepository;

    @Autowired
    private TokenWalletService walletService;

    @Autowired
    private AuditService auditService;

    // Token package configuration
    private static final Map<String, PackageInfo> PACKAGES = new HashMap<>();

    static {
        PACKAGES.put("my-product", new PackageInfo("myproduct", 1, new BigDecimal("15.00")));
        // Add new packages based on your Stripe product information
        PACKAGES.put("one-time-token", new PackageInfo("AISummaryOneTimeToken", 50, new BigDecimal("9000.00")));
    }

    @PostConstruct
    public void init() {
        Stripe.apiKey = stripeApiKey;
    }

    /**
     * Create a Stripe Checkout session
     */
    @Transactional
    public Map<String, Object> createCheckoutSession(
            Long userId, 
            Long organizationId, 
            String packageName,
            String successUrl,
            String cancelUrl) throws StripeException {

        PackageInfo packageInfo = PACKAGES.get(packageName.toLowerCase());
        if (packageInfo == null) {
            throw new IllegalArgumentException("Invalid package name: " + packageName);
        }

        String finalSuccessUrl = (successUrl != null && !successUrl.isEmpty()) 
            ? successUrl 
            : baseUrl + "/payment/success?session_id={CHECKOUT_SESSION_ID}";
        
        String finalCancelUrl = (cancelUrl != null && !cancelUrl.isEmpty()) 
            ? cancelUrl 
            : baseUrl + "/payment/cancel";

        // Create a purchase record
        Purchase purchase = new Purchase(organizationId, userId, packageInfo.name,
                packageInfo.tokens, packageInfo.price);

        // Create Stripe Checkout Session
        SessionCreateParams params = SessionCreateParams.builder()
                .setMode(SessionCreateParams.Mode.PAYMENT)
                .setSuccessUrl(finalSuccessUrl)
                .setCancelUrl(finalCancelUrl)
                .addLineItem(
                        SessionCreateParams.LineItem.builder()
                                .setPriceData(
                                        SessionCreateParams.LineItem.PriceData.builder()
                                                .setCurrency("aud")
                                                .setUnitAmount(packageInfo.price.multiply(new BigDecimal(100)).longValue())
                                                .setProductData(
                                                        SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                                                .setName(packageInfo.name)
                                                                .setDescription(String.format("%d tokens", packageInfo.tokens))
                                                                .build()
                                                )
                                                .build()
                                )
                                .setQuantity(1L)
                                .build()
                )
                .putMetadata("user_id", String.valueOf(userId))
                .putMetadata("organization_id", String.valueOf(organizationId))
                .putMetadata("package_name", packageName)
                .putMetadata("tokens", String.valueOf(packageInfo.tokens))
                .build();

        Session session = Session.create(params);

        purchase.setStripeSessionId(session.getId());
        purchase = purchaseRepository.save(purchase);

        // Log audit event
        Map<String, Object> details = new HashMap<>();
        details.put("purchase_id", purchase.getPurchaseId());
        details.put("package", packageName);
        details.put("amount", packageInfo.price.toString());
        details.put("stripe_session_id", session.getId());

        auditService.logEvent("PAYMENT_INITIATED", userId, organizationId, details, null);

        Map<String, Object> response = new HashMap<>();
        response.put("sessionUrl", session.getUrl());
        response.put("sessionId", session.getId());
        response.put("purchaseId", purchase.getPurchaseId());

        return response;
    }

    /**
     * Handle Stripe Webhook
     */
    @Transactional
    public void handleStripeWebhook(String payload, String sigHeader) throws Exception {
        System.out.println("Received Stripe Webhook. Payload: " + payload);
        Event event = null;
        try {
            event = Webhook.constructEvent(payload, sigHeader, webhookSecret);
            System.out.println("Webhook signature verified successfully.");

            switch (event.getType()) {
                case "checkout.session.completed":
                    System.out.println("Processing checkout.session.completed event...");
                    handleCheckoutSessionCompleted(event);
                    break;
                case "payment_intent.payment_failed":
                    System.out.println("Processing payment_intent.payment_failed event...");
                    handlePaymentIntentFailed(event);
                    break;
                default:
                    // Log unhandled event types
                    System.out.println("Unhandled event type: " + event.getType());
            }
        } catch (Exception e) {
            System.err.println("Error processing Stripe Webhook: " + e.getMessage());
            e.printStackTrace(); // Print detailed stack trace for debugging
            throw e; // Throw exception to return 500 to Stripe, indicating processing failure
        }
    }

    private void handleCheckoutSessionCompleted(Event event) {
        try {
            String sessionId = null;
            Session session = null;

            // --- Try direct deserialization ---
            if (event.getDataObjectDeserializer().getObject().isPresent()) {
                Object obj = event.getDataObjectDeserializer().getObject().get();
                if (obj instanceof com.stripe.model.checkout.Session) {
                    session = (Session) obj;
                    sessionId = session.getId();
                }
            }

            // --- If deserialization fails, manually parse JSON ---
            if (session == null) {
                String rawJson = event.getData().getObject().toJson();
                System.out.println("Raw checkout.session JSON: " + rawJson);

                ObjectMapper mapper = new ObjectMapper();
                JsonNode root = mapper.readTree(rawJson);
                if (root.has("id")) {
                    sessionId = root.get("id").asText();
                }
            }

            // --- If sessionId is obtained, fetch session from Stripe to ensure data accuracy ---
            if (sessionId != null) {
                session = Session.retrieve(sessionId);
                System.out.println("Fetched session from Stripe API: " + session.getId());
            }

            // --- Final check ---
            if (session == null || sessionId == null) {
                System.err.println("❌ Could not resolve checkout.session");
                return;
            }

            // Print key information
            System.out.println("Session ID: " + session.getId());
            System.out.println("Payment Status: " + session.getPaymentStatus());
            System.out.println("Payment Intent: " + session.getPaymentIntent());

            // Find Purchase
            Purchase purchase = purchaseRepository.findByStripeSessionId(session.getId()).orElse(null);
            if (purchase == null) {
                System.out.println("No purchase found for session: " + session.getId());
                return;
            }

            if (!"PENDING".equals(purchase.getStatus())) {
                System.out.println("Purchase already processed. Status: " + purchase.getStatus());
                return;
            }

            // Update purchase status
            purchase.setStatus("COMPLETED");
            purchase.setPaymentProviderId(session.getPaymentIntent());
            purchaseRepository.save(purchase);

            System.out.println("✅ Purchase updated to COMPLETED");

            // Get/create wallet and add tokens
            TokenWallet wallet = walletService.createOrGetWallet(
                    purchase.getUserId(),
                    purchase.getOrganizationId()
            );

            Map<String, Object> metadata = new HashMap<>();
            metadata.put("purchase_id", purchase.getPurchaseId());
            metadata.put("stripe_session_id", session.getId());
            metadata.put("package", purchase.getPackageName());

            walletService.addTokens(
                    wallet.getWalletId(),
                    new BigDecimal(purchase.getTokensGranted()),
                    "PURCHASE",
                    "purchase_" + purchase.getPurchaseId(),
                    metadata
            );

            System.out.println("✅ Tokens added to wallet successfully");

        } catch (Exception e) {
            System.err.println("Error in handleCheckoutSessionCompleted: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void handlePaymentIntentFailed(Event event) {
        // Handle payment failure event
        System.out.println("Payment intent failed: " + event.getId());
    }

    /**
     * Get purchase history
     */
    @Transactional(readOnly = true)
    public Page<Purchase> getPurchaseHistory(Long organizationId, int page, int size) {
        return purchaseRepository.findByOrganizationIdOrderByCreatedAtDesc(
                organizationId,
                PageRequest.of(page, size)
        );
    }

    /**
     * Get user purchase history
     */
    @Transactional(readOnly = true)
    public Page<Purchase> getUserPurchaseHistory(Long userId, int page, int size) {
        return purchaseRepository.findByUserIdOrderByCreatedAtDesc(
                userId,
                PageRequest.of(page, size)
        );
    }

    /**
     * Get organization purchase statistics
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getOrganizationPurchaseStats(Long organizationId) {
        Map<String, Object> stats = new HashMap<>();

        BigDecimal totalRevenue = purchaseRepository.getTotalRevenueByOrganization(organizationId);
        Integer totalTokens = purchaseRepository.getTotalTokensPurchasedByOrganization(organizationId);

        stats.put("total_revenue", totalRevenue != null ? totalRevenue : BigDecimal.ZERO);
        stats.put("total_tokens_purchased", totalTokens != null ? totalTokens : 0);
        stats.put("organization_id", organizationId);

        return stats;
    }

    /**
     * Get available token packages
     */
    public Map<String, PackageInfo> getAvailablePackages() {
        return new HashMap<>(PACKAGES);
    }

    // Inner class: Token package information
    static class PackageInfo {
        String name;
        int tokens;
        BigDecimal price;

        PackageInfo(String name, int tokens, BigDecimal price) {
            this.name = name;
            this.tokens = tokens;
            this.price = price;
        }

        public String getName() { return name; }
        public int getTokens() { return tokens; }
        public BigDecimal getPrice() { return price; }
    }
}