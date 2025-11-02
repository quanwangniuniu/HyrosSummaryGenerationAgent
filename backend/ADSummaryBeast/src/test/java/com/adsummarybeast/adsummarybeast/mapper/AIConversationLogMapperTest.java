package com.adsummarybeast.adsummarybeast.mapper;

import com.adsummarybeast.adsummarybeast.dto.ai.AIConversationDetailDto;
import com.adsummarybeast.adsummarybeast.dto.ai.AIConversationListItemDto;
import com.adsummarybeast.adsummarybeast.dto.ai.ReportReferenceDto;
import com.adsummarybeast.adsummarybeast.model.AIConversationLog;
import com.adsummarybeast.adsummarybeast.model.AIConversationStatus;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class AIConversationLogMapperTest {

    private final AIConversationLogMapper mapper = new AIConversationLogMapper(new ObjectMapper());

    @Test
    void shouldMapEntityToListItemDtoWithPkAndReportRef() {
        AIConversationLog log = sampleLog();
        AIConversationListItemDto dto = mapper.toListItem(log);

        assertThat(dto.getId()).isEqualTo(log.getId());
        assertThat(dto.getConversationId()).isEqualTo("conv-123");
        assertThat(dto.getDescription()).isEqualTo("[REDACTED]");
        assertThat(dto.isDescriptionRedacted()).isTrue();
        ReportReferenceDto reportRef = dto.getReportRef();
        assertThat(reportRef).isNotNull();
        assertThat(reportRef.getSummaryId()).isEqualTo(201L);
        assertThat(reportRef.getUrl()).isEqualTo("/api/summaries/201");
    }

    @Test
    void shouldMapEntityToDetailDtoWithRawPayloads() {
        AIConversationLog log = sampleLog();
        log.setRequestPayload("{\"input\":\"value\"}");
        log.setResponsePayload("{\"output\":true}");
        log.setRawEvents("[{\"event\":\"token\"}]");

        AIConversationDetailDto dto = mapper.toDetail(log);

        assertThat(dto.getDescription()).isEqualTo("sensitive description");
        assertThat(dto.isDescriptionRedacted()).isFalse();
        assertThat(dto.getUsage().getTotalTokens()).isEqualTo(BigDecimal.valueOf(123));
        assertThat(dto.getRequestPayload().get("input").asText()).isEqualTo("value");
        assertThat(dto.getResponsePayload().get("output").asBoolean()).isTrue();
        assertThat(dto.getRawEvents().isArray()).isTrue();
    }

    @Test
    void shouldNotRedactDescriptionWhenBlank() {
        AIConversationLog log = sampleLog();
        log.setDescription(null);
        log.setSummaryId(null);

        AIConversationListItemDto dto = mapper.toListItem(log);

        assertThat(dto.isDescriptionRedacted()).isFalse();
        assertThat(dto.getDescription()).isNull();
        assertThat(dto.getReportRef()).isNull();
    }

    @Test
    void shouldFallbackToNullNodeOnInvalidJson() {
        AIConversationLog log = sampleLog();
        log.setRequestPayload("{invalid");
        log.setResponsePayload("");
        log.setRawEvents(null);

        AIConversationDetailDto dto = mapper.toDetail(log);

        assertThat(dto.getRequestPayload().isNull()).isTrue();
        assertThat(dto.getResponsePayload().isNull()).isTrue();
        assertThat(dto.getRawEvents().isNull()).isTrue();
    }

    private AIConversationLog sampleLog() {
        AIConversationLog log = new AIConversationLog();
        log.setId(UUID.fromString("8a6021c5-17f5-4ab0-8a68-0532a3e44dbe"));
        log.setOrganizationId(42L);
        log.setUserId(7L);
        log.setUploadId(101L);
        log.setSummaryId(201L);
        log.setMode("Default Summary");
        log.setTone("professional");
        log.setGranularity("detailed");
        log.setIndustry("Software");
        log.setStartDate(LocalDate.now().minusDays(7));
        log.setEndDate(LocalDate.now());
        log.setDescription("sensitive description");
        log.setAiEnhancement(true);
        log.setConversationId("conv-123");
        log.setRequestPayload("{}");
        log.setResponsePayload("{}");
        log.setRawEvents("{}");
        log.setStatus(AIConversationStatus.success);
        log.setDurationMs(1500);
        log.setTotalTokens(BigDecimal.valueOf(123));
        log.setTotalPriceUsd(BigDecimal.valueOf(1.23));
        log.setTotalPriceAud(BigDecimal.valueOf(1.95));
        OffsetDateTime created = OffsetDateTime.now(ZoneOffset.UTC);
        log.setCreatedAt(created);
        log.setUpdatedAt(created.plusMinutes(1));
        return log;
    }
}
