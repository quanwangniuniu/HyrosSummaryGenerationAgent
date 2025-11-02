package com.adsummarybeast.adsummarybeast.controller;

import com.adsummarybeast.adsummarybeast.model.AppUser;
import com.adsummarybeast.adsummarybeast.model.Organization;
import com.adsummarybeast.adsummarybeast.model.ReportUpload;
import com.adsummarybeast.adsummarybeast.repository.ReportUploadRepository;
import com.adsummarybeast.adsummarybeast.service.JwtService;
import com.adsummarybeast.adsummarybeast.service.ReportUploadService;
import com.adsummarybeast.adsummarybeast.service.SummaryGenerationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReportControllerTest {

    @Mock
    private ReportUploadService reportUploadService;

    @Mock
    private SummaryGenerationService summaryGenerationService;

    @Mock
    private ReportUploadRepository reportUploadRepository;

    @Mock
    private JwtService jwtService;

    @Mock
    private com.adsummarybeast.adsummarybeast.service.UserService userService;

    @InjectMocks
    private ReportController controller;

    @org.junit.jupiter.api.BeforeEach
    void init() throws Exception {
        java.lang.reflect.Field f1 = ReportController.class.getDeclaredField("reportUploadRepository");
        f1.setAccessible(true);
        f1.set(controller, reportUploadRepository);

        java.lang.reflect.Field f2 = ReportController.class.getDeclaredField("reportUploadService");
        f2.setAccessible(true);
        f2.set(controller, reportUploadService);

        java.lang.reflect.Field f3 = ReportController.class.getDeclaredField("summaryGenerationService");
        f3.setAccessible(true);
        f3.set(controller, summaryGenerationService);
    }

    private AppUser buildUser(long userId, long orgId) {
        AppUser user = new AppUser();
        user.setUserId(userId);
        Organization org = new Organization();
        org.setId(orgId);
        user.setOrganization(org);
        return user;
    }

    private ReportUpload buildUpload(long uploadId, long orgId, byte[] data) {
        ReportUpload upload = new ReportUpload();
        upload.setUploadId(uploadId);
        upload.setOrganizationId(orgId);
        upload.setOwnerUserId(10L);
        upload.setMimeType("text/csv");
        upload.setFileData(data);
        upload.setReportingStart(LocalDate.now());
        upload.setReportingEnd(LocalDate.now());
        upload.setFileName("report.csv");
        upload.setStatus("READY");
        upload.setRowsCount(2);
        return upload;
    }

    private HttpServletRequest buildRequestWithJwt(String token) {
        HttpServletRequest req = mock(HttpServletRequest.class);
        when(req.getCookies()).thenReturn(new Cookie[]{new Cookie("jwt", token)});
        return req;
    }

    @Test
    void uploadReportSuccess() throws Exception {
        HttpServletRequest request = buildRequestWithJwt("token");
        when(jwtService.extractEmail("token")).thenReturn("alice@example.com");
        when(userService.getUser("alice@example.com")).thenReturn(buildUser(10L, 3L));

        MockMultipartFile file = new MockMultipartFile("file", "report.csv", "text/csv",
                ("Name,Clicks,Cost,Total Revenue,Leads\n" +
                        "Campaign A,100,200.5,500,5\n").getBytes());

        ReportUpload saved = buildUpload(101L, 3L, file.getBytes());
        when(reportUploadService.uploadReport(eq(3L), eq(10L), any(), anyString(), anyString(), anyString(), anyString(), anyString(), anyBoolean(), anyBoolean()))
                .thenReturn(saved);

        ResponseEntity<?> resp = controller.uploadReport(request, file, "Quarterly", "Tech", "desc", "2024-01-01", "2024-01-31", true, false);
        assertEquals(HttpStatus.OK, resp.getStatusCode());
        Map<?, ?> body = (Map<?, ?>) resp.getBody();
        assertEquals("Upload successful", body.get("message"));
        assertEquals(101L, body.get("uploadId"));
    }

    @Test
    void uploadReportUnauthorizedWhenNoCookie() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getCookies()).thenReturn(null);
        MockMultipartFile file = new MockMultipartFile("file", "report.csv", "text/csv", new byte[]{1});

        ResponseEntity<?> resp = controller.uploadReport(request, file, "n", "i", "d", "s", "e", false, false);
        assertEquals(HttpStatus.UNAUTHORIZED, resp.getStatusCode());
        assertEquals("Not logged in", resp.getBody());
    }

    @Test
    void getReportsSuccessWithMetrics() {
        HttpServletRequest request = buildRequestWithJwt("token");
        when(jwtService.extractEmail("token")).thenReturn("alice@example.com");
        when(userService.getUser("alice@example.com")).thenReturn(buildUser(10L, 3L));

        String csv = String.join("\n",
                "Name,Clicks,Cost,Total Revenue,Leads",
                "Campaign A,100,200.5,500,5",
                "Campaign B,50,100,100,3");
        ReportUpload u = buildUpload(201L, 3L, csv.getBytes());
        when(reportUploadRepository.findByOrganizationId(3L)).thenReturn(Collections.singletonList(u));

        ResponseEntity<?> resp = controller.getReports(request);
        assertEquals(HttpStatus.OK, resp.getStatusCode());
        List<?> list = (List<?>) resp.getBody();
        assertEquals(1, list.size());
        Map<?, ?> item = (Map<?, ?>) list.get(0);
        Map<?, ?> metrics = (Map<?, ?>) item.get("metrics");

        assertEquals(600.0, (double) ((Number) metrics.get("totalRevenue")).doubleValue(), 1e-6);
        assertEquals(300.5, (double) ((Number) metrics.get("totalCost")).doubleValue(), 1e-6);
        assertEquals(150.0, (double) ((Number) metrics.get("totalClicks")).doubleValue(), 1e-6);
        assertEquals(8.0, (double) ((Number) metrics.get("totalLeads")).doubleValue(), 1e-6);
        assertEquals(2.0, (double) ((Number) metrics.get("campaignCount")).doubleValue(), 1e-6);
        // Derived metrics
        assertEquals(600.0 / 300.5, (double) ((Number) metrics.get("roas")).doubleValue(), 1e-6);
        assertEquals(300.5 / 150.0, (double) ((Number) metrics.get("cpc")).doubleValue(), 1e-6);
    }

    @Test
    void getReportsUnauthorizedWhenNoCookie() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getCookies()).thenReturn(null);
        ResponseEntity<?> resp = controller.getReports(request);
        assertEquals(HttpStatus.UNAUTHORIZED, resp.getStatusCode());
        assertEquals("Not logged in", resp.getBody());
    }

    @Test
    void getReportByIdSuccess() {
        HttpServletRequest request = buildRequestWithJwt("token");
        when(jwtService.extractEmail("token")).thenReturn("alice@example.com");
        when(userService.getUser("alice@example.com")).thenReturn(buildUser(10L, 3L));

        ReportUpload u = buildUpload(301L, 3L, new byte[]{1});
        when(reportUploadRepository.findById(301L)).thenReturn(Optional.of(u));

        ResponseEntity<?> resp = controller.getReport(request, 301L);
        assertEquals(HttpStatus.OK, resp.getStatusCode());
        ReportUpload body = (ReportUpload) resp.getBody();
        assertEquals(301L, body.getUploadId());
    }

    @Test
    void getReportByIdForbiddenWhenDifferentOrg() {
        HttpServletRequest request = buildRequestWithJwt("token");
        when(jwtService.extractEmail("token")).thenReturn("alice@example.com");
        when(userService.getUser("alice@example.com")).thenReturn(buildUser(10L, 3L));

        ReportUpload u = buildUpload(302L, 999L, new byte[]{1});
        when(reportUploadRepository.findById(302L)).thenReturn(Optional.of(u));

        ResponseEntity<?> resp = controller.getReport(request, 302L);
        assertEquals(HttpStatus.FORBIDDEN, resp.getStatusCode());
        assertEquals("Access denied", resp.getBody());
    }

    @Test
    void getReportByIdNotFound() {
        HttpServletRequest request = buildRequestWithJwt("token");
        when(jwtService.extractEmail("token")).thenReturn("alice@example.com");
        when(userService.getUser("alice@example.com")).thenReturn(buildUser(10L, 3L));

        when(reportUploadRepository.findById(404L)).thenReturn(Optional.empty());
        ResponseEntity<?> resp = controller.getReport(request, 404L);
        assertEquals(HttpStatus.NOT_FOUND, resp.getStatusCode());
        assertEquals("Report not found", resp.getBody());
    }

    @Test
    void getReportsHandlesCsvErrorWithDefaultMetrics() {
        HttpServletRequest request = buildRequestWithJwt("token");
        when(jwtService.extractEmail("token")).thenReturn("alice@example.com");
        when(userService.getUser("alice@example.com")).thenReturn(buildUser(10L, 3L));

        ReportUpload u = buildUpload(501L, 3L, null); // null causes parsing error -> default metrics
        when(reportUploadRepository.findByOrganizationId(3L)).thenReturn(Collections.singletonList(u));

        ResponseEntity<?> resp = controller.getReports(request);
        assertEquals(HttpStatus.OK, resp.getStatusCode());
        Map<?, ?> item = (Map<?, ?>) ((List<?>) resp.getBody()).get(0);
        Map<?, ?> metrics = (Map<?, ?>) item.get("metrics");
        assertEquals(0, ((Number) metrics.get("totalRevenue")).intValue());
        assertEquals(0, ((Number) metrics.get("totalCost")).intValue());
        assertEquals(0, ((Number) metrics.get("totalClicks")).intValue());
        assertEquals(0, ((Number) metrics.get("totalLeads")).intValue());
        assertEquals(0, ((Number) metrics.get("campaignCount")).intValue());
    }

    @Test
    void getReportUnauthorizedWhenNoCookie() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getCookies()).thenReturn(null);
        ResponseEntity<?> resp = controller.getReport(request, 1L);
        assertEquals(HttpStatus.UNAUTHORIZED, resp.getStatusCode());
        assertEquals("Not logged in", resp.getBody());
    }
}
