package com.adsummarybeast.adsummarybeast.service;

import com.adsummarybeast.adsummarybeast.model.AIConversationLog;
import com.adsummarybeast.adsummarybeast.model.AIConversationStatus;
import com.adsummarybeast.adsummarybeast.repository.AIConversationLogRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@org.mockito.junit.jupiter.MockitoSettings(strictness = org.mockito.quality.Strictness.LENIENT)
class AIConversationLogServiceTest {

    @Mock
    private AIConversationLogRepository repository;

    private AIConversationLogService service;

    @BeforeEach
    void init() {
        service = new AIConversationLogService(repository, "1.53");
    }

    @Captor
    private ArgumentCaptor<AIConversationLog> logCaptor;

    @Test
    void recordConversationAggregatesUsageWithCustomRate() {
        AIConversationLog log = buildBaseLog(AIConversationStatus.success);
        log.setTotalTokens(null);
        log.setTotalPriceUsd(null);
        log.setTotalPriceAud(null);

        List<Map<String, Object>> events = new ArrayList<>();
        events.add(metadataUsageEvent("0.006287", 123));
        events.add(executionMetadataEvent(new BigDecimal("0.001000"), new BigDecimal("77")));
        events.add(metadataUsageEvent("invalid", "invalid"));

        BigDecimal customRate = new BigDecimal("1.50");

        when(repository.save(any(AIConversationLog.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AIConversationLog persisted = service.recordConversation(log, events, customRate);

        assertEquals(new BigDecimal("0.007287"), persisted.getTotalPriceUsd());
        assertEquals(new BigDecimal("0.010931"), persisted.getTotalPriceAud());
        assertEquals(new BigDecimal("200"), persisted.getTotalTokens());

        verify(repository).save(logCaptor.capture());
        AIConversationLog captured = logCaptor.getValue();
        assertEquals(persisted.getId(), captured.getId());
    }

    @Test
    void recordConversationUsesDefaultRateWhenNull() {
        AIConversationLog log = buildBaseLog(AIConversationStatus.fallback);
        log.setTotalTokens(BigDecimal.ZERO);
        log.setTotalPriceUsd(BigDecimal.ZERO);
        log.setTotalPriceAud(BigDecimal.ZERO);

        List<Map<String, Object>> events = new ArrayList<>();
        events.add(executionMetadataEvent(new BigDecimal("0.002500"), new BigDecimal("50")));

        when(repository.save(any(AIConversationLog.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AIConversationLog persisted = service.recordConversation(log, events, null);

        BigDecimal expectedAud = new BigDecimal("0.002500")
                .multiply(new BigDecimal("1.53"))
                .setScale(6, RoundingMode.HALF_UP);

        assertEquals(new BigDecimal("0.002500"), persisted.getTotalPriceUsd());
        assertEquals(expectedAud, persisted.getTotalPriceAud());
        assertEquals(new BigDecimal("50"), persisted.getTotalTokens());
    }

    @Test
    void recordConversationRejectsStartDateAfterEndDate() {
        AIConversationLog log = buildBaseLog(AIConversationStatus.success);
        log.setStartDate(LocalDate.of(2024, 2, 1));
        log.setEndDate(LocalDate.of(2024, 1, 1));

        assertThrows(IllegalArgumentException.class,
                () -> service.recordConversation(log, new ArrayList<Map<String, Object>>(), BigDecimal.ONE));
    }

    @Test
    void recordConversationRejectsOverlongDescription() {
        AIConversationLog log = buildBaseLog(AIConversationStatus.success);
        char[] chars = new char[2001];
        for (int i = 0; i < chars.length; i++) {
            chars[i] = 'x';
        }
        log.setDescription(new String(chars));

        assertThrows(IllegalArgumentException.class,
                () -> service.recordConversation(log, new ArrayList<Map<String, Object>>(), BigDecimal.ONE));
    }

    @Test
    void recordConversationRequiresErrorMessageForErrorStatus() {
        AIConversationLog log = buildBaseLog(AIConversationStatus.error);
        log.setErrorMessage("   ");

        assertThrows(IllegalArgumentException.class,
                () -> service.recordConversation(log, new ArrayList<Map<String, Object>>(), BigDecimal.ONE));
    }

    @Test
    void recordConversationRejectsNegativeDuration() {
        AIConversationLog log = buildBaseLog(AIConversationStatus.success);
        log.setDurationMs(-1);

        assertThrows(IllegalArgumentException.class,
                () -> service.recordConversation(log, new ArrayList<Map<String, Object>>(), BigDecimal.ONE));
    }

    private AIConversationLog buildBaseLog(AIConversationStatus status) {
        AIConversationLog log = new AIConversationLog();
        log.setMode("Default Summary");
        log.setTone("professional");
        log.setGranularity("detailed");
        log.setIndustry("Technology");
        log.setStartDate(LocalDate.of(2024, 1, 1));
        log.setEndDate(LocalDate.of(2024, 1, 31));
        log.setDescription("Redacted context");
        log.setAiEnhancement(true);
        log.setConversationId("conv-123");
        log.setRequestPayload("{\"inputs\":{}}");
        log.setResponsePayload("{\"insights\":[]}");
        log.setRawEvents("{\"events\":[]}");
        log.setStatus(status);
        if (status == AIConversationStatus.error) {
            log.setErrorMessage("Dify returned invalid JSON");
        }
        log.setDurationMs(2500);
        log.setTotalTokens(new BigDecimal("0"));
        log.setTotalPriceUsd(new BigDecimal("0"));
        log.setTotalPriceAud(new BigDecimal("0"));
        OffsetDateTime timestamp = OffsetDateTime.now();
        log.setCreatedAt(timestamp);
        log.setUpdatedAt(timestamp);
        log.setOrganizationId(1L);
        log.setUserId(2L);
        log.setUploadId(3L);
        log.setSummaryId(4L);
        return log;
    }

    private Map<String, Object> metadataUsageEvent(Object totalPrice, Object totalTokens) {
        Map<String, Object> usage = new HashMap<>();
        if (totalPrice != null) {
            usage.put("total_price", totalPrice);
        }
        if (totalTokens != null) {
            usage.put("total_tokens", totalTokens);
        }
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("usage", usage);
        Map<String, Object> event = new HashMap<>();
        event.put("metadata", metadata);
        return event;
    }

    private Map<String, Object> executionMetadataEvent(BigDecimal totalPrice, BigDecimal totalTokens) {
        Map<String, Object> executionMetadata = new HashMap<>();
        if (totalPrice != null) {
            executionMetadata.put("total_price", totalPrice);
        }
        if (totalTokens != null) {
            executionMetadata.put("total_tokens", totalTokens);
        }
        Map<String, Object> event = new HashMap<>();
        event.put("execution_metadata", executionMetadata);
        Map<String, Object> metadata = new HashMap<>();
        Map<String, Object> usage = new HashMap<>();
        usage.put("total_price", new BigDecimal("0"));
        usage.put("total_tokens", new BigDecimal("0"));
        metadata.put("usage", usage);
        event.put("metadata", metadata);
        return event;
    }

    @Test
    void backfillSummaryIdSkipsWhenConversationIdBlank() {
        service.backfillSummaryId("   ", 10L);
        verifyNoInteractions(repository);
    }

    @Test
    void backfillSummaryIdSkipsWhenSummaryIdNull() {
        service.backfillSummaryId("conv-999", null);
        verifyNoInteractions(repository);
    }

    @Test
    void backfillSummaryIdDoesNothingWhenLogMissing() {
        when(repository.findFirstByConversationIdOrderByCreatedAtDesc("conv-absent"))
                .thenReturn(Optional.empty());

        service.backfillSummaryId("conv-absent", 10L);

        verify(repository).findFirstByConversationIdOrderByCreatedAtDesc("conv-absent");
        verify(repository, never()).save(any(AIConversationLog.class));
    }

    @Test
    void backfillSummaryIdSkipsWhenAlreadySet() {
        AIConversationLog log = buildBaseLog(AIConversationStatus.success);
        log.setSummaryId(42L);
        when(repository.findFirstByConversationIdOrderByCreatedAtDesc("conv-same"))
                .thenReturn(Optional.of(log));

        service.backfillSummaryId("conv-same", 42L);

        verify(repository).findFirstByConversationIdOrderByCreatedAtDesc("conv-same");
        verify(repository, never()).save(any(AIConversationLog.class));
    }

    @Test
    void backfillSummaryIdUpdatesWhenMissing() {
        AIConversationLog log = buildBaseLog(AIConversationStatus.success);
        log.setSummaryId(null);
        when(repository.findFirstByConversationIdOrderByCreatedAtDesc("conv-new"))
                .thenReturn(Optional.of(log));
        when(repository.save(log)).thenReturn(log);

        service.backfillSummaryId("conv-new", 88L);

        assertEquals(88L, log.getSummaryId());
        verify(repository).findFirstByConversationIdOrderByCreatedAtDesc("conv-new");
        verify(repository).save(log);
    }

    @Test
    void backfillSummaryIdByLogIdSkipsWhenIdNull() {
        service.backfillSummaryId((UUID) null, 10L);
        verifyNoInteractions(repository);
    }

    @Test
    void backfillSummaryIdByLogIdUpdatesWhenMissing() {
        UUID logId = UUID.randomUUID();
        AIConversationLog log = buildBaseLog(AIConversationStatus.success);
        log.setSummaryId(null);
        when(repository.findById(logId)).thenReturn(Optional.of(log));
        when(repository.save(log)).thenReturn(log);

        service.backfillSummaryId(logId, 55L);

        assertEquals(55L, log.getSummaryId());
        verify(repository).findById(logId);
        verify(repository).save(log);
    }
}
