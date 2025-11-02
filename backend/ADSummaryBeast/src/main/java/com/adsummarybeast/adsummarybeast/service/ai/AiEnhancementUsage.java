package com.adsummarybeast.adsummarybeast.service.ai;

import java.math.BigDecimal;

/**
 * Aggregated usage metrics returned from an AI enhancement attempt.
 */
public final class AiEnhancementUsage {

    private final BigDecimal totalTokens;
    private final BigDecimal totalPriceUsd;
    private final BigDecimal totalPriceAud;
    private final long durationMs;

    private AiEnhancementUsage(Builder builder) {
        this.totalTokens = builder.totalTokens;
        this.totalPriceUsd = builder.totalPriceUsd;
        this.totalPriceAud = builder.totalPriceAud;
        this.durationMs = builder.durationMs;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static AiEnhancementUsage empty() {
        return builder().build();
    }

    public BigDecimal getTotalTokens() {
        return totalTokens;
    }

    public BigDecimal getTotalPriceUsd() {
        return totalPriceUsd;
    }

    public BigDecimal getTotalPriceAud() {
        return totalPriceAud;
    }

    public long getDurationMs() {
        return durationMs;
    }

    public static final class Builder {
        private BigDecimal totalTokens = BigDecimal.ZERO;
        private BigDecimal totalPriceUsd = BigDecimal.ZERO;
        private BigDecimal totalPriceAud = BigDecimal.ZERO;
        private long durationMs;

        private Builder() {
        }

        public Builder totalTokens(BigDecimal value) {
            this.totalTokens = value != null ? value : BigDecimal.ZERO;
            return this;
        }

        public Builder totalPriceUsd(BigDecimal value) {
            this.totalPriceUsd = value != null ? value : BigDecimal.ZERO;
            return this;
        }

        public Builder totalPriceAud(BigDecimal value) {
            this.totalPriceAud = value != null ? value : BigDecimal.ZERO;
            return this;
        }

        public Builder durationMs(long value) {
            this.durationMs = Math.max(value, 0L);
            return this;
        }

        public AiEnhancementUsage build() {
            return new AiEnhancementUsage(this);
        }
    }
}
