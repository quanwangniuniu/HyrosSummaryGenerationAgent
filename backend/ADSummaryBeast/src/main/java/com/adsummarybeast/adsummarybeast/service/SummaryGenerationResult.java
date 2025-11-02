package com.adsummarybeast.adsummarybeast.service;

import com.adsummarybeast.adsummarybeast.model.Summary;
import com.adsummarybeast.adsummarybeast.service.ai.AiEnhancementStatus;
import com.adsummarybeast.adsummarybeast.service.ai.AiEnhancementUsage;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Aggregated result for summary generation, exposing AI enhancement metadata alongside the summary.
 */
public final class SummaryGenerationResult {

    private final Summary summary;
    private final boolean aiRequested;
    private final AiEnhancementStatus aiStatus;
    private final UUID difyLogId;
    private final String conversationId;
    private final Map<String, Object> aiPayload;
    private final AiEnhancementUsage usage;
    private final List<String> warnings;
    private final List<String> errors;

    private SummaryGenerationResult(Builder builder) {
        this.summary = builder.summary;
        this.aiRequested = builder.aiRequested;
        this.aiStatus = builder.aiStatus;
        this.difyLogId = builder.difyLogId;
        this.conversationId = builder.conversationId;
        this.aiPayload = builder.aiPayload;
        this.usage = builder.usage;
        this.warnings = builder.warnings;
        this.errors = builder.errors;
    }

    public Summary getSummary() {
        return summary;
    }

    public boolean isAiRequested() {
        return aiRequested;
    }

    public AiEnhancementStatus getAiStatus() {
        return aiStatus;
    }

    public UUID getDifyLogId() {
        return difyLogId;
    }

    /**
     * Returns the Dify conversation reference (non-primary identifier; slated for removal).
     */
    public String getConversationId() {
        return conversationId;
    }

    public Map<String, Object> getAiPayload() {
        return aiPayload;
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

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private Summary summary;
        private boolean aiRequested;
        private AiEnhancementStatus aiStatus = AiEnhancementStatus.FALLBACK;
        private UUID difyLogId;
        private String conversationId;
        private Map<String, Object> aiPayload = Collections.emptyMap();
        private AiEnhancementUsage usage = AiEnhancementUsage.empty();
        private List<String> warnings = new ArrayList<>();
        private List<String> errors = new ArrayList<>();

        private Builder() {
        }

        public Builder summary(Summary value) {
            this.summary = value;
            return this;
        }

        public Builder aiRequested(boolean value) {
            this.aiRequested = value;
            return this;
        }

        public Builder aiStatus(AiEnhancementStatus value) {
            this.aiStatus = value != null ? value : AiEnhancementStatus.FALLBACK;
            return this;
        }

        public Builder difyLogId(UUID value) {
            this.difyLogId = value;
            return this;
        }

        public Builder conversationId(String value) {
            this.conversationId = value;
            return this;
        }

        public Builder aiPayload(Map<String, Object> value) {
            this.aiPayload = value != null ? value : Collections.emptyMap();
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

        public Builder addWarning(String warning) {
            if (warning != null && !warning.trim().isEmpty()) {
                ensureWarningsMutable().add(warning);
            }
            return this;
        }

        public Builder addError(String error) {
            if (error != null && !error.trim().isEmpty()) {
                ensureErrorsMutable().add(error);
            }
            return this;
        }

        private List<String> ensureWarningsMutable() {
            if (!(warnings instanceof ArrayList)) {
                warnings = new ArrayList<>(warnings);
            }
            return warnings;
        }

        private List<String> ensureErrorsMutable() {
            if (!(errors instanceof ArrayList)) {
                errors = new ArrayList<>(errors);
            }
            return errors;
        }

        public SummaryGenerationResult build() {
            return new SummaryGenerationResult(this);
        }
    }
}
