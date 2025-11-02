package com.adsummarybeast.adsummarybeast.service;

import com.adsummarybeast.adsummarybeast.model.ReportUpload;
import com.adsummarybeast.adsummarybeast.model.Summary;
import com.adsummarybeast.adsummarybeast.repository.AIConversationLogRepository;
import com.adsummarybeast.adsummarybeast.repository.ReportUploadRepository;
import com.adsummarybeast.adsummarybeast.service.ai.AiEnhancementAdapter;
import com.adsummarybeast.adsummarybeast.service.ai.AiEnhancementRequest;
import com.adsummarybeast.adsummarybeast.service.ai.AiEnhancementResult;
import com.adsummarybeast.adsummarybeast.service.ai.AiEnhancementStatus;
import com.adsummarybeast.adsummarybeast.service.ai.AiEnhancementUsage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SummaryGenerationServiceTest {

    @Mock private DifyService difyService;
    @Mock private AiEnhancementAdapter aiAdapter;
    @Mock private ReportUploadRepository reportUploadRepository;
    @Mock private AIConversationLogService aiConversationLogService;
    @Mock private AIConversationLogRepository aiConversationLogRepository;

    private SummaryGenerationService service;

    @BeforeEach
    void setUp() {
        service = new SummaryGenerationService(
                difyService,
                aiAdapter,
                reportUploadRepository,
                aiConversationLogService,
                aiConversationLogRepository,
                "1.53"
        );
    }

    private byte[] csvBytes() {
        String csv = String.join("\n",
                "Name,Clicks,Cost,Total Revenue,Leads",
                "Campaign A,10,20.5,100,2",
                "Campaign B,5,10,50,1");
        return csv.getBytes();
    }

    @Test
    void generateSummaryWithDetails_AiSuccess() {
        ReportUpload upload = new ReportUpload();
        upload.setOrganizationId(3L);
        upload.setOwnerUserId(10L);
        upload.setIndustry("tech");
        upload.setDescription("desc");
        upload.setReportingStart(LocalDate.now());
        upload.setReportingEnd(LocalDate.now());
        when(reportUploadRepository.findById(7L)).thenReturn(Optional.of(upload));

        Map<String, Object> payload = new HashMap<>();
        payload.put("insights", "Great perf");
        payload.put("recommendations", Arrays.asList("Do X", "Do Y"));

        AiEnhancementUsage usage = AiEnhancementUsage.builder()
                .totalTokens(BigDecimal.valueOf(123))
                .totalPriceUsd(BigDecimal.valueOf(0.01))
                .durationMs(3210)
                .build();

        AiEnhancementResult result = AiEnhancementResult.builder()
                .status(AiEnhancementStatus.SUCCESS)
                .conversationId("conv-1")
                .payload(payload)
                .usage(usage)
                .build();

        when(aiAdapter.enhance(any(AiEnhancementRequest.class))).thenReturn(result);
        when(aiConversationLogRepository.findFirstByConversationIdOrderByCreatedAtDesc("conv-1"))
                .thenReturn(Optional.empty());

        SummaryGenerationResult out = service.generateSummaryWithDetails(csvBytes(), 7L, "Exec", "professional", "detailed", true);
        assertTrue(out.isAiRequested());
        assertEquals(AiEnhancementStatus.SUCCESS, out.getAiStatus());
        assertEquals("conv-1", out.getConversationId());
        assertEquals(123, out.getUsage().getTotalTokens().intValue());

        Summary summary = out.getSummary();
        assertEquals("COMPLETED", summary.getStatus());
        assertEquals(123, summary.getTokenCost());
        assertNotNull(summary.getCsvMetrics());
        assertNotNull(summary.getCampaignData());
        assertNotNull(summary.getInsights());
        assertNotNull(summary.getDifyInsights());

        // verify adapter request roughly includes our inputs
        ArgumentCaptor<AiEnhancementRequest> cap = ArgumentCaptor.forClass(AiEnhancementRequest.class);
        verify(aiAdapter).enhance(cap.capture());
        assertEquals("Exec", cap.getValue().getSummaryName());
        assertEquals("professional", cap.getValue().getTone());
    }

    @Test
    void generateSummaryWithDetails_AiDisabled() {
        SummaryGenerationResult out = service.generateSummaryWithDetails(csvBytes(), 9L, "Name", "tone", "gran", false);
        assertFalse(out.isAiRequested());
        assertEquals(AiEnhancementStatus.FALLBACK, out.getAiStatus());
        assertEquals(0, out.getUsage().getTotalTokens().intValue());
        assertNull(out.getSummary().getDifyInsights());
        verifyNoInteractions(aiAdapter, reportUploadRepository, aiConversationLogService, aiConversationLogRepository);
    }

    @Test
    void buildAiInsightsText_formatsSegments() {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("recommendations", Arrays.asList("A", "B"));
        payload.put("insights", "Observations");
        payload.put("note", Collections.singletonMap("k", "v"));

        String text = service.buildAiInsightsText(payload);
        assertTrue(text.contains("Recommendations:"));
        assertTrue(text.contains("Analysis:"));
        assertTrue(text.contains("Note:"));
        assertTrue(text.contains("A"));
        assertTrue(text.contains("Observations"));
        assertTrue(text.contains("k: v"));
    }

    @Test
    void buildAiInsightsTextFromJson_handlesInvalid() {
        assertNull(service.buildAiInsightsTextFromJson(null));
        assertNull(service.buildAiInsightsTextFromJson(""));
        assertNull(service.buildAiInsightsTextFromJson("not-json"));

        String json = "{\"recommendations\":[\"A\"],\"insights\":\"I\"}";
        String text = service.buildAiInsightsTextFromJson(json);
        assertNotNull(text);
        assertTrue(text.contains("Recommendations:"));
        assertTrue(text.contains("I"));
    }

    @Test
    void generateReportFromBytes_returnsPdfBytes() {
        byte[] pdf = service.generateReportFromBytes(csvBytes(), null);
        assertNotNull(pdf);
        assertTrue(pdf.length > 0);
    }
}
