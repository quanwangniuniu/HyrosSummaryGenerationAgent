package com.adsummarybeast.adsummarybeast.controller;

import com.adsummarybeast.adsummarybeast.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/payment")
@CrossOrigin(origins = "*")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    /**
     * Create Checkout Session
     */
    @PostMapping("/create-checkout-session")
    public ResponseEntity<?> createCheckoutSession(@RequestBody Map<String, Object> request) {
        try {
            Long userId = Long.parseLong(request.get("userId").toString());
            Long organizationId = Long.parseLong(request.get("organizationId").toString());
            String packageName = request.get("packageName").toString();
            
            String successUrl = request.containsKey("successUrl") 
                ? request.get("successUrl").toString() 
                : null;
            String cancelUrl = request.containsKey("cancelUrl") 
                ? request.get("cancelUrl").toString() 
                : null;

            Map<String, Object> response = paymentService.createCheckoutSession(
                userId, 
                organizationId, 
                packageName,
                successUrl,
                cancelUrl
            );
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            Map<String, Object> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @PostMapping("/webhook")
    public ResponseEntity<?> handleWebhook(HttpServletRequest request) {
        try {
            // Read request body
            String payload = request.getReader().lines()
                    .collect(Collectors.joining(System.lineSeparator()));

            // Get signature header
            String sigHeader = request.getHeader("Stripe-Signature");

            System.out.println("Received Stripe Webhook. Payload: " + payload);

            if (sigHeader == null) {
                System.out.println("Missing Stripe signature header");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Missing signature");
            }

            // Call service to handle webhook
            paymentService.handleStripeWebhook(payload, sigHeader);

            return ResponseEntity.ok("success");

        } catch (Exception e) {
            System.out.println("Webhook processing error: " + e.getMessage());
            e.printStackTrace();
            // Return 200 to prevent Stripe retries
            return ResponseEntity.ok("error");
        }
    }

    /**
     * Get available token packages
     */
    @GetMapping("/packages")
    public ResponseEntity<?> getAvailablePackages() {
        try {
            return ResponseEntity.ok(paymentService.getAvailablePackages());
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Get organization purchase history
     */
    @GetMapping("/history/org/{organizationId}")
    public ResponseEntity<?> getOrganizationHistory(
            @PathVariable Long organizationId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(paymentService.getPurchaseHistory(organizationId, page, size));
    }

    /**
     * Get user purchase history
     */
    @GetMapping("/history/user/{userId}")
    public ResponseEntity<?> getUserHistory(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(paymentService.getUserPurchaseHistory(userId, page, size));
    }

    /**
     * Get organization purchase statistics
     */
    @GetMapping("/stats/org/{organizationId}")
    public ResponseEntity<?> getOrganizationStats(@PathVariable Long organizationId) {
        return ResponseEntity.ok(paymentService.getOrganizationPurchaseStats(organizationId));
    }
}
