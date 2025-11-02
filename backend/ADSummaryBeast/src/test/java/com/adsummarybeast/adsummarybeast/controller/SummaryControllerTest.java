package com.adsummarybeast.adsummarybeast.controller;

import com.adsummarybeast.adsummarybeast.model.AppUser;
import com.adsummarybeast.adsummarybeast.model.Organization;
import com.adsummarybeast.adsummarybeast.model.ReportUpload;
import com.adsummarybeast.adsummarybeast.model.ShareLink;
import com.adsummarybeast.adsummarybeast.model.Summary;
import com.adsummarybeast.adsummarybeast.repository.ReportUploadRepository;
import com.adsummarybeast.adsummarybeast.repository.SummaryRepository;
import com.adsummarybeast.adsummarybeast.service.AIConversationLogService;
import com.adsummarybeast.adsummarybeast.service.DifyService;
import com.adsummarybeast.adsummarybeast.service.JwtService;
import com.adsummarybeast.adsummarybeast.service.ShareLinkService;
import com.adsummarybeast.adsummarybeast.service.SummaryGenerationResult;
import com.adsummarybeast.adsummarybeast.service.SummaryGenerationService;
import com.adsummarybeast.adsummarybeast.service.ai.AiEnhancementStatus;
import com.adsummarybeast.adsummarybeast.service.ai.AiEnhancementUsage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class SummaryControllerTest {

    @Mock private SummaryRepository summaryRepository;
    @Mock private ReportUploadRepository reportUploadRepository;
    @Mock private SummaryGenerationService summaryGenerationService;
    @Mock private AIConversationLogService aiConversationLogService;
    @Mock private JwtService jwtService;
    @Mock private com.adsummarybeast.adsummarybeast.service.UserService userService;
    @Mock private ShareLinkService shareLinkService;

    @InjectMocks
    private SummaryController controller;

    private HttpServletRequest request;

    private AppUser buildUser(long userId, long orgId) {
        AppUser user = new AppUser();
        user.setUserId(userId);
        Organization org = new Organization();
        org.setId(orgId);
        user.setOrganization(org);
        return user;
    }

    private HttpServletRequest buildRequest(String token) {
        HttpServletRequest req = mock(HttpServletRequest.class);
        lenient().when(req.getCookies()).thenReturn(new Cookie[]{new Cookie("jwt", token)});
        return req;
    }

    @BeforeEach
    void setup() {
        controller = new SummaryController(
                summaryRepository,
                reportUploadRepository,
                summaryGenerationService,
                aiConversationLogService,
                jwtService,
                userService,
                shareLinkService
        );

        request = buildRequest("token");
        lenient().when(jwtService.extractEmail("token")).thenReturn("alice@example.com");
        lenient().when(userService.getUser("alice@example.com")).thenReturn(buildUser(10L, 3L));
    }

    @Test
    void getAllReturnsRepositoryList() {
        when(summaryRepository.findAll()).thenReturn(Collections.singletonList(new Summary()));
        assertEquals(1, controller.getAll().size());
        verify(summaryRepository).findAll();
    }

    @Test
    void getByIdThrowsWhenMissing() {
        when(summaryRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> controller.getById(1L));
    }

    @Test
    void createAndUpdateAndDelete() {
        Summary s = new Summary();
        s.setSummaryId(5L);
        when(summaryRepository.save(any(Summary.class)))
                .thenReturn(s) // for create
                .thenAnswer(invocation -> invocation.getArgument(0)); // for update returns mutated entity
        Summary created = controller.create(new Summary());
        assertEquals(5L, created.getSummaryId());

        Summary existing = new Summary();
        existing.setSummaryId(7L);
        when(summaryRepository.findById(7L)).thenReturn(Optional.of(existing));
        Summary patch = new Summary();
        patch.setTitle("t");
        patch.setContent("c");
        patch.setUpdatedAt(java.time.LocalDateTime.now());
        Summary updated = controller.update(7L, patch);
        assertEquals("t", updated.getTitle());

        when(summaryRepository.existsById(9L)).thenReturn(true);
        controller.delete(9L);
        verify(summaryRepository).deleteById(9L);

        when(summaryRepository.existsById(10L)).thenReturn(false);
        assertThrows(RuntimeException.class, () -> controller.delete(10L));
    }

    @Test
    void getUserSummariesUnauthorizedWhenNoCookie() {
        HttpServletRequest noCookie = mock(HttpServletRequest.class);
        when(noCookie.getCookies()).thenReturn(null);
        assertEquals(HttpStatus.UNAUTHORIZED, controller.getUserSummaries(noCookie).getStatusCode());
    }

    @Test
    void getUserSummariesFiltersByOrg() {
        Summary s1 = new Summary(); s1.setOrganizationId(3L);
        Summary s2 = new Summary(); s2.setOrganizationId(99L);
        when(summaryRepository.findAll()).thenReturn(Arrays.asList(s1, s2));
        ResponseEntity<?> resp = controller.getUserSummaries(request);
        assertEquals(HttpStatus.OK, resp.getStatusCode());
        List<?> list = (List<?>) resp.getBody();
        assertEquals(1, list.size());
    }

    @Test
    void testDifyConnectionOkAndError() {
        DifyService dify = mock(DifyService.class);
        when(summaryGenerationService.getDifyService()).thenReturn(dify);
        when(dify.testConnectionAndDiagnose()).thenReturn(Collections.singletonMap("status", "ok"));
        assertEquals(HttpStatus.OK, controller.testDifyConnection(request).getStatusCode());

        when(dify.testConnectionAndDiagnose()).thenThrow(new RuntimeException("boom"));
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, controller.testDifyConnection(request).getStatusCode());
    }

    @Test
    void getSummaryPublicScenarios() {
        when(shareLinkService.validateAndGetShareLink("bad")).thenReturn(Optional.empty());
        assertEquals(HttpStatus.NOT_FOUND, controller.getSummaryPublic("bad").getStatusCode());

        ShareLink revoked = new ShareLink(); revoked.setSummaryId(1L); revoked.setRevoked(true);
        when(shareLinkService.validateAndGetShareLink("rev")).thenReturn(Optional.of(revoked));
        assertEquals(HttpStatus.GONE, controller.getSummaryPublic("rev").getStatusCode());

        ShareLink expired = new ShareLink(); expired.setSummaryId(1L); expired.setExpiresAt(java.time.Instant.now().minusSeconds(5));
        when(shareLinkService.validateAndGetShareLink("exp")).thenReturn(Optional.of(expired));
        assertEquals(HttpStatus.GONE, controller.getSummaryPublic("exp").getStatusCode());

        ShareLink ok = new ShareLink(); ok.setSummaryId(77L);
        when(shareLinkService.validateAndGetShareLink("ok")).thenReturn(Optional.of(ok));
        Summary s = new Summary(); s.setSummaryId(77L); s.setStatus("COMPLETED");
        when(summaryRepository.findById(77L)).thenReturn(Optional.of(s));
        assertEquals(HttpStatus.OK, controller.getSummaryPublic("ok").getStatusCode());
    }

    @Test
    void downloadSummarySuccess() {
        Summary sum = new Summary();
        sum.setSummaryId(55L);
        sum.setOrganizationId(3L);
        sum.setStatus("COMPLETED");
        when(summaryRepository.findById(55L)).thenReturn(Optional.of(sum));

        ReportUpload upload = new ReportUpload();
        upload.setOrganizationId(3L);
        upload.setFileData("A,B\n1,2\n".getBytes());
        when(reportUploadRepository.findByOrganizationId(3L)).thenReturn(Collections.singletonList(upload));

        when(summaryGenerationService.buildAiInsightsTextFromJson(null)).thenReturn(null);
        when(summaryGenerationService.generateReportFromBytes(upload.getFileData(), null)).thenReturn(new byte[]{1,2,3});

        ResponseEntity<?> resp = controller.downloadSummary(55L, request);
        assertEquals(HttpStatus.OK, resp.getStatusCode());
        assertArrayEquals(new byte[]{1,2,3}, (byte[]) resp.getBody());
        HttpHeaders headers = resp.getHeaders();
        assertEquals(MediaType.APPLICATION_PDF, headers.getContentType());
        assertEquals(3L, headers.getContentLength());
    }

    @Test
    void getSummaryDataSuccess() {
        Summary sum = new Summary();
        sum.setSummaryId(60L);
        sum.setOrganizationId(3L);
        sum.setStatus("COMPLETED");
        when(summaryRepository.findById(60L)).thenReturn(Optional.of(sum));

        ResponseEntity<?> resp = controller.getSummaryData(60L, request);
        assertEquals(HttpStatus.OK, resp.getStatusCode());
        Map<?, ?> body = (Map<?, ?>) resp.getBody();
        assertTrue(body.containsKey("summary"));
    }
}
