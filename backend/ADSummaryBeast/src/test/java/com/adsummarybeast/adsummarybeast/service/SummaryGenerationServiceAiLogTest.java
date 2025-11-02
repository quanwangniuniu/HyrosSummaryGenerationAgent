package com.adsummarybeast.adsummarybeast.service;

import com.adsummarybeast.adsummarybeast.model.AIConversationLog;
import com.adsummarybeast.adsummarybeast.model.AIConversationStatus;
import com.adsummarybeast.adsummarybeast.model.ReportUpload;
import com.adsummarybeast.adsummarybeast.repository.AIConversationLogRepository;
import com.adsummarybeast.adsummarybeast.repository.ReportUploadRepository;
import com.adsummarybeast.adsummarybeast.service.SummaryGenerationResult;
import com.adsummarybeast.adsummarybeast.service.ai.AiEnhancementAdapter;
import com.adsummarybeast.adsummarybeast.service.ai.AiEnhancementRequest;
import com.adsummarybeast.adsummarybeast.service.ai.AiEnhancementResult;
import com.adsummarybeast.adsummarybeast.service.ai.AiEnhancementStatus;
import com.adsummarybeast.adsummarybeast.service.ai.AiEnhancementUsage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SummaryGenerationServiceAiLogTest {

    @Mock
    private DifyService difyService;

    @Mock
    private AiEnhancementAdapter aiEnhancementAdapter;

    @Mock
    private ReportUploadRepository reportUploadRepository;

    @Mock
    private AIConversationLogService aiConversationLogService;

    @Mock
    private AIConversationLogRepository aiConversationLogRepository;

    private SummaryGenerationService summaryGenerationService;

    private ReportUpload upload;

    @BeforeEach
    void setUp() {
        summaryGenerationService = new SummaryGenerationService(difyService, aiEnhancementAdapter,
                reportUploadRepository, aiConversationLogService, aiConversationLogRepository, "1.53");

        upload = new ReportUpload();
        upload.setUploadId(1L);
        upload.setOrganizationId(5L);
        upload.setOwnerUserId(9L);
        upload.setIndustry("Software");
        upload.setDescription("Quarterly summary");
        upload.setReportingStart(LocalDate.of(2024, 1, 1));
        upload.setReportingEnd(LocalDate.of(2024, 1, 31));
        upload.setFileData(buildCsv().getBytes());
    }

    @Test
    void persistConversationLogOnSuccess() {
        when(reportUploadRepository.findById(1L)).thenReturn(Optional.of(upload));

        AiEnhancementUsage usage = AiEnhancementUsage.builder()
                .totalTokens(java.math.BigDecimal.valueOf(150))
                .totalPriceUsd(java.math.BigDecimal.valueOf(0.0125))
                .durationMs(3200)
                .build();

        Map<String, Object> payload = new HashMap<>();
        payload.put("answer", "Great performance");

        Map<String, Object> rawEvents = new HashMap<>();
        Map<String, Object> eventEntry = new HashMap<>();
        eventEntry.put("event", "workflow_finished");
        rawEvents.put("events", Collections.singletonList(eventEntry));

        AiEnhancementResult result = AiEnhancementResult.builder()
                .status(AiEnhancementStatus.SUCCESS)
                .conversationId("conv-321")
                .payload(payload)
                .rawEvents(rawEvents)
                .usage(usage)
                .build();

        when(aiEnhancementAdapter.enhance(any(AiEnhancementRequest.class))).thenReturn(result);
        when(aiConversationLogService.recordConversation(any(AIConversationLog.class), any(List.class), any()))
                .thenAnswer(invocation -> invocation.getArgument(0));
        UUID persistedId = UUID.randomUUID();
        AIConversationLog persistedLog = new AIConversationLog();
        persistedLog.setId(persistedId);
        when(aiConversationLogRepository.findFirstByConversationIdOrderByCreatedAtDesc("conv-321"))
                .thenReturn(Optional.of(persistedLog));

        summaryGenerationService.generateSummaryWithData(upload.getFileData(), 1L,
                "Executive Summary", "professional", "detailed", true);

        ArgumentCaptor<AIConversationLog> logCaptor = ArgumentCaptor.forClass(AIConversationLog.class);
        ArgumentCaptor<List> eventsCaptor = ArgumentCaptor.forClass(List.class);
        verify(aiConversationLogService).recordConversation(logCaptor.capture(), eventsCaptor.capture(), any());

        AIConversationLog log = logCaptor.getValue();
        assertEquals(AIConversationStatus.success, log.getStatus());
        assertEquals("conv-321", log.getConversationId());
        assertTrue(log.getRequestPayload().contains("\"mode\":\"Default Summary\""));
        assertTrue(log.getResponsePayload().contains("Great performance"));
        assertEquals(1, eventsCaptor.getValue().size());
    }

    @Test
    void generateSummaryWithDetailsReturnsMetadata() {
        when(reportUploadRepository.findById(1L)).thenReturn(Optional.of(upload));

        AiEnhancementUsage usage = AiEnhancementUsage.builder()
                .totalTokens(java.math.BigDecimal.valueOf(75))
                .totalPriceUsd(java.math.BigDecimal.valueOf(0.006))
                .durationMs(2100)
                .build();

        Map<String, Object> payload = Collections.singletonMap("answer", (Object) "Detailed insight");
        AiEnhancementResult result = AiEnhancementResult.builder()
                .status(AiEnhancementStatus.SUCCESS)
                .conversationId("conv-654")
                .payload(payload)
                .usage(usage)
                .build();

        when(aiEnhancementAdapter.enhance(any(AiEnhancementRequest.class))).thenReturn(result);
        when(aiConversationLogService.recordConversation(any(AIConversationLog.class), any(List.class), any()))
                .thenAnswer(invocation -> invocation.getArgument(0));
        UUID persistedId = UUID.randomUUID();
        AIConversationLog persistedLog = new AIConversationLog();
        persistedLog.setId(persistedId);
        when(aiConversationLogRepository.findFirstByConversationIdOrderByCreatedAtDesc("conv-654"))
                .thenReturn(Optional.of(persistedLog));

        SummaryGenerationResult generationResult = summaryGenerationService.generateSummaryWithDetails(
                upload.getFileData(), 1L, "Executive Summary", "professional", "detailed", true);

        assertEquals(AiEnhancementStatus.SUCCESS, generationResult.getAiStatus());
        assertEquals("conv-654", generationResult.getConversationId());
        assertEquals(payload, generationResult.getAiPayload());
        assertEquals(java.math.BigDecimal.valueOf(75), generationResult.getUsage().getTotalTokens());
        assertEquals(persistedId, generationResult.getDifyLogId());
    }

    @Test
    void persistConversationLogOnFallback() {
        when(reportUploadRepository.findById(1L)).thenReturn(Optional.of(upload));

        AiEnhancementResult result = AiEnhancementResult.builder()
                .status(AiEnhancementStatus.FALLBACK)
                .warnings(Collections.singletonList("No streaming output"))
                .build();

        when(aiEnhancementAdapter.enhance(any(AiEnhancementRequest.class))).thenReturn(result);
        when(aiConversationLogService.recordConversation(any(AIConversationLog.class), any(List.class), any()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        summaryGenerationService.generateSummaryWithData(upload.getFileData(), 1L,
                "Executive Summary", "professional", "detailed", true);

        ArgumentCaptor<AIConversationLog> logCaptor = ArgumentCaptor.forClass(AIConversationLog.class);
        verify(aiConversationLogService).recordConversation(logCaptor.capture(), any(List.class), any());

        AIConversationLog log = logCaptor.getValue();
        assertEquals(AIConversationStatus.fallback, log.getStatus());
        assertTrue(log.getErrorMessage().contains("No streaming output"));
    }

    @Test
    void persistConversationLogOnError() {
        when(reportUploadRepository.findById(1L)).thenReturn(Optional.of(upload));

        AiEnhancementResult result = AiEnhancementResult.builder()
                .status(AiEnhancementStatus.ERROR)
                .errors(Collections.singletonList("Network timeout"))
                .build();

        when(aiEnhancementAdapter.enhance(any(AiEnhancementRequest.class))).thenReturn(result);
        when(aiConversationLogService.recordConversation(any(AIConversationLog.class), any(List.class), any()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        summaryGenerationService.generateSummaryWithData(upload.getFileData(), 1L,
                "Executive Summary", "professional", "detailed", true);

        ArgumentCaptor<AIConversationLog> logCaptor = ArgumentCaptor.forClass(AIConversationLog.class);
        verify(aiConversationLogService).recordConversation(logCaptor.capture(), any(List.class), any());

        AIConversationLog log = logCaptor.getValue();
        assertEquals(AIConversationStatus.error, log.getStatus());
        assertTrue(log.getErrorMessage().contains("Network timeout"));
    }

    @Test
    void conversationLogFailureAddsWarningButDoesNotThrow() {
        when(reportUploadRepository.findById(1L)).thenReturn(Optional.of(upload));

        AiEnhancementUsage usage = AiEnhancementUsage.builder()
                .totalTokens(java.math.BigDecimal.valueOf(25))
                .totalPriceUsd(java.math.BigDecimal.ZERO)
                .durationMs(1800)
                .build();

        AiEnhancementResult result = AiEnhancementResult.builder()
                .status(AiEnhancementStatus.SUCCESS)
                .conversationId("conv-warning")
                .payload(Collections.singletonMap("answer", (Object) "Insight"))
                .usage(usage)
                .build();

        when(aiEnhancementAdapter.enhance(any(AiEnhancementRequest.class))).thenReturn(result);
        doThrow(new RuntimeException("write failed"))
                .when(aiConversationLogService)
                .recordConversation(any(AIConversationLog.class), any(List.class), any());

        SummaryGenerationResult generationResult = summaryGenerationService.generateSummaryWithDetails(
                upload.getFileData(), 1L,
                "Executive Summary", "professional", "detailed", true);

        assertTrue(generationResult.getWarnings().stream()
                .anyMatch(msg -> msg.contains("write failed")));
        assertEquals(AiEnhancementStatus.SUCCESS, generationResult.getAiStatus());
    }

    @Test
    void generateSummaryWithDetailsReturnsDisabledWhenAiNotRequested() {
        SummaryGenerationResult result = summaryGenerationService.generateSummaryWithDetails(
                upload.getFileData(), 1L,
                "Executive Summary", "professional", "detailed", false);

        assertEquals(false, result.isAiRequested());
        assertTrue(result.getWarnings().isEmpty());
        assertTrue(result.getErrors().isEmpty());
        assertEquals(AiEnhancementStatus.FALLBACK, result.getAiStatus());
    }

    @Test
    void generateSummaryWithDetailsReturnsFallbackWhenUploadMissing() {
        when(reportUploadRepository.findById(1L)).thenReturn(Optional.empty());

        SummaryGenerationResult result = summaryGenerationService.generateSummaryWithDetails(
                upload.getFileData(), 1L,
                "Executive Summary", "professional", "detailed", true);

        assertTrue(result.isAiRequested());
        assertEquals(AiEnhancementStatus.FALLBACK, result.getAiStatus());
        assertTrue(result.getAiPayload().isEmpty());
        assertTrue(result.getWarnings().stream()
                .anyMatch(msg -> msg.contains("Upload context missing")));
    }

    private String buildCsv() {
        return "Name,Cost,Clicks,Leads,Total Revenue,Status\n"
                + "Campaign A,1200,1000,80,4200,ACTIVE\n";
    }

    @Test
    void generateSummaryWithDetailsThrowsWhenCsvEmpty() {
        byte[] emptyCsv = "".getBytes(java.nio.charset.StandardCharsets.UTF_8);

        RuntimeException exception = org.junit.jupiter.api.Assertions.assertThrows(RuntimeException.class,
                () -> summaryGenerationService.generateSummaryWithDetails(emptyCsv, 1L,
                        "Executive Summary", "professional", "detailed", false));

        assertTrue(exception.getMessage().contains("Failed to generate summary"));
    }
}
