package com.adsummarybeast.adsummarybeast.service.ai;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Outcome produced by the AI enhancement adapter.
 */
public final class AiEnhancementResult {

    private final AiEnhancementStatus status;
    private final String conversationId;
    private final Map<String, Object> payload;
    private final Map<String, Object> rawEvents;
    private final AiEnhancementUsage usage;
    private final List<String> warnings;
    private final List<String> errors;

    private AiEnhancementResult(Builder builder) {
        this.status = builder.status;
        this.conversationId = builder.conversationId;
        this.payload = builder.payload;
        this.rawEvents = builder.rawEvents;
        this.usage = builder.usage;
        this.warnings = builder.warnings;
        this.errors = builder.errors;
    }

    public static Builder builder() {
        return new Builder();
    }

    public AiEnhancementStatus getStatus() {
        return status;
    }

    public String getConversationId() {
        return conversationId;
    }

    public Map<String, Object> getPayload() {
        return payload;
    }

    public Map<String, Object> getRawEvents() {
        return rawEvents;
    }

    public AiEnhancementUsage getUsage() {
        return usage;
    }

    public List<String> getWarnings() {
        return warnings;
    }

    public List<String> getErrors() {
        return errors;
    }

    public static final class Builder {
        private AiEnhancementStatus status = AiEnhancementStatus.FALLBACK;
        private String conversationId;
        private Map<String, Object> payload = Collections.emptyMap();
        private Map<String, Object> rawEvents = Collections.emptyMap();
        private AiEnhancementUsage usage = AiEnhancementUsage.empty();
        private List<String> warnings = Collections.emptyList();
        private List<String> errors = Collections.emptyList();

        private Builder() {
        }

        public Builder status(AiEnhancementStatus value) {
            this.status = value != null ? value : AiEnhancementStatus.FALLBACK;
            return this;
        }

        public Builder conversationId(String value) {
            this.conversationId = value;
            return this;
        }

        public Builder payload(Map<String, Object> value) {
            this.payload = value != null ? value : Collections.emptyMap();
            return this;
        }

        public Builder rawEvents(Map<String, Object> value) {
            this.rawEvents = value != null ? value : Collections.emptyMap();
            return this;
        }

        public Builder usage(AiEnhancementUsage value) {
            this.usage = value != null ? value : AiEnhancementUsage.empty();
            return this;
        }

        public Builder warnings(List<String> value) {
            this.warnings = value != null ? value : Collections.emptyList();
            return this;
        }

        public Builder errors(List<String> value) {
            this.errors = value != null ? value : Collections.emptyList();
            return this;
        }

        public AiEnhancementResult build() {
            return new AiEnhancementResult(this);
        }
    }
}
