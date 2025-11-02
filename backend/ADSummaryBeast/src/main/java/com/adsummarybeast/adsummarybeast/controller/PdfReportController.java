package com.adsummarybeast.adsummarybeast.controller;

import com.adsummarybeast.adsummarybeast.model.ReportUpload;
import com.adsummarybeast.adsummarybeast.model.AppUser;
import com.adsummarybeast.adsummarybeast.repository.ReportUploadRepository;
import com.adsummarybeast.adsummarybeast.repository.ShareLinkRepository;
import com.adsummarybeast.adsummarybeast.service.PdfGenerationService;
import com.adsummarybeast.adsummarybeast.service.JwtService;
import com.adsummarybeast.adsummarybeast.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.Cookie;
import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/api/pdf")
public class PdfReportController {

    private final PdfGenerationService pdfService;
    private final ReportUploadRepository reportUploadRepo;
    private final JwtService jwtService;
    private final UserService userService;

    public PdfReportController(
            PdfGenerationService pdfService,
            ReportUploadRepository reportUploadRepo,
            JwtService jwtService,
            UserService userService
    ) {
        this.pdfService = pdfService;
        this.reportUploadRepo = reportUploadRepo;
        this.jwtService = jwtService;
        this.userService = userService;
    }
    @PostMapping("/generate")
    public ResponseEntity<?> generateAndDownloadPdf(
            HttpServletRequest request,
            @RequestBody Map<String, Object> requestBody
    ) {
        try {
            String email = extractEmailFromCookie(request);
            if (email == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(createErrorResponse("Not logged in"));
            }

            AppUser user = userService.getUser(email);
            Long orgId = user.getOrganization().getId();

            Long uploadId = Long.valueOf(requestBody.get("uploadId").toString());
            String reportName = requestBody.getOrDefault("reportName", "Marketing_Report").toString();
            String reportType = requestBody.getOrDefault("reportType", "detailed").toString();

            ReportUpload reportUpload = reportUploadRepo.findById(uploadId)
                    .orElseThrow(() -> new RuntimeException("Report upload not found with id: " + uploadId));

            if (!reportUpload.getOrganizationId().equals(orgId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(createErrorResponse("Access denied to this report"));
            }

            if (!"text/csv".equals(reportUpload.getMimeType())) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(createErrorResponse("Only CSV files are supported"));
            }

            System.out.println("Generating PDF for uploadId: " + uploadId + ", reportName: " + reportName);
            byte[] pdfBytes = pdfService.generatePdfReportFromBytes(
                    reportUpload.getFileData(),  // CSV 字节数据
                    uploadId,
                    reportName,
                    reportType
            );

            if (pdfBytes == null || pdfBytes.length == 0) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body(createErrorResponse("Failed to generate PDF - empty result"));
            }

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment",
                    sanitizeFilename(reportName) + "_" + uploadId + ".pdf");
            headers.setContentLength(pdfBytes.length);

            System.out.println("PDF generated successfully, size: " + pdfBytes.length + " bytes");

            return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);

        } catch (NumberFormatException e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(createErrorResponse("Invalid uploadId format"));
        } catch (RuntimeException e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(createErrorResponse(e.getMessage()));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to generate PDF: " + e.getMessage()));
        }
    }


    private String extractEmailFromCookie(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return null;
        }

        for (Cookie cookie : cookies) {
            if ("jwt".equals(cookie.getName()) && cookie.getValue() != null) {
                try {
                    return jwtService.extractEmail(cookie.getValue());
                } catch (Exception e) {
                    System.err.println("Failed to extract email from JWT: " + e.getMessage());
                    return null;
                }
            }
        }

        return null;
    }

    private Map<String, Object> createErrorResponse(String message) {
        Map<String, Object> error = new HashMap<>();
        error.put("error", message);
        error.put("timestamp", java.time.LocalDateTime.now().toString());
        return error;
    }


    private String sanitizeFilename(String filename) {
        return filename.replaceAll("[^a-zA-Z0-9_\\-]", "_");
    }
}


