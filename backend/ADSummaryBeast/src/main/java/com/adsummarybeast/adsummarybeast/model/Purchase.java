package com.adsummarybeast.adsummarybeast.model;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "purchase")
public class Purchase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "purchase_id")
    private Long purchaseId;

    @Column(name = "organization_id", nullable = false)
    private Long organizationId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "payment_provider_id")
    private String paymentProviderId;

    @Column(name = "package_name")
    private String packageName;

    @Column(name = "tokens_granted")
    private Integer tokensGranted;

    @Column(name = "amount_paid", precision = 19, scale = 2)
    private BigDecimal amountPaid;

    @Column(name = "currency", length = 3)
    private String currency;

    @Column(name = "status", nullable = false)
    private String status;

    @Column(name = "stripe_session_id")
    private String stripeSessionId;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public Purchase() {
        this.currency = "USD";
        this.status = "PENDING";
        this.createdAt = LocalDateTime.now();
    }

    public Purchase(Long organizationId, Long userId, String packageName, Integer tokensGranted, BigDecimal amountPaid) {
        this.organizationId = organizationId;
        this.userId = userId;
        this.packageName = packageName;
        this.tokensGranted = tokensGranted;
        this.amountPaid = amountPaid;
        this.currency = "USD";
        this.status = "PENDING";
        this.createdAt = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getPurchaseId() {
        return purchaseId;
    }

    public void setPurchaseId(Long purchaseId) {
        this.purchaseId = purchaseId;
    }

    public Long getOrganizationId() {
        return organizationId;
    }

    public void setOrganizationId(Long organizationId) {
        this.organizationId = organizationId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getPaymentProviderId() {
        return paymentProviderId;
    }

    public void setPaymentProviderId(String paymentProviderId) {
        this.paymentProviderId = paymentProviderId;
    }

    public String getPackageName() {
        return packageName;
    }

    public void setPackageName(String packageName) {
        this.packageName = packageName;
    }

    public Integer getTokensGranted() {
        return tokensGranted;
    }

    public void setTokensGranted(Integer tokensGranted) {
        this.tokensGranted = tokensGranted;
    }

    public BigDecimal getAmountPaid() {
        return amountPaid;
    }

    public void setAmountPaid(BigDecimal amountPaid) {
        this.amountPaid = amountPaid;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getStripeSessionId() {
        return stripeSessionId;
    }

    public void setStripeSessionId(String stripeSessionId) {
        this.stripeSessionId = stripeSessionId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}