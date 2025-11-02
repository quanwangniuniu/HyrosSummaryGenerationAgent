package com.adsummarybeast.adsummarybeast.controller;

import com.adsummarybeast.adsummarybeast.model.AppUser;
import com.adsummarybeast.adsummarybeast.model.Organization;
import com.adsummarybeast.adsummarybeast.model.ReportUpload;
import com.adsummarybeast.adsummarybeast.repository.ReportUploadRepository;
import com.adsummarybeast.adsummarybeast.service.JwtService;
import com.adsummarybeast.adsummarybeast.service.PdfGenerationService;
import com.adsummarybeast.adsummarybeast.service.UserService;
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

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PdfReportControllerTest {

    @Mock
    private PdfGenerationService pdfGenerationService;

    @Mock
    private ReportUploadRepository reportUploadRepository;

    @Mock
    private JwtService jwtService;

    @Mock
    private UserService userService;

    @InjectMocks
    private PdfReportController pdfReportController;

    private HttpServletRequest request;
    private Cookie[] cookies;

    private AppUser buildUser(long userId, long orgId) {
        AppUser user = new AppUser();
        user.setUserId(userId);
        Organization org = new Organization();
        org.setId(orgId);
        user.setOrganization(org);
        return user;
    }

    private ReportUpload buildCsvUpload(long uploadId, long orgId, byte[] data) {
        ReportUpload upload = new ReportUpload();
        upload.setUploadId(uploadId);
        upload.setOrganizationId(orgId);
        upload.setOwnerUserId(10L);
        upload.setMimeType("text/csv");
        upload.setFileData(data);
        upload.setReportingStart(LocalDate.now());
        upload.setReportingEnd(LocalDate.now());
        return upload;
    }

    @BeforeEach
    void setUp() {
        pdfReportController = new PdfReportController(pdfGenerationService, reportUploadRepository, jwtService, userService);

        request = mock(HttpServletRequest.class);
        cookies = new Cookie[]{new Cookie("jwt", "token")};
        lenient().when(request.getCookies()).thenReturn(cookies);
        lenient().when(jwtService.extractEmail("token")).thenReturn("alice@example.com");
        lenient().when(userService.getUser("alice@example.com")).thenReturn(buildUser(10L, 3L));

        ReportUpload upload = buildCsvUpload(5L, 3L, "A,B\n1,2\n".getBytes());
        lenient().when(reportUploadRepository.findById(5L)).thenReturn(Optional.of(upload));
    }

    @Test
    void generatePdfSuccessReturnsPdfWithHeaders() {
        when(pdfGenerationService.generatePdfReportFromBytes(any(byte[].class), any(Long.class), any(String.class), any(String.class)))
                .thenReturn(new byte[]{1, 2, 3, 4});

        Map<String, Object> body = new HashMap<>();
        body.put("uploadId", 5);
        body.put("reportName", "Q4 Report");
        body.put("reportType", "detailed");

        ResponseEntity<?> response = pdfReportController.generateAndDownloadPdf(request, body);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertArrayEquals(new byte[]{1, 2, 3, 4}, (byte[]) response.getBody());

        HttpHeaders headers = response.getHeaders();
        assertEquals(MediaType.APPLICATION_PDF, headers.getContentType());
        assertEquals(4L, headers.getContentLength());
        String cd = headers.getFirst(HttpHeaders.CONTENT_DISPOSITION);
        assertNotNull(cd);
        assertTrue(cd.contains("Q4_Report_5.pdf"));
    }

    @Test
    void returnsUnauthorizedWhenNoCookie() {
        HttpServletRequest noCookieRequest = mock(HttpServletRequest.class);
        when(noCookieRequest.getCookies()).thenReturn(null);

        Map<String, Object> body = new HashMap<>();
        body.put("uploadId", 5);

        ResponseEntity<?> response = pdfReportController.generateAndDownloadPdf(noCookieRequest, body);
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        Map<?, ?> err = (Map<?, ?>) response.getBody();
        assertTrue(err.get("error").toString().contains("Not logged in"));
    }

    @Test
    void returnsUnauthorizedWhenJwtInvalid() {
        when(jwtService.extractEmail("token")).thenThrow(new RuntimeException("bad token"));

        Map<String, Object> body = new HashMap<>();
        body.put("uploadId", 5);

        ResponseEntity<?> response = pdfReportController.generateAndDownloadPdf(request, body);
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    }

    @Test
    void returnsForbiddenWhenDifferentOrg() {
        ReportUpload other = buildCsvUpload(99L, 999L, "A,B\n1,2\n".getBytes());
        when(reportUploadRepository.findById(99L)).thenReturn(Optional.of(other));

        Map<String, Object> body = new HashMap<>();
        body.put("uploadId", 99);

        ResponseEntity<?> response = pdfReportController.generateAndDownloadPdf(request, body);
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    }

    @Test
    void returnsBadRequestWhenNonCsv() {
        ReportUpload upload = buildCsvUpload(6L, 3L, new byte[]{10});
        upload.setMimeType("application/json");
        when(reportUploadRepository.findById(6L)).thenReturn(Optional.of(upload));

        Map<String, Object> body = new HashMap<>();
        body.put("uploadId", 6);

        ResponseEntity<?> response = pdfReportController.generateAndDownloadPdf(request, body);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void returnsNotFoundWhenUploadMissing() {
        when(reportUploadRepository.findById(42L)).thenReturn(Optional.empty());

        Map<String, Object> body = new HashMap<>();
        body.put("uploadId", 42);

        ResponseEntity<?> response = pdfReportController.generateAndDownloadPdf(request, body);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void returnsBadRequestOnInvalidUploadId() {
        Map<String, Object> body = new HashMap<>();
        body.put("uploadId", "NaN");

        ResponseEntity<?> response = pdfReportController.generateAndDownloadPdf(request, body);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Map<?, ?> err = (Map<?, ?>) response.getBody();
        assertTrue(err.get("error").toString().contains("Invalid uploadId format"));
    }

    @Test
    void returnsInternalServerErrorWhenPdfEmpty() {
        when(pdfGenerationService.generatePdfReportFromBytes(any(byte[].class), any(Long.class), any(String.class), any(String.class)))
                .thenReturn(new byte[]{});

        Map<String, Object> body = new HashMap<>();
        body.put("uploadId", 5);

        ResponseEntity<?> response = pdfReportController.generateAndDownloadPdf(request, body);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }
}

