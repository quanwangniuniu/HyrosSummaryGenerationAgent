package com.adsummarybeast.adsummarybeast.dto.ai;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Schema(name = "AIConversationListItem", description = "Lightweight projection of an AI conversation log record.")
public final class AIConversationListItemDto {

    @Schema(description = "Primary key of the conversation log record.")
    private final UUID id;
    @Schema(description = "Dify session identifier associated with this attempt.")
    private final String conversationId;
    @Schema(description = "Conversation mode that was requested.")
    private final String mode;
    @Schema(description = "Requested tone of voice.")
    private final String tone;
    @Schema(description = "Requested insight granularity.")
    private final String granularity;
    @Schema(description = "Industry context passed to Dify.")
    private final String industry;
    @Schema(description = "Start date of the reporting window.")
    private final LocalDate startDate;
    @Schema(description = "End date of the reporting window.")
    private final LocalDate endDate;
    @Schema(description = "Redacted description placeholder when redaction applies.")
    private final String description;
    @Schema(description = "True when description has been redacted in the list view.")
    private final boolean descriptionRedacted;
    @Schema(description = "Terminal status of the AI conversation.")
    private final String status;
    @Schema(description = "Total tokens consumed by the conversation.")
    private final BigDecimal totalTokens;
    @Schema(description = "Aggregated price denominated in USD across all events.")
    private final BigDecimal totalPriceUsd;
    @Schema(description = "Aggregated price denominated in AUD across all events.")
    private final BigDecimal totalPriceAud;
    @Schema(description = "Processing duration in milliseconds.")
    private final int durationMs;
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    @Schema(description = "Creation timestamp (UTC).")
    private final OffsetDateTime createdAt;
    @Schema(description = "Summary reference when the conversation is attached to a generated summary.")
    private final ReportReferenceDto reportRef;

    public AIConversationListItemDto(UUID id,
                                     String conversationId,
                                     String mode,
                                     String tone,
                                     String granularity,
                                     String industry,
                                     LocalDate startDate,
                                     LocalDate endDate,
                                     String description,
                                     boolean descriptionRedacted,
                                     String status,
                                     BigDecimal totalTokens,
                                     BigDecimal totalPriceUsd,
                                     BigDecimal totalPriceAud,
                                     int durationMs,
                                     OffsetDateTime createdAt,
                                     ReportReferenceDto reportRef) {
        this.id = id;
        this.conversationId = conversationId;
        this.mode = mode;
        this.tone = tone;
        this.granularity = granularity;
        this.industry = industry;
        this.startDate = startDate;
        this.endDate = endDate;
        this.description = description;
        this.descriptionRedacted = descriptionRedacted;
        this.status = status;
        this.totalTokens = totalTokens;
        this.totalPriceUsd = totalPriceUsd;
        this.totalPriceAud = totalPriceAud;
        this.durationMs = durationMs;
        this.createdAt = createdAt;
        this.reportRef = reportRef;
    }

    public UUID getId() {
        return id;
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

    public String getIndustry() {
        return industry;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public String getDescription() {
        return description;
    }

    public boolean isDescriptionRedacted() {
        return descriptionRedacted;
    }

    public String getStatus() {
        return status;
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

    public int getDurationMs() {
        return durationMs;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public ReportReferenceDto getReportRef() {
        return reportRef;
    }
}
