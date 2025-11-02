package com.adsummarybeast.adsummarybeast.mapper;

import com.adsummarybeast.adsummarybeast.dto.ai.AIConversationDetailDto;
import com.adsummarybeast.adsummarybeast.dto.ai.AIConversationListItemDto;
import com.adsummarybeast.adsummarybeast.dto.ai.ReportReferenceDto;
import com.adsummarybeast.adsummarybeast.dto.ai.UsageSummaryDto;
import com.adsummarybeast.adsummarybeast.model.AIConversationLog;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.NullNode;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.io.IOException;

@Component
public class AIConversationLogMapper {

    private static final String REDACTED_VALUE = "[REDACTED]";

    private final ObjectMapper objectMapper;

    public AIConversationLogMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public AIConversationListItemDto toListItem(AIConversationLog log) {
        boolean hasDescription = StringUtils.hasText(log.getDescription());
        String description = hasDescription ? REDACTED_VALUE : log.getDescription();

        return new AIConversationListItemDto(
                log.getId(),
                log.getConversationId(),
                log.getMode(),
                log.getTone(),
                log.getGranularity(),
                log.getIndustry(),
                log.getStartDate(),
                log.getEndDate(),
                description,
                hasDescription,
                log.getStatus() != null ? log.getStatus().name() : null,
                log.getTotalTokens(),
                log.getTotalPriceUsd(),
                log.getTotalPriceAud(),
                log.getDurationMs(),
                log.getCreatedAt(),
                buildReportReference(log)
        );
    }

    public AIConversationDetailDto toDetail(AIConversationLog log) {
        return new AIConversationDetailDto(
                log.getId(),
                log.getConversationId(),
                log.getOrganizationId(),
                log.getUserId(),
                log.getSummaryId(),
                log.getUploadId(),
                log.getMode(),
                log.getTone(),
                log.getGranularity(),
                log.getIndustry(),
                log.getStartDate(),
                log.getEndDate(),
                log.getDescription(),
                false,
                log.isAiEnhancement(),
                log.getStatus() != null ? log.getStatus().name() : null,
                log.getErrorMessage(),
                log.getDurationMs(),
                new UsageSummaryDto(log.getTotalTokens(), log.getTotalPriceUsd(), log.getTotalPriceAud()),
                log.getCreatedAt(),
                log.getUpdatedAt(),
                toJsonNode(log.getRequestPayload()),
                toJsonNode(log.getResponsePayload()),
                toJsonNode(log.getRawEvents()),
                buildReportReference(log)
        );
    }

    private JsonNode toJsonNode(String rawJson) {
        if (!StringUtils.hasText(rawJson)) {
            return NullNode.getInstance();
        }
        try {
            return objectMapper.readTree(rawJson);
        } catch (IOException ex) {
            return NullNode.getInstance();
        }
    }

    private ReportReferenceDto buildReportReference(AIConversationLog log) {
        if (log.getSummaryId() == null) {
            return null;
        }
        return new ReportReferenceDto(log.getSummaryId(), "/api/summaries/" + log.getSummaryId());
    }
}
