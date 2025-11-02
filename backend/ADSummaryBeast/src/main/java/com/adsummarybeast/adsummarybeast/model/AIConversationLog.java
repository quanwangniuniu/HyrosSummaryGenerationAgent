package com.adsummarybeast.adsummarybeast.model;

import com.vladmihalcea.hibernate.type.json.JsonBinaryType;
import org.hibernate.annotations.Type;
import org.hibernate.annotations.TypeDef;
import org.hibernate.annotations.TypeDefs;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Index;
import javax.persistence.PrePersist;
import javax.persistence.PreUpdate;
import javax.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Entity that captures each interaction between the backend and the Dify AI service.
 */
@Entity
@Table(
        name = "ai_conversation_log",
        indexes = {
                @Index(name = "idx_ai_conversation_log_conversation_id", columnList = "conversation_id"),
                @Index(name = "idx_ai_conversation_log_created_at", columnList = "created_at"),
                @Index(name = "idx_ai_conversation_log_status", columnList = "status")
        }
)
@TypeDefs({
        @TypeDef(name = "jsonb", typeClass = JsonBinaryType.class)
})
public class AIConversationLog {

    @Id
    private UUID id;

    @Column(name = "organization_id")
    private Long organizationId;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "upload_id")
    private Long uploadId;

    @Column(name = "summary_id")
    private Long summaryId;

    @Column(name = "mode", nullable = false, length = 64)
    private String mode;

    @Column(name = "tone", nullable = false, length = 32)
    private String tone;

    @Column(name = "granularity", nullable = false, length = 32)
    private String granularity;

    @Column(name = "industry", nullable = false, length = 256)
    private String industry;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(name = "description", length = 2000)
    private String description;

    @Column(name = "ai_enhancement", nullable = false)
    private boolean aiEnhancement;

    @Column(name = "conversation_id", nullable = false, length = 128)
    private String conversationId;

    @Type(type = "jsonb")
    @Column(name = "request_payload", columnDefinition = "jsonb", nullable = false)
    private String requestPayload;

    @Type(type = "jsonb")
    @Column(name = "response_payload", columnDefinition = "jsonb")
    private String responsePayload;

    @Type(type = "jsonb")
    @Column(name = "raw_events", columnDefinition = "jsonb")
    private String rawEvents;

    @Column(name = "status", nullable = false, length = 16)
    private AIConversationStatus status;

    @Column(name = "error_message")
    private String errorMessage;

    @Column(name = "duration_ms", nullable = false)
    private int durationMs;

    @Column(name = "total_tokens", nullable = false, precision = 20, scale = 0)
    private BigDecimal totalTokens;

    @Column(name = "total_price_usd", nullable = false, precision = 18, scale = 6)
    private BigDecimal totalPriceUsd;

    @Column(name = "total_price_aud", nullable = false, precision = 18, scale = 6)
    private BigDecimal totalPriceAud;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    public AIConversationLog() {
        // Default constructor required by JPA
    }

    @PrePersist
    public void prePersist() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        OffsetDateTime now = OffsetDateTime.now();
        if (createdAt == null) {
            createdAt = now;
        }
        updatedAt = now;
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = OffsetDateTime.now();
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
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

    public Long getUploadId() {
        return uploadId;
    }

    public void setUploadId(Long uploadId) {
        this.uploadId = uploadId;
    }

    public Long getSummaryId() {
        return summaryId;
    }

    public void setSummaryId(Long summaryId) {
        this.summaryId = summaryId;
    }

    public String getMode() {
        return mode;
    }

    public void setMode(String mode) {
        this.mode = mode;
    }

    public String getTone() {
        return tone;
    }

    public void setTone(String tone) {
        this.tone = tone;
    }

    public String getGranularity() {
        return granularity;
    }

    public void setGranularity(String granularity) {
        this.granularity = granularity;
    }

    public String getIndustry() {
        return industry;
    }

    public void setIndustry(String industry) {
        this.industry = industry;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isAiEnhancement() {
        return aiEnhancement;
    }

    public void setAiEnhancement(boolean aiEnhancement) {
        this.aiEnhancement = aiEnhancement;
    }

    public String getConversationId() {
        return conversationId;
    }

    public void setConversationId(String conversationId) {
        this.conversationId = conversationId;
    }

    public String getRequestPayload() {
        return requestPayload;
    }

    public void setRequestPayload(String requestPayload) {
        this.requestPayload = requestPayload;
    }

    public String getResponsePayload() {
        return responsePayload;
    }

    public void setResponsePayload(String responsePayload) {
        this.responsePayload = responsePayload;
    }

    public String getRawEvents() {
        return rawEvents;
    }

    public void setRawEvents(String rawEvents) {
        this.rawEvents = rawEvents;
    }

    public AIConversationStatus getStatus() {
        return status;
    }

    public void setStatus(AIConversationStatus status) {
        this.status = status;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public int getDurationMs() {
        return durationMs;
    }

    public void setDurationMs(int durationMs) {
        this.durationMs = durationMs;
    }

    public BigDecimal getTotalTokens() {
        return totalTokens;
    }

    public void setTotalTokens(BigDecimal totalTokens) {
        this.totalTokens = totalTokens;
    }

    public BigDecimal getTotalPriceUsd() {
        return totalPriceUsd;
    }

    public void setTotalPriceUsd(BigDecimal totalPriceUsd) {
        this.totalPriceUsd = totalPriceUsd;
    }

    public BigDecimal getTotalPriceAud() {
        return totalPriceAud;
    }

    public void setTotalPriceAud(BigDecimal totalPriceAud) {
        this.totalPriceAud = totalPriceAud;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(OffsetDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(OffsetDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
