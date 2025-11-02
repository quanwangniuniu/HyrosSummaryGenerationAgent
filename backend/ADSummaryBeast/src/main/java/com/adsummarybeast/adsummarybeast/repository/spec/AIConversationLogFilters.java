package com.adsummarybeast.adsummarybeast.repository.spec;

import com.adsummarybeast.adsummarybeast.model.AIConversationStatus;

import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.StringJoiner;

/**
 * Immutable set of filters applied when querying {@code AIConversationLog}.
 */
public final class AIConversationLogFilters {

    private final Long organizationId;
    private final Long userId;
    private final Long summaryId;
    private final Long uploadId;
    private final String conversationId;
    private final String mode;
    private final String tone;
    private final String granularity;
    private final AIConversationStatus status;
    private final OffsetDateTime createdFrom;
    private final OffsetDateTime createdTo;

    private AIConversationLogFilters(Builder builder) {
        this.organizationId = builder.organizationId;
        this.userId = builder.userId;
        this.summaryId = builder.summaryId;
        this.uploadId = builder.uploadId;
        this.conversationId = builder.conversationId;
        this.mode = builder.mode;
        this.tone = builder.tone;
        this.granularity = builder.granularity;
        this.status = builder.status;
        this.createdFrom = builder.createdFrom;
        this.createdTo = builder.createdTo;
    }

    public static Builder builder() {
        return new Builder();
    }

    public Long getOrganizationId() {
        return organizationId;
    }

    public Long getUserId() {
        return userId;
    }

    public Long getSummaryId() {
        return summaryId;
    }

    public Long getUploadId() {
        return uploadId;
    }

    public String getConversationId() {
        return conversationId;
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

    public AIConversationStatus getStatus() {
        return status;
    }

    public OffsetDateTime getCreatedFrom() {
        return createdFrom;
    }

    public OffsetDateTime getCreatedTo() {
        return createdTo;
    }

    @Override
    public String toString() {
        StringJoiner joiner = new StringJoiner(", ", "{", "}");
        joiner.add("org=" + organizationId);
        if (userId != null) {
            joiner.add("user=" + userId);
        }
        if (summaryId != null) {
            joiner.add("summary=" + summaryId);
        }
        if (uploadId != null) {
            joiner.add("upload=" + uploadId);
        }
        if (conversationId != null) {
            joiner.add("conversationId=" + conversationId);
        }
        if (mode != null) {
            joiner.add("mode=" + mode);
        }
        if (tone != null) {
            joiner.add("tone=" + tone);
        }
        if (granularity != null) {
            joiner.add("granularity=" + granularity);
        }
        if (status != null) {
            joiner.add("status=" + status);
        }
        if (createdFrom != null) {
            joiner.add("from=" + createdFrom);
        }
        if (createdTo != null) {
            joiner.add("to=" + createdTo);
        }
        return joiner.toString();
    }

    public static final class Builder {
        private Long organizationId;
        private Long userId;
        private Long summaryId;
        private Long uploadId;
        private String conversationId;
        private String mode;
        private String tone;
        private String granularity;
        private AIConversationStatus status;
        private OffsetDateTime createdFrom;
        private OffsetDateTime createdTo;

        private Builder() {
        }

        public Builder organizationId(Long organizationId) {
            this.organizationId = organizationId;
            return this;
        }

        public Builder userId(Long userId) {
            this.userId = userId;
            return this;
        }

        public Builder summaryId(Long summaryId) {
            this.summaryId = summaryId;
            return this;
        }

        public Builder uploadId(Long uploadId) {
            this.uploadId = uploadId;
            return this;
        }

        public Builder conversationId(String conversationId) {
            this.conversationId = conversationId;
            return this;
        }

        public Builder mode(String mode) {
            this.mode = mode;
            return this;
        }

        public Builder tone(String tone) {
            this.tone = tone;
            return this;
        }

        public Builder granularity(String granularity) {
            this.granularity = granularity;
            return this;
        }

        public Builder status(AIConversationStatus status) {
            this.status = status;
            return this;
        }

        public Builder createdFrom(OffsetDateTime createdFrom) {
            this.createdFrom = createdFrom;
            return this;
        }

        public Builder createdTo(OffsetDateTime createdTo) {
            this.createdTo = createdTo;
            return this;
        }

        public AIConversationLogFilters build() {
            Objects.requireNonNull(organizationId, "organizationId is required");
            return new AIConversationLogFilters(this);
        }
    }
}
