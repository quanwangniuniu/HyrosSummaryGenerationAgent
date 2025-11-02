package com.adsummarybeast.adsummarybeast.dto.ai;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.JsonNode;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Schema(name = "AIConversationDetail", description = "Full representation of an AI conversation log record.")
public final class AIConversationDetailDto {

    @Schema(description = "Primary key of the conversation log record.")
    private final UUID id;
    @Schema(description = "Dify session identifier for correlation only; not a resource identifier.")
    private final String conversationId;
    @Schema(description = "Tenant identifier owning the record.")
    private final Long organizationId;
    @Schema(description = "Identifier of the user who initiated the conversation.")
    private final Long userId;
    @Schema(description = "Linked summary identifier when applicable.")
    private final Long summaryId;
    @Schema(description = "Linked upload identifier when applicable.")
    private final Long uploadId;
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
    @Schema(description = "Original description captured for the conversation.")
    private final String description;
    @Schema(description = "Indicates whether description redaction was applied in this response.")
    private final boolean descriptionRedacted;
    @Schema(description = "True when AI enhancement was requested.")
    private final boolean aiEnhancement;
    @Schema(description = "Terminal status of the AI conversation.")
    private final String status;
    @Schema(description = "Captured error message when status indicates fallback or error.")
    private final String errorMessage;
    @Schema(description = "Processing duration in milliseconds.")
    private final int durationMs;
    @Schema(description = "Usage summary for the conversation.")
    private final UsageSummaryDto usage;
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    @Schema(description = "Creation timestamp (UTC).")
    private final OffsetDateTime createdAt;
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    @Schema(description = "Last update timestamp (UTC).")
    private final OffsetDateTime updatedAt;
    @Schema(description = "Captured request payload forwarded to Dify.")
    private final JsonNode requestPayload;
    @Schema(description = "Captured response payload returned by Dify.")
    private final JsonNode responsePayload;
    @Schema(description = "Raw streaming events emitted during the conversation.")
    private final JsonNode rawEvents;
    @Schema(description = "Cross-reference to the generated summary report when applicable.")
    private final ReportReferenceDto reportRef;

    public AIConversationDetailDto(UUID id,
                                   String conversationId,
                                   Long organizationId,
                                   Long userId,
                                   Long summaryId,
                                   Long uploadId,
                                   String mode,
                                   String tone,
                                   String granularity,
                                   String industry,
                                   LocalDate startDate,
                                   LocalDate endDate,
                                   String description,
                                   boolean descriptionRedacted,
                                   boolean aiEnhancement,
                                   String status,
                                   String errorMessage,
                                   int durationMs,
                                   UsageSummaryDto usage,
                                   OffsetDateTime createdAt,
                                   OffsetDateTime updatedAt,
                                   JsonNode requestPayload,
                                   JsonNode responsePayload,
                                   JsonNode rawEvents,
                                   ReportReferenceDto reportRef) {
        this.id = id;
        this.conversationId = conversationId;
        this.organizationId = organizationId;
        this.userId = userId;
        this.summaryId = summaryId;
        this.uploadId = uploadId;
        this.mode = mode;
        this.tone = tone;
        this.granularity = granularity;
        this.industry = industry;
        this.startDate = startDate;
        this.endDate = endDate;
        this.description = description;
        this.descriptionRedacted = descriptionRedacted;
        this.aiEnhancement = aiEnhancement;
        this.status = status;
        this.errorMessage = errorMessage;
        this.durationMs = durationMs;
        this.usage = usage;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.requestPayload = requestPayload;
        this.responsePayload = responsePayload;
        this.rawEvents = rawEvents;
        this.reportRef = reportRef;
    }

    public UUID getId() {
        return id;
    }

    public String getConversationId() {
        return conversationId;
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

    public boolean isAiEnhancement() {
        return aiEnhancement;
    }

    public String getStatus() {
        return status;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public int getDurationMs() {
        return durationMs;
    }

    public UsageSummaryDto getUsage() {
        return usage;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }

    public JsonNode getRequestPayload() {
        return requestPayload;
    }

    public JsonNode getResponsePayload() {
        return responsePayload;
    }

    public JsonNode getRawEvents() {
        return rawEvents;
    }

    public ReportReferenceDto getReportRef() {
        return reportRef;
    }
}
