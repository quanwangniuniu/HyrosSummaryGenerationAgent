package com.adsummarybeast.adsummarybeast.service.ai.streaming;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Structured result extracted from Dify streaming events.
 */
public final class DifyChatResponse {

    private final String conversationId;
    private final Map<String, Object> payload;
    private final Map<String, Object> rawEvents;
    private final BigDecimal totalTokens;
    private final BigDecimal totalPriceUsd;
    private final long durationMs;
    private final List<String> warnings;
    private final List<String> errors;

    private DifyChatResponse(Builder builder) {
        this.conversationId = builder.conversationId;
        this.payload = builder.payload;
        this.rawEvents = builder.rawEvents;
        this.totalTokens = builder.totalTokens;
        this.totalPriceUsd = builder.totalPriceUsd;
        this.durationMs = builder.durationMs;
        this.warnings = builder.warnings;
        this.errors = builder.errors;
    }

    public static Builder builder() {
        return new Builder();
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

    public BigDecimal getTotalTokens() {
        return totalTokens;
    }

    public BigDecimal getTotalPriceUsd() {
        return totalPriceUsd;
    }

    public long getDurationMs() {
        return durationMs;
    }

    public List<String> getWarnings() {
        return warnings;
    }

    public List<String> getErrors() {
        return errors;
    }

    public static final class Builder {
        private String conversationId;
        private Map<String, Object> payload = Collections.emptyMap();
        private Map<String, Object> rawEvents = Collections.emptyMap();
        private BigDecimal totalTokens = BigDecimal.ZERO;
        private BigDecimal totalPriceUsd = BigDecimal.ZERO;
        private long durationMs;
        private List<String> warnings = Collections.emptyList();
        private List<String> errors = Collections.emptyList();

        private Builder() {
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

        public Builder totalTokens(BigDecimal value) {
            this.totalTokens = value != null ? value : BigDecimal.ZERO;
            return this;
        }

        public Builder totalPriceUsd(BigDecimal value) {
            this.totalPriceUsd = value != null ? value : BigDecimal.ZERO;
            return this;
        }

        public Builder durationMs(long value) {
            this.durationMs = Math.max(0, value);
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

        public DifyChatResponse build() {
            return new DifyChatResponse(this);
        }
    }
}
