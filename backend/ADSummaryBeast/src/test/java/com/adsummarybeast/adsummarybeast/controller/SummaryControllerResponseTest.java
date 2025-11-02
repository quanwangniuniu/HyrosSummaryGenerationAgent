package com.adsummarybeast.adsummarybeast.controller;

import com.adsummarybeast.adsummarybeast.model.ReportUpload;
import com.adsummarybeast.adsummarybeast.model.Summary;
import com.adsummarybeast.adsummarybeast.repository.ReportUploadRepository;
import com.adsummarybeast.adsummarybeast.repository.SummaryRepository;
import com.adsummarybeast.adsummarybeast.service.AIConversationLogService;
import com.adsummarybeast.adsummarybeast.service.JwtService;
import com.adsummarybeast.adsummarybeast.service.SummaryGenerationResult;
import com.adsummarybeast.adsummarybeast.service.SummaryGenerationService;
import com.adsummarybeast.adsummarybeast.service.UserService;
import com.adsummarybeast.adsummarybeast.service.ShareLinkService;
import com.adsummarybeast.adsummarybeast.service.ai.AiEnhancementStatus;
import com.adsummarybeast.adsummarybeast.service.ai.AiEnhancementUsage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.MediaType;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SummaryControllerResponseTest {

    @Mock
    private SummaryRepository summaryRepository;

    @Mock
    private ReportUploadRepository reportUploadRepository;

    @Mock
    private SummaryGenerationService summaryGenerationService;

    @Mock
    private JwtService jwtService;

    @Mock
    private UserService userService;

    @Mock
    private AIConversationLogService aiConversationLogService;

    @Mock
    private ShareLinkService shareLinkService;

    @InjectMocks
    private SummaryController summaryController;

    private HttpServletRequest request;
    private Cookie[] cookies;

    private HttpServletRequest buildRequestWithoutCookies() {
        HttpServletRequest req = mock(HttpServletRequest.class);
        when(req.getCookies()).thenReturn(null);
        return req;
    }

    @BeforeEach
    void setUp() {
        summaryController = new SummaryController(summaryRepository, reportUploadRepository,
                summaryGenerationService, aiConversationLogService, jwtService, userService, shareLinkService);

        request = mock(HttpServletRequest.class);
        cookies = new Cookie[]{new Cookie("jwt", "token")};
        lenient().when(request.getCookies()).thenReturn(cookies);
        lenient().when(jwtService.extractEmail("token")).thenReturn("alice@example.com");

        com.adsummarybeast.adsummarybeast.model.AppUser user = new com.adsummarybeast.adsummarybeast.model.AppUser();
        user.setUserId(10L);
        com.adsummarybeast.adsummarybeast.model.Organization org = new com.adsummarybeast.adsummarybeast.model.Organization();
        org.setId(3L);
        user.setOrganization(org);
        lenient().when(userService.getUser("alice@example.com")).thenReturn(user);

        ReportUpload upload = new ReportUpload();
        upload.setUploadId(5L);
        upload.setOrganizationId(3L);
        upload.setOwnerUserId(10L);
        upload.setFileData("Name,Cost\nCampaign A,100\n".getBytes());
        upload.setReportingStart(LocalDate.now());
        upload.setReportingEnd(LocalDate.now());
        lenient().when(reportUploadRepository.findById(5L)).thenReturn(Optional.of(upload));

        lenient().when(summaryRepository.save(any(Summary.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void generateSummarySuccessResponseStructure() {
        Summary summary = new Summary();
        summary.setSummaryId(99L);
        summary.setStatus("COMPLETED");
        summary.setTokenCost(150);
        summary.setContent("Report content");
        summary.setCsvMetrics("{\"revenue\":4200}");
        summary.setCampaignData("{\"topCampaign\":\"Campaign A\"}");
        summary.setInsights("{\"insights\":[]}");
        summary.setDifyInsights("{\"answer\":\"Great performance\"}");

        UUID difyLogId = UUID.randomUUID();

        AiEnhancementUsage usage = AiEnhancementUsage.builder()
                .totalTokens(java.math.BigDecimal.valueOf(150))
                .totalPriceUsd(java.math.BigDecimal.valueOf(0.0125))
                .durationMs(3500)
                .build();

        SummaryGenerationResult generationResult = SummaryGenerationResult.builder()
                .summary(summary)
                .aiRequested(true)
                .aiStatus(AiEnhancementStatus.SUCCESS)
                .difyLogId(difyLogId)
                .conversationId("conv-123")
                .aiPayload(Collections.singletonMap("answer", (Object) "Great performance"))
                .usage(usage)
                .build();

        when(summaryGenerationService.generateSummaryWithDetails(any(byte[].class), any(Long.class),
                any(String.class), any(String.class), any(String.class), any(Boolean.class)))
                .thenReturn(generationResult);
        when(summaryGenerationService.buildAiInsightsText(any(Map.class))).thenReturn(null);
        when(summaryGenerationService.generateReportFromBytes(any(byte[].class), isNull()))
                .thenReturn(new byte[]{1, 2, 3});

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("uploadId", 5);
        requestBody.put("name", "Executive Summary");
        requestBody.put("tone", "professional");
        requestBody.put("granularity", "detailed");
        requestBody.put("useAI", true);

        ResponseEntity<?> response = summaryController.generateSummary(request, requestBody);

        Map<?, ?> body = (Map<?, ?>) response.getBody();
        Map<?, ?> aiEnhancement = (Map<?, ?>) body.get("aiEnhancement");

        assertEquals(99L, body.get("summaryId"));
        assertEquals("COMPLETED", body.get("status"));
        assertTrue((Boolean) body.get("useAI"));
        assertEquals("success", aiEnhancement.get("status"));
        assertEquals("conv-123", aiEnhancement.get("conversationId"));
        assertEquals(1, aiEnhancement.get("version"));
        assertEquals(Collections.emptyList(), aiEnhancement.get("warnings"));
        assertEquals(Collections.emptyList(), aiEnhancement.get("errors"));
        assertEquals(difyLogId, aiEnhancement.get("difyLogId"));

        Map<?, ?> usageMap = (Map<?, ?>) aiEnhancement.get("usage");
        assertEquals(150, usageMap.get("tokenCost"));

        verify(aiConversationLogService).backfillSummaryId(eq(difyLogId), eq(99L));
    }

    @Test
    void downloadSummaryUsesAiInsightsTextWhenAvailable() {
        Summary summary = new Summary();
        summary.setSummaryId(55L);
        summary.setOrganizationId(3L);
        summary.setStatus("COMPLETED");
        summary.setDifyInsights("{\"note\":\"hello\"}");

        when(summaryRepository.findById(55L)).thenReturn(Optional.of(summary));

        ReportUpload reportUpload = new ReportUpload();
        reportUpload.setOrganizationId(3L);
        reportUpload.setFileData("Campaign,Cost\nA,100\n".getBytes());

        when(reportUploadRepository.findByOrganizationId(3L)).thenReturn(Collections.singletonList(reportUpload));
        when(summaryGenerationService.buildAiInsightsTextFromJson("{\"note\":\"hello\"}")).thenReturn("hello");
        when(summaryGenerationService.generateReportFromBytes(same(reportUpload.getFileData()), eq("hello")))
                .thenReturn(new byte[]{10, 20, 30});

        ResponseEntity<?> response = summaryController.downloadSummary(55L, request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getHeaders().getContentType().includes(MediaType.APPLICATION_PDF));
        assertEquals(3, ((byte[]) response.getBody()).length);

        verify(summaryGenerationService, times(1)).generateReportFromBytes(same(reportUpload.getFileData()), eq("hello"));
    }

    @Test
    void generateSummaryFallbackResponseStructure() {
        Summary summary = new Summary();
        summary.setSummaryId(100L);
        summary.setStatus("COMPLETED");
        summary.setTokenCost(0);

        SummaryGenerationResult generationResult = SummaryGenerationResult.builder()
                .summary(summary)
                .aiRequested(true)
                .aiStatus(AiEnhancementStatus.FALLBACK)
                .warnings(Collections.singletonList("No streaming output"))
                .build();

        when(summaryGenerationService.generateSummaryWithDetails(any(byte[].class), any(Long.class),
                any(String.class), any(String.class), any(String.class), any(Boolean.class)))
                .thenReturn(generationResult);
        when(summaryGenerationService.buildAiInsightsText(any(Map.class))).thenReturn(null);
        when(summaryGenerationService.generateReportFromBytes(any(byte[].class), isNull()))
                .thenReturn(new byte[]{1, 2, 3});

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("uploadId", 5);
        requestBody.put("useAI", true);

        ResponseEntity<?> response = summaryController.generateSummary(request, requestBody);
        Map<?, ?> body = (Map<?, ?>) response.getBody();
        Map<?, ?> aiEnhancement = (Map<?, ?>) body.get("aiEnhancement");

        assertEquals("fallback", aiEnhancement.get("status"));
        List<?> warnings = (List<?>) aiEnhancement.get("warnings");
        assertEquals(1, warnings.size());
        assertTrue(warnings.get(0).toString().contains("No streaming output"));
        assertNull(aiEnhancement.get("difyLogId"));

        verify(aiConversationLogService).backfillSummaryId((String) isNull(), eq(100L));
    }

    @Test
    void generateSummaryDisabledResponseStructure() {
        Summary summary = new Summary();
        summary.setSummaryId(101L);
        summary.setStatus("COMPLETED");

        SummaryGenerationResult generationResult = SummaryGenerationResult.builder()
                .summary(summary)
                .aiRequested(false)
                .build();

        when(summaryGenerationService.generateSummaryWithDetails(any(byte[].class), any(Long.class),
                any(String.class), any(String.class), any(String.class), any(Boolean.class)))
                .thenReturn(generationResult);
        when(summaryGenerationService.buildAiInsightsText(any(Map.class))).thenReturn(null);
        when(summaryGenerationService.generateReportFromBytes(any(byte[].class), isNull()))
                .thenReturn(new byte[]{1, 2, 3});

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("uploadId", 5);
        requestBody.put("useAI", false);

        ResponseEntity<?> response = summaryController.generateSummary(request, requestBody);
        Map<?, ?> body = (Map<?, ?>) response.getBody();
        Map<?, ?> aiEnhancement = (Map<?, ?>) body.get("aiEnhancement");

        assertEquals("disabled", aiEnhancement.get("status"));
        assertFalse((Boolean) aiEnhancement.get("enabled"));
        assertNull(aiEnhancement.get("difyLogId"));

        verify(aiConversationLogService).backfillSummaryId((String) isNull(), eq(101L));
    }

    @Test
    void generateSummaryReturnsForbiddenWhenUploadNotOwned() {
        ReportUpload otherUpload = new ReportUpload();
        otherUpload.setUploadId(99L);
        otherUpload.setOrganizationId(999L);
        otherUpload.setOwnerUserId(888L);
        otherUpload.setReportingStart(LocalDate.now());
        otherUpload.setReportingEnd(LocalDate.now());
        otherUpload.setFileData("Name,Cost\nX,0\n".getBytes());
        when(reportUploadRepository.findById(99L)).thenReturn(Optional.of(otherUpload));

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("uploadId", 99);
        requestBody.put("useAI", true);

        ResponseEntity<?> response = summaryController.generateSummary(request, requestBody);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        verifyNoInteractions(aiConversationLogService);
    }

    @Test
    void generateSummaryReturnsErrorWhenUploadMissing() {
        when(reportUploadRepository.findById(42L)).thenReturn(Optional.empty());

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("uploadId", 42);
        requestBody.put("useAI", true);

        ResponseEntity<?> response = summaryController.generateSummary(request, requestBody);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        Map<?, ?> body = (Map<?, ?>) response.getBody();
        assertTrue(body.get("error").toString().contains("Report upload not found"));
        verifyNoInteractions(aiConversationLogService);
    }

    @Test
    void generateSummaryReturnsUnauthorizedWhenNoCookie() {
        HttpServletRequest noCookieRequest = buildRequestWithoutCookies();

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("uploadId", 5);

        ResponseEntity<?> response = summaryController.generateSummary(noCookieRequest, requestBody);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        verifyNoInteractions(aiConversationLogService);
    }

    @Test
    void generateSummaryReturnsInternalServerErrorWhenServiceFails() {
        when(summaryGenerationService.generateSummaryWithDetails(any(byte[].class), any(Long.class),
                any(String.class), any(String.class), any(String.class), any(Boolean.class)))
                .thenThrow(new RuntimeException("generation failed"));

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("uploadId", 5);
        requestBody.put("useAI", true);

        ResponseEntity<?> response = summaryController.generateSummary(request, requestBody);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        Map<?, ?> body = (Map<?, ?>) response.getBody();
        assertTrue(body.get("error").toString().contains("generation failed"));
        verifyNoInteractions(aiConversationLogService);
    }
}
