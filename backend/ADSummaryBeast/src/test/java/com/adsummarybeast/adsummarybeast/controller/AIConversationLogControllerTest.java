package com.adsummarybeast.adsummarybeast.controller;

import com.adsummarybeast.adsummarybeast.dto.ai.AIConversationDetailDto;
import com.adsummarybeast.adsummarybeast.dto.ai.AIConversationListItemDto;
import com.adsummarybeast.adsummarybeast.dto.ai.ReportReferenceDto;
import com.adsummarybeast.adsummarybeast.dto.ai.UsageSummaryDto;
import com.adsummarybeast.adsummarybeast.model.AIConversationStatus;
import com.adsummarybeast.adsummarybeast.repository.spec.AIConversationLogFilters;
import com.adsummarybeast.adsummarybeast.security.TenantContext;
import com.adsummarybeast.adsummarybeast.security.TenantContextService;
import com.adsummarybeast.adsummarybeast.service.AIConversationLogQueryService;
import com.adsummarybeast.adsummarybeast.web.ResourceNotFoundException;
import com.fasterxml.jackson.databind.node.NullNode;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.test.web.servlet.MockMvc;

import javax.servlet.http.Cookie;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AIConversationLogController.class)
class AIConversationLogControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AIConversationLogQueryService queryService;

    @MockBean
    private TenantContextService tenantContextService;

    @Test
    void shouldListWithPkBasedPaginationAndFilters() throws Exception {
        TenantContext context = new TenantContext(42L, 7L, "user@example.com");
        given(tenantContextService.requireContext(any())).willReturn(context);

        AIConversationListItemDto item = new AIConversationListItemDto(
                UUID.fromString("8a6021c5-17f5-4ab0-8a68-0532a3e44dbe"),
                "conv-123",
                "Default Summary",
                "professional",
                "detailed",
                "Software",
                LocalDate.of(2024, 1, 1),
                LocalDate.of(2024, 1, 31),
                "[REDACTED]",
                true,
                "success",
                BigDecimal.valueOf(120),
                BigDecimal.valueOf(1.20),
                BigDecimal.valueOf(1.80),
                1400,
                OffsetDateTime.now(ZoneOffset.UTC),
                new ReportReferenceDto(99L, "/api/summaries/99")
        );

        Page<AIConversationListItemDto> page = new PageImpl<>(
                java.util.Collections.singletonList(item),
                PageRequest.of(0, 20),
                1
        );

        given(queryService.findConversations(any(), any())).willReturn(page);

        mockMvc.perform(get("/api/ai/conversations")
                .cookie(new Cookie("jwt", "token"))
                .param("size", "20")
                .param("sort", "createdAt", "desc")
                .param("tone", "professional")
                .param("granularity", "detailed")
                .param("status", "success")
                .param("dateFrom", "2024-01-01")
                .param("dateTo", "2024-01-31")
                .header("X-Trace-Id", "trace-123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value("8a6021c5-17f5-4ab0-8a68-0532a3e44dbe"))
                .andExpect(jsonPath("$.content[0].descriptionRedacted").value(true))
                .andExpect(jsonPath("$.content[0].reportRef.summaryId").value(99));

        ArgumentCaptor<AIConversationLogFilters> filtersCaptor = ArgumentCaptor.forClass(AIConversationLogFilters.class);
        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(queryService).findConversations(filtersCaptor.capture(), pageableCaptor.capture());
        AIConversationLogFilters filters = filtersCaptor.getValue();
        assertThat(filters.getOrganizationId()).isEqualTo(42L);
        assertThat(filters.getStatus()).isEqualTo(AIConversationStatus.success);
        assertThat(filters.getCreatedFrom()).isNotNull();
        assertThat(filters.getCreatedFrom().toLocalDate()).isEqualTo(LocalDate.of(2024, 1, 1));
        assertThat(filters.getCreatedTo()).isNotNull();
        assertThat(filters.getCreatedTo().toLocalDate()).isEqualTo(LocalDate.of(2024, 1, 31));
        Pageable pageable = pageableCaptor.getValue();
        Sort.Order createdAtOrder = pageable.getSort().getOrderFor("createdAt");
        assertThat(createdAtOrder).isNotNull();
        assertThat(createdAtOrder.getDirection()).isEqualTo(Sort.Direction.DESC);
    }

    @Test
    void shouldRejectInvalidModeValue() throws Exception {
        TenantContext context = new TenantContext(42L, 7L, "user@example.com");
        given(tenantContextService.requireContext(any())).willReturn(context);

        mockMvc.perform(get("/api/ai/conversations")
                        .cookie(new Cookie("jwt", "token"))
                        .param("mode", "unsupported"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Unsupported mode value"));
    }

    @Test
    void shouldRejectInvalidToneValue() throws Exception {
        TenantContext context = new TenantContext(42L, 7L, "user@example.com");
        given(tenantContextService.requireContext(any())).willReturn(context);

        mockMvc.perform(get("/api/ai/conversations")
                        .cookie(new Cookie("jwt", "token"))
                        .param("tone", "friendly"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Unsupported tone value"));
    }

    @Test
    void shouldRejectInvalidSortDirection() throws Exception {
        TenantContext context = new TenantContext(42L, 7L, "user@example.com");
        given(tenantContextService.requireContext(any())).willReturn(context);

        mockMvc.perform(get("/api/ai/conversations")
                        .cookie(new Cookie("jwt", "token"))
                        .param("sort", "createdAt", "sideways"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Unsupported sort direction: sideways"));
    }

    @Test
    void shouldRejectUnsupportedSortProperty() throws Exception {
        TenantContext context = new TenantContext(42L, 7L, "user@example.com");
        given(tenantContextService.requireContext(any())).willReturn(context);

        mockMvc.perform(get("/api/ai/conversations")
                        .cookie(new Cookie("jwt", "token"))
                        .param("sort", "unknownField"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Unsupported sort property: unknownField"));
    }

    @Test
    void shouldRejectZeroSize() throws Exception {
        TenantContext context = new TenantContext(42L, 7L, "user@example.com");
        given(tenantContextService.requireContext(any())).willReturn(context);

        mockMvc.perform(get("/api/ai/conversations")
                        .cookie(new Cookie("jwt", "token"))
                        .param("size", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("size must be greater than zero"));
    }

    @Test
    void shouldRejectDateRangeWhenFromAfterTo() throws Exception {
        TenantContext context = new TenantContext(42L, 7L, "user@example.com");
        given(tenantContextService.requireContext(any())).willReturn(context);

        mockMvc.perform(get("/api/ai/conversations")
                        .cookie(new Cookie("jwt", "token"))
                        .param("dateFrom", "2024-02-01")
                        .param("dateTo", "2024-01-01"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("dateFrom must be on or before dateTo"));
    }

    @Test
    void shouldAcceptCommaDelimitedSortToken() throws Exception {
        TenantContext context = new TenantContext(42L, 7L, "user@example.com");
        given(tenantContextService.requireContext(any())).willReturn(context);

        Page<AIConversationListItemDto> page = new PageImpl<>(
                java.util.Collections.emptyList(),
                PageRequest.of(0, 20),
                0
        );
        given(queryService.findConversations(any(), any())).willReturn(page);

        mockMvc.perform(get("/api/ai/conversations")
                        .cookie(new Cookie("jwt", "token"))
                        .param("sort", "totalTokens,asc"))
                .andExpect(status().isOk());

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(queryService).findConversations(any(), pageableCaptor.capture());
        Sort.Order order = pageableCaptor.getValue().getSort().getOrderFor("totalTokens");
        assertThat(order).isNotNull();
        assertThat(order.getDirection()).isEqualTo(Sort.Direction.ASC);
    }

    @Test
    void shouldReturnForbiddenWhenOrganizationMismatch() throws Exception {
        TenantContext context = new TenantContext(42L, 7L, "user@example.com");
        given(tenantContextService.requireContext(any())).willReturn(context);

        mockMvc.perform(get("/api/ai/conversations")
                        .cookie(new Cookie("jwt", "token"))
                        .param("organizationId", "999"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Cross-organization access is not permitted"));

        verifyNoInteractions(queryService);
    }

    @Test
    void shouldRejectInvalidStatusValue() throws Exception {
        TenantContext context = new TenantContext(42L, 7L, "user@example.com");
        given(tenantContextService.requireContext(any())).willReturn(context);

        mockMvc.perform(get("/api/ai/conversations")
                        .cookie(new Cookie("jwt", "token"))
                        .param("status", "completed"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Unsupported status value"));
    }

    @Test
    void shouldApplyConversationIdAndModeFilters() throws Exception {
        TenantContext context = new TenantContext(42L, 7L, "user@example.com");
        given(tenantContextService.requireContext(any())).willReturn(context);

        Page<AIConversationListItemDto> page = new PageImpl<>(
                java.util.Collections.emptyList(),
                PageRequest.of(0, 20),
                0
        );
        given(queryService.findConversations(any(), any())).willReturn(page);

        mockMvc.perform(get("/api/ai/conversations")
                        .cookie(new Cookie("jwt", "token"))
                        .param("conversationId", "conv-123")
                        .param("mode", "comparative")
                        .param("granularity", "comprehensive"))
                .andExpect(status().isOk());

        ArgumentCaptor<AIConversationLogFilters> filtersCaptor = ArgumentCaptor.forClass(AIConversationLogFilters.class);
        verify(queryService).findConversations(filtersCaptor.capture(), any());
        AIConversationLogFilters filters = filtersCaptor.getValue();
        assertThat(filters.getConversationId()).isEqualTo("conv-123");
        assertThat(filters.getMode()).isEqualTo("Comparative Analysis");
        assertThat(filters.getGranularity()).isEqualTo("comprehensive");
    }

    @Test
    void shouldAcceptOrganizationIdWhenMatchingTenant() throws Exception {
        TenantContext context = new TenantContext(42L, 7L, "user@example.com");
        given(tenantContextService.requireContext(any())).willReturn(context);

        Page<AIConversationListItemDto> page = new PageImpl<>(
                java.util.Collections.emptyList(),
                PageRequest.of(0, 20),
                0
        );
        given(queryService.findConversations(any(), any())).willReturn(page);

        mockMvc.perform(get("/api/ai/conversations")
                        .cookie(new Cookie("jwt", "token"))
                        .param("organizationId", "42")
                        .param("dateFrom", "2024-01-01")
                        .param("dateTo", "2024-01-31"))
                .andExpect(status().isOk());

        verify(queryService).findConversations(any(), any());
    }

    @Test
    void shouldRejectNegativePage() throws Exception {
        TenantContext context = new TenantContext(42L, 7L, "user@example.com");
        given(tenantContextService.requireContext(any())).willReturn(context);

        mockMvc.perform(get("/api/ai/conversations")
                        .cookie(new Cookie("jwt", "token"))
                        .param("page", "-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("page must be zero or positive"));
    }

    @Test
    void shouldRejectInvalidGranularity() throws Exception {
        TenantContext context = new TenantContext(42L, 7L, "user@example.com");
        given(tenantContextService.requireContext(any())).willReturn(context);

        mockMvc.perform(get("/api/ai/conversations")
                        .cookie(new Cookie("jwt", "token"))
                        .param("granularity", "fine"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Unsupported granularity value"));
    }

    @Test
    void shouldGetDetailByPrimaryKey() throws Exception {
        TenantContext context = new TenantContext(42L, 7L, "user@example.com");
        given(tenantContextService.requireContext(any())).willReturn(context);

        AIConversationDetailDto detail = new AIConversationDetailDto(
                UUID.fromString("8a6021c5-17f5-4ab0-8a68-0532a3e44dbe"),
                "conv-123",
                42L,
                7L,
                99L,
                123L,
                "Default Summary",
                "professional",
                "detailed",
                "Software",
                LocalDate.of(2024, 1, 1),
                LocalDate.of(2024, 1, 31),
                "sensitive description",
                false,
                true,
                "success",
                null,
                1400,
                new UsageSummaryDto(BigDecimal.valueOf(120), BigDecimal.valueOf(1.2), BigDecimal.valueOf(1.8)),
                OffsetDateTime.now(ZoneOffset.UTC),
                OffsetDateTime.now(ZoneOffset.UTC),
                NullNode.getInstance(),
                NullNode.getInstance(),
                NullNode.getInstance(),
                new ReportReferenceDto(99L, "/api/summaries/99")
        );

        given(queryService.getConversation(any(), eq(context))).willReturn(detail);

        mockMvc.perform(get("/api/ai/conversations/{id}", detail.getId())
                        .cookie(new Cookie("jwt", "token")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("8a6021c5-17f5-4ab0-8a68-0532a3e44dbe"))
                .andExpect(jsonPath("$.descriptionRedacted").value(false))
                .andExpect(jsonPath("$.reportRef.summaryId").value(99));
    }

    @Test
    void shouldReturn404WhenPkNotFound() throws Exception {
        TenantContext context = new TenantContext(42L, 7L, "user@example.com");
        given(tenantContextService.requireContext(any())).willReturn(context);
        given(queryService.getConversation(any(), eq(context))).willThrow(new ResourceNotFoundException("Not found"));

        mockMvc.perform(get("/api/ai/conversations/{id}", UUID.randomUUID())
                        .cookie(new Cookie("jwt", "token")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Not found"));
    }

    @Test
    void shouldRejectPageSizeAboveMaximum() throws Exception {
        TenantContext context = new TenantContext(42L, 7L, "user@example.com");
        given(tenantContextService.requireContext(any())).willReturn(context);

        mockMvc.perform(get("/api/ai/conversations")
                        .cookie(new Cookie("jwt", "token"))
                        .param("size", "101"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("size must not exceed 100"));
    }
}
