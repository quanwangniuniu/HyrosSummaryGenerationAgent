package com.adsummarybeast.adsummarybeast.service;

import com.adsummarybeast.adsummarybeast.dto.ai.AIConversationDetailDto;
import com.adsummarybeast.adsummarybeast.dto.ai.AIConversationListItemDto;
import com.adsummarybeast.adsummarybeast.dto.ai.ReportReferenceDto;
import com.adsummarybeast.adsummarybeast.dto.ai.UsageSummaryDto;
import com.adsummarybeast.adsummarybeast.mapper.AIConversationLogMapper;
import com.adsummarybeast.adsummarybeast.model.AIConversationLog;
import com.adsummarybeast.adsummarybeast.repository.AIConversationLogRepository;
import com.adsummarybeast.adsummarybeast.repository.spec.AIConversationLogFilters;
import com.adsummarybeast.adsummarybeast.security.TenantContext;
import com.adsummarybeast.adsummarybeast.web.ForbiddenException;
import com.adsummarybeast.adsummarybeast.web.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AIConversationLogQueryServiceTest {

    @Mock
    private AIConversationLogRepository repository;

    @Mock
    private AIConversationLogMapper mapper;

    @InjectMocks
    private AIConversationLogQueryService service;

    @Test
    void shouldFindConversationsAndMapPage() {
        AIConversationLog entity = buildEntity();
        Page<AIConversationLog> page = new PageImpl<>(Collections.singletonList(entity),
                PageRequest.of(0, 1), 1);
        when(repository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(page);

        AIConversationListItemDto dto = new AIConversationListItemDto(
                entity.getId(),
                entity.getConversationId(),
                entity.getMode(),
                entity.getTone(),
                entity.getGranularity(),
                entity.getIndustry(),
                entity.getStartDate(),
                entity.getEndDate(),
                "[REDACTED]",
                true,
                "success",
                entity.getTotalTokens(),
                entity.getTotalPriceUsd(),
                entity.getTotalPriceAud(),
                entity.getDurationMs(),
                entity.getCreatedAt(),
                new ReportReferenceDto(201L, "/api/summaries/201")
        );
        when(mapper.toListItem(entity)).thenReturn(dto);

        AIConversationLogFilters filters = AIConversationLogFilters.builder()
                .organizationId(42L)
                .build();

        Page<AIConversationListItemDto> result = service.findConversations(filters, PageRequest.of(0, 1));

        assertThat(result.getContent()).containsExactly(dto);
        ArgumentCaptor<Specification<AIConversationLog>> specCaptor = ArgumentCaptor.forClass(Specification.class);
        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(repository).findAll(specCaptor.capture(), pageableCaptor.capture());
        assertThat(pageableCaptor.getValue().getPageNumber()).isEqualTo(0);
    }

    @Test
    void shouldReturnDetailWhenOrganizationMatches() {
        AIConversationLog entity = buildEntity();
        when(repository.findById(entity.getId())).thenReturn(Optional.of(entity));

        AIConversationDetailDto dto = new AIConversationDetailDto(
                entity.getId(),
                entity.getConversationId(),
                entity.getOrganizationId(),
                entity.getUserId(),
                entity.getSummaryId(),
                entity.getUploadId(),
                entity.getMode(),
                entity.getTone(),
                entity.getGranularity(),
                entity.getIndustry(),
                entity.getStartDate(),
                entity.getEndDate(),
                entity.getDescription(),
                false,
                entity.isAiEnhancement(),
                entity.getStatus().name(),
                entity.getErrorMessage(),
                entity.getDurationMs(),
                new UsageSummaryDto(entity.getTotalTokens(), entity.getTotalPriceUsd(), entity.getTotalPriceAud()),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                null,
                null,
                null,
                new ReportReferenceDto(201L, "/api/summaries/201")
        );
        when(mapper.toDetail(entity)).thenReturn(dto);

        TenantContext context = new TenantContext(42L, 7L, "user@example.com");
        AIConversationDetailDto result = service.getConversation(entity.getId(), context);

        assertThat(result.getId()).isEqualTo(entity.getId());
    }

    @Test
    void shouldThrowForbiddenWhenOrganizationMismatch() {
        AIConversationLog entity = buildEntity();
        when(repository.findById(entity.getId())).thenReturn(Optional.of(entity));

        TenantContext context = new TenantContext(999L, 7L, "user@example.com");
        assertThatThrownBy(() -> service.getConversation(entity.getId(), context))
                .isInstanceOf(ForbiddenException.class);
    }

    @Test
    void shouldThrowNotFoundWhenMissing() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        TenantContext context = new TenantContext(42L, 7L, "user@example.com");
        assertThatThrownBy(() -> service.getConversation(id, context))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    private AIConversationLog buildEntity() {
        AIConversationLog log = new AIConversationLog();
        log.setId(UUID.randomUUID());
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
        log.setConversationId("conv-" + UUID.randomUUID());
        log.setStatus(com.adsummarybeast.adsummarybeast.model.AIConversationStatus.success);
        log.setErrorMessage(null);
        log.setDurationMs(1200);
        log.setTotalTokens(BigDecimal.valueOf(123));
        log.setTotalPriceUsd(BigDecimal.valueOf(1.23));
        log.setTotalPriceAud(BigDecimal.valueOf(1.95));
        OffsetDateTime created = OffsetDateTime.now();
        log.setCreatedAt(created);
        log.setUpdatedAt(created.plusMinutes(1));
        return log;
    }
}
