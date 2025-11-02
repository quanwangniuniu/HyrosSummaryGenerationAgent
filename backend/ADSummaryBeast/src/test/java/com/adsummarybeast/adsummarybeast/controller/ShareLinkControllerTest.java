package com.adsummarybeast.adsummarybeast.controller;

import com.adsummarybeast.adsummarybeast.model.ReportUpload;
import com.adsummarybeast.adsummarybeast.model.ShareLink;
import com.adsummarybeast.adsummarybeast.model.Summary;
import com.adsummarybeast.adsummarybeast.repository.ReportUploadRepository;
import com.adsummarybeast.adsummarybeast.repository.SummaryRepository;
import com.adsummarybeast.adsummarybeast.service.PdfGenerationService;
import com.adsummarybeast.adsummarybeast.service.ShareLinkService;
import com.adsummarybeast.adsummarybeast.service.SummaryGenerationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.time.Instant;
import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ShareLinkControllerTest {

    @Mock
    private ShareLinkService shareLinkService;

    @Mock
    private SummaryRepository summaryRepository;

    @Mock
    private SummaryGenerationService summaryGenerationService;

    @Mock
    private ReportUploadRepository reportUploadRepository;

    @Mock
    private PdfGenerationService pdfGenerationService;

    @InjectMocks
    private ShareLinkController controller;

    private ShareLink buildLink(long summaryId, String token, boolean revoked, Instant expiresAt) {
        ShareLink l = new ShareLink();
        l.setSummaryId(summaryId);
        l.setToken(token);
        l.setRevoked(revoked);
        l.setExpiresAt(expiresAt);
        return l;
    }

    private Summary buildSummary(long id, long orgId, String status, long uploadId, String name) {
        Summary s = new Summary();
        s.setSummaryId(id);
        s.setOrganizationId(orgId);
        s.setStatus(status);
        s.setUploadId(uploadId);
        s.setName(name);
        return s;
    }

    private ReportUpload buildUpload(long orgId, byte[] data) {
        ReportUpload u = new ReportUpload();
        u.setOrganizationId(orgId);
        u.setMimeType("text/csv");
        u.setFileData(data);
        u.setReportingStart(LocalDate.now());
        u.setReportingEnd(LocalDate.now());
        return u;
    }

    @BeforeEach
    void setUp() throws Exception {
        // 确保 @Autowired 字段也注入到被测控制器
        java.lang.reflect.Field f = ShareLinkController.class.getDeclaredField("pdfGenerationService");
        f.setAccessible(true);
        f.set(controller, pdfGenerationService);
    }

    @Test
    void createShareLinkReturnsUrlAndSummaryId() {
        ShareLink link = buildLink(7L, "abc123", false, Instant.now().plusSeconds(3600));
        when(shareLinkService.createShareLink(7L, 24)).thenReturn(link);

        ResponseEntity<?> resp = controller.createShareLink(7L, 24);
        assertEquals(HttpStatus.OK, resp.getStatusCode());
        Map<?, ?> body = (Map<?, ?>) resp.getBody();
        assertEquals(7L, body.get("summaryId"));
        String url = body.get("url").toString();
        assertTrue(url.contains("/share/abc123"));
    }

    @Test
    void getByTokenReturnsMetadataWhenValid() {
        ShareLink link = buildLink(5L, "tok", false, Instant.now().plusSeconds(600));
        when(shareLinkService.validateAndGetShareLink("tok")).thenReturn(Optional.of(link));

        ResponseEntity<?> resp = controller.getByToken("tok");
        assertEquals(HttpStatus.OK, resp.getStatusCode());
        Map<?, ?> body = (Map<?, ?>) resp.getBody();
        assertEquals(5L, body.get("summaryId"));
        assertEquals(false, body.get("revoked"));
        assertNotNull(body.get("expiresAt"));
    }

    @Test
    void getByTokenReturnsNotFoundWhenInvalid() {
        when(shareLinkService.validateAndGetShareLink("bad")).thenReturn(Optional.empty());
        ResponseEntity<?> resp = controller.getByToken("bad");
        assertEquals(HttpStatus.NOT_FOUND, resp.getStatusCode());
        assertEquals("Invalid or expired token", resp.getBody());
    }

    @Test
    void getByTokenReturnsGoneWhenRevoked() {
        ShareLink link = buildLink(8L, "rev", true, Instant.now().plusSeconds(1000));
        when(shareLinkService.validateAndGetShareLink("rev")).thenReturn(Optional.of(link));
        ResponseEntity<?> resp = controller.getByToken("rev");
        assertEquals(HttpStatus.GONE, resp.getStatusCode());
    }

    @Test
    void getByTokenReturnsGoneWhenExpired() {
        ShareLink link = buildLink(8L, "exp", false, Instant.now().minusSeconds(10));
        when(shareLinkService.validateAndGetShareLink("exp")).thenReturn(Optional.of(link));
        ResponseEntity<?> resp = controller.getByToken("exp");
        assertEquals(HttpStatus.GONE, resp.getStatusCode());
    }

    @Test
    void revokeShareLinkReturnsOkOrNotFound() {
        when(shareLinkService.revokeShareLinkById(1L)).thenReturn(true);
        when(shareLinkService.revokeShareLinkById(2L)).thenReturn(false);

        assertEquals(HttpStatus.OK, controller.revoke(1L).getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND, controller.revoke(2L).getStatusCode());
    }

    @Test
    void deleteShareLinkReturnsNoContentOrNotFound() {
        when(shareLinkService.deleteShareLink(1L)).thenReturn(true);
        when(shareLinkService.deleteShareLink(2L)).thenReturn(false);

        assertEquals(HttpStatus.NO_CONTENT, controller.delete(1L).getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND, controller.delete(2L).getStatusCode());
    }

    @Test
    void downloadSharedSummarySuccessReturnsPdf() {
        ShareLink link = buildLink(11L, "ok", false, Instant.now().plusSeconds(600));
        when(shareLinkService.validateAndGetShareLink("ok")).thenReturn(Optional.of(link));

        Summary s = buildSummary(11L, 3L, "COMPLETED", 77L, "Exec Report");
        when(summaryRepository.findById(11L)).thenReturn(Optional.of(s));

        ReportUpload upload = buildUpload(3L, "A,B\n1,2\n".getBytes());
        when(reportUploadRepository.findByOrganizationId(3L)).thenReturn(Collections.singletonList(upload));

        when(pdfGenerationService.generatePdfReportFromBytes(any(byte[].class), eq(77L), eq("Exec Report"), eq("detailed")))
                .thenReturn(new byte[]{9, 8, 7});

        ResponseEntity<?> resp = controller.downloadSharedSummary("ok");
        assertEquals(HttpStatus.OK, resp.getStatusCode());
        assertArrayEquals(new byte[]{9, 8, 7}, (byte[]) resp.getBody());
        HttpHeaders headers = resp.getHeaders();
        assertEquals(MediaType.APPLICATION_PDF, headers.getContentType());
        assertTrue(Objects.requireNonNull(headers.getFirst(HttpHeaders.CONTENT_DISPOSITION)).contains("summary_report_11.pdf"));
        assertEquals(3L, headers.getContentLength());
    }

    @Test
    void downloadSharedSummaryReturnsNotFoundWhenTokenInvalid() {
        when(shareLinkService.validateAndGetShareLink("bad")).thenReturn(Optional.empty());
        ResponseEntity<?> resp = controller.downloadSharedSummary("bad");
        assertEquals(HttpStatus.NOT_FOUND, resp.getStatusCode());
    }

    @Test
    void downloadSharedSummaryReturnsGoneWhenRevokedOrExpired() {
        ShareLink revoked = buildLink(1L, "rev", true, Instant.now().plusSeconds(1000));
        when(shareLinkService.validateAndGetShareLink("rev")).thenReturn(Optional.of(revoked));
        assertEquals(HttpStatus.GONE, controller.downloadSharedSummary("rev").getStatusCode());

        ShareLink expired = buildLink(1L, "exp", false, Instant.now().minusSeconds(10));
        when(shareLinkService.validateAndGetShareLink("exp")).thenReturn(Optional.of(expired));
        assertEquals(HttpStatus.GONE, controller.downloadSharedSummary("exp").getStatusCode());
    }

    @Test
    void downloadSharedSummaryReturnsBadRequestWhenSummaryNotReady() {
        ShareLink link = buildLink(12L, "p", false, Instant.now().plusSeconds(1000));
        when(shareLinkService.validateAndGetShareLink("p")).thenReturn(Optional.of(link));

        Summary s = buildSummary(12L, 3L, "PENDING", 77L, "Name");
        when(summaryRepository.findById(12L)).thenReturn(Optional.of(s));

        ResponseEntity<?> resp = controller.downloadSharedSummary("p");
        assertEquals(HttpStatus.BAD_REQUEST, resp.getStatusCode());
    }

    @Test
    void downloadSharedSummaryReturns500WhenSummaryMissingOrUploadMissingOrPdfNull() {
        ShareLink link = buildLink(13L, "s1", false, Instant.now().plusSeconds(1000));
        lenient().when(shareLinkService.validateAndGetShareLink("s1")).thenReturn(Optional.of(link));
        lenient().when(summaryRepository.findById(13L)).thenReturn(Optional.empty());
        ResponseEntity<?> r1 = controller.downloadSharedSummary("s1");
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, r1.getStatusCode());

        ShareLink link2 = buildLink(14L, "s2", false, Instant.now().plusSeconds(1000));
        lenient().when(shareLinkService.validateAndGetShareLink("s2")).thenReturn(Optional.of(link2));
        Summary s2 = buildSummary(14L, 4L, "COMPLETED", 88L, "N");
        lenient().when(summaryRepository.findById(14L)).thenReturn(Optional.of(s2));
        lenient().when(reportUploadRepository.findByOrganizationId(4L)).thenReturn(Collections.emptyList());
        ResponseEntity<?> r2 = controller.downloadSharedSummary("s2");
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, r2.getStatusCode());

        ShareLink link3 = buildLink(15L, "s3", false, Instant.now().plusSeconds(1000));
        lenient().when(shareLinkService.validateAndGetShareLink("s3")).thenReturn(Optional.of(link3));
        Summary s3 = buildSummary(15L, 5L, "COMPLETED", 99L, "N");
        lenient().when(summaryRepository.findById(15L)).thenReturn(Optional.of(s3));
        lenient().when(reportUploadRepository.findByOrganizationId(5L)).thenReturn(Collections.singletonList(buildUpload(5L, new byte[]{1})));
        lenient().when(pdfGenerationService.generatePdfReportFromBytes(any(byte[].class), eq(99L), eq("N"), eq("detailed"))).thenReturn(null);
        ResponseEntity<?> r3 = controller.downloadSharedSummary("s3");
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, r3.getStatusCode());
    }
}
