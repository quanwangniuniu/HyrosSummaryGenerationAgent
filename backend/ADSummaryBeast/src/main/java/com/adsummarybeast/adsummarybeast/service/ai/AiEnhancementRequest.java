package com.adsummarybeast.adsummarybeast.service.ai;

import java.time.LocalDate;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;

/**
 * Immutable payload describing a single AI enhancement attempt.
 */
public final class AiEnhancementRequest {

    private final Map<String, Object> metrics;
    private final Map<String, Object> campaignData;
    private final String metricsText;
    private final String campaignDataText;
    private final String industry;
    private final String description;
    private final String mode;
    private final String tone;
    private final String granularity;
    private final LocalDate startDate;
    private final LocalDate endDate;
    private final String query;
    private final String userIdentifier;
    private final Long organizationId;
    private final Long ownerUserId;
    private final Long uploadId;
    private final String conversationId;
    private final String summaryName;

    private AiEnhancementRequest(Builder builder) {
        this.metrics = builder.metrics;
        this.campaignData = builder.campaignData;
        this.metricsText = builder.metricsText;
        this.campaignDataText = builder.campaignDataText;
        this.industry = builder.industry;
        this.description = builder.description;
        this.mode = builder.mode;
        this.tone = builder.tone;
        this.granularity = builder.granularity;
        this.startDate = builder.startDate;
        this.endDate = builder.endDate;
        this.query = builder.query;
        this.userIdentifier = builder.userIdentifier;
        this.organizationId = builder.organizationId;
        this.ownerUserId = builder.ownerUserId;
        this.uploadId = builder.uploadId;
        this.conversationId = builder.conversationId;
        this.summaryName = builder.summaryName;
    }

    public static Builder builder() {
        return new Builder();
    }

    public Map<String, Object> getMetrics() {
        return metrics;
    }

    public Map<String, Object> getCampaignData() {
        return campaignData;
    }

    public String getMetricsText() {
        return metricsText;
    }

    public String getCampaignDataText() {
        return campaignDataText;
    }

    public String getIndustry() {
        return industry;
    }

    public String getDescription() {
        return description;
    }

    public String getMode() {
        return mode;
    }

    public String getTone() {
        return tone;
    }

    public String getGranularity() {
        return granularity;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public String getQuery() {
        return query;
    }

    public String getUserIdentifier() {
        return userIdentifier;
    }

    public Long getOrganizationId() {
        return organizationId;
    }

    public Long getOwnerUserId() {
        return ownerUserId;
    }

    public Long getUploadId() {
        return uploadId;
    }

    public String getConversationId() {
        return conversationId;
    }

    public String getSummaryName() {
        return summaryName;
    }

    public static final class Builder {
        private Map<String, Object> metrics = Collections.emptyMap();
        private Map<String, Object> campaignData = Collections.emptyMap();
        private String metricsText = "";
        private String campaignDataText = "";
        private String industry = "";
        private String description = "";
        private String mode = "Default Summary";
        private String tone = "professional";
        private String granularity = "detailed";
        private LocalDate startDate;
        private LocalDate endDate;
        private String query = "Generate AI-enhanced marketing insights.";
        private String userIdentifier = "unknown";
        private Long organizationId;
        private Long ownerUserId;
        private Long uploadId;
        private String conversationId;
        private String summaryName;

        private Builder() {
        }

        public Builder metrics(Map<String, Object> value) {
            this.metrics = value != null ? value : Collections.emptyMap();
            return this;
        }

        public Builder campaignData(Map<String, Object> value) {
            this.campaignData = value != null ? value : Collections.emptyMap();
            return this;
        }

        public Builder metricsText(String value) {
            this.metricsText = value != null ? value : "";
            return this;
        }

        public Builder campaignDataText(String value) {
            this.campaignDataText = value != null ? value : "";
            return this;
        }

        public Builder industry(String value) {
            this.industry = value != null ? value : "";
            return this;
        }

        public Builder description(String value) {
            this.description = isNonBlank(value) ? value.trim() : "";
            return this;
        }

        public Builder mode(String value) {
            this.mode = isNonBlank(value) ? value.trim() : "Default Summary";
            return this;
        }

        public Builder tone(String value) {
            this.tone = isNonBlank(value) ? value.trim() : "professional";
            return this;
        }

        public Builder granularity(String value) {
            this.granularity = isNonBlank(value) ? value.trim() : "detailed";
            return this;
        }

        public Builder startDate(LocalDate value) {
            this.startDate = value;
            return this;
        }

        public Builder endDate(LocalDate value) {
            this.endDate = value;
            return this;
        }

        public Builder query(String value) {
            this.query = isNonBlank(value) ? value.trim() : "Generate AI-enhanced marketing insights.";
            return this;
        }

        public Builder userIdentifier(String value) {
            this.userIdentifier = isNonBlank(value) ? value.trim() : "unknown";
            return this;
        }

        public Builder organizationId(Long value) {
            this.organizationId = value;
            return this;
        }

        public Builder ownerUserId(Long value) {
            this.ownerUserId = value;
            return this;
        }

        public Builder uploadId(Long value) {
            this.uploadId = value;
            return this;
        }

        public Builder conversationId(String value) {
            this.conversationId = value;
            return this;
        }

        public Builder summaryName(String value) {
            this.summaryName = value;
            return this;
        }

        public AiEnhancementRequest build() {
            Objects.requireNonNull(metrics, "metrics must not be null");
            Objects.requireNonNull(campaignData, "campaignData must not be null");
            Objects.requireNonNull(metricsText, "metricsText must not be null");
            Objects.requireNonNull(campaignDataText, "campaignDataText must not be null");
            Objects.requireNonNull(mode, "mode must not be null");
            Objects.requireNonNull(tone, "tone must not be null");
            Objects.requireNonNull(granularity, "granularity must not be null");
            Objects.requireNonNull(query, "query must not be null");
            return new AiEnhancementRequest(this);
        }

        private boolean isNonBlank(String value) {
            return value != null && !value.trim().isEmpty();
        }
    }
}
