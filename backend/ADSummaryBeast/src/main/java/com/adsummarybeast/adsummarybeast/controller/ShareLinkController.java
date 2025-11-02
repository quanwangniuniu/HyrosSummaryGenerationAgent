package com.adsummarybeast.adsummarybeast.controller;

import com.adsummarybeast.adsummarybeast.model.ReportUpload;
import com.adsummarybeast.adsummarybeast.model.ShareLink;
import com.adsummarybeast.adsummarybeast.model.Summary;
import com.adsummarybeast.adsummarybeast.repository.ReportUploadRepository;
import com.adsummarybeast.adsummarybeast.repository.SummaryReportLinkRepository;
import com.adsummarybeast.adsummarybeast.repository.SummaryRepository;
import com.adsummarybeast.adsummarybeast.service.PdfGenerationService;
import com.adsummarybeast.adsummarybeast.service.ShareLinkService;
import com.adsummarybeast.adsummarybeast.service.SummaryGenerationService;

import com.adsummarybeast.adsummarybeast.model.AppUser;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

// import java.net.http.HttpHeaders;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/share-links")
public class ShareLinkController {

    private final ShareLinkService shareLinkService;
    private final SummaryRepository summaryRepo;
    private final SummaryGenerationService summaryGenerationService;
    private final ReportUploadRepository reportUploadRepo;


    @Value("${app.public-base-url:http://localhost:3000}")
    private String publicBaseUrl;

    public ShareLinkController(
        ShareLinkService shareLinkService,
        SummaryRepository summaryRepo,
        SummaryGenerationService summaryGenerationService,
        ReportUploadRepository reportUploadRepo
) {
    this.shareLinkService = shareLinkService;
    this.summaryRepo = summaryRepo;
    this.summaryGenerationService = summaryGenerationService;
    this.reportUploadRepo = reportUploadRepo;
}

    @Autowired
    private PdfGenerationService pdfGenerationService;

    // --------------------------------
    // 🔹 1. Admin / Internal CRUD
    // --------------------------------

    @GetMapping
    public ResponseEntity<List<ShareLink>> getAll() {
        return ResponseEntity.ok(shareLinkService.getAllShareLinks());
    }

    @GetMapping("/summary/{summaryId}")
    public ResponseEntity<List<ShareLink>> getBySummaryId(@PathVariable Long summaryId) {
        List<ShareLink> links = shareLinkService.getShareLinksForSummary(summaryId);
        return ResponseEntity.ok(links);
    }

    @PutMapping("/{id}/revoke")
    public ResponseEntity<?> revoke(@PathVariable Long id) {
        boolean revoked = shareLinkService.revokeShareLinkById(id);
        if (!revoked) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Share link not found");
        }
        return ResponseEntity.ok("Share link revoked");
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        boolean deleted = shareLinkService.deleteShareLink(id);
        if (!deleted) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Share link not found");
        }
        return ResponseEntity.noContent().build();
    }

    // --------------------------------
    // 🔸 2. Create new share link
    // --------------------------------

    @PostMapping("/generate/{summaryId}")
    public ResponseEntity<?> createShareLink(
            @PathVariable Long summaryId,
            @RequestParam(defaultValue = "24") int hoursValid) {

        ShareLink link = shareLinkService.createShareLink(summaryId, hoursValid);
        String publicUrl = System.getenv("BACKEND_PUBLIC_NGROK_URL");
        System.out.println("*************************");
        System.out.println(publicUrl);
        System.out.println("*************************");

        String shareUrl = String.format("%s/share/%s", publicUrl, link.getToken());
        Map<String, Object> response = new HashMap<>();
        response.put("url", shareUrl);
        response.put("summaryId", summaryId);
        // response.put("expiresAt":)
        return ResponseEntity.ok(response);
    }

    // --------------------------------
    // 🔸 3. Public access by token
    // --------------------------------

    @GetMapping("/token/{token}")
    public ResponseEntity<?> getByToken(@PathVariable String token) {
        Optional<ShareLink> optionalLink = shareLinkService.validateAndGetShareLink(token);

        if (!optionalLink.isPresent()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Invalid or expired token");
        }

        ShareLink link = optionalLink.get();

        if (link.isRevoked()) {
            return ResponseEntity.status(HttpStatus.GONE).body("This link has been revoked");
        }

        if (link.getExpiresAt() != null && Instant.now().isAfter(link.getExpiresAt())) {
            return ResponseEntity.status(HttpStatus.GONE).body("This link has expired");
        }

        // Only send summaryId and some metadata, not the full summary
        Map<String, Object> response = new HashMap<>();
        response.put("summaryId", link.getSummaryId());
        response.put("expiresAt", link.getExpiresAt());
        response.put("revoked", link.isRevoked());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/download/{token}")
    public ResponseEntity<?> downloadSharedSummary(@PathVariable String token) {
        try {
        // 1️⃣ Validate the share link token
            Optional<ShareLink> optionalLink = shareLinkService.validateAndGetShareLink(token);

            if (!optionalLink.isPresent()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Invalid or expired link");
            }

            ShareLink link = optionalLink.get();

            if (link.isRevoked()) {
                return ResponseEntity.status(HttpStatus.GONE).body("This link has been revoked");
            }

            if (link.getExpiresAt() != null && Instant.now().isAfter(link.getExpiresAt())) {
                return ResponseEntity.status(HttpStatus.GONE).body("This link has expired");
            }

            // 2️⃣ Fetch the Summary
            Summary summary = summaryRepo.findById(link.getSummaryId())
                    .orElseThrow(() -> new RuntimeException("Summary not found"));

            if (!"COMPLETED".equals(summary.getStatus())) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Summary is not ready for download");
            }

        // 3️⃣ Find the original report data
            ReportUpload reportUpload = reportUploadRepo.findByOrganizationId(summary.getOrganizationId())
                    .stream().findFirst()
                    .orElseThrow(() -> new RuntimeException("Original report data not found"));

        // 4️⃣ Generate PDF
            byte[] pdfBytes = pdfGenerationService.generatePdfReportFromBytes(
                    reportUpload.getFileData(),
                    summary.getUploadId(),
                    summary.getName(),
                    "detailed"
            );
            if (pdfBytes == null) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body("Failed to generate PDF");
            }

        // 5️⃣ Return PDF response
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            String summaryIdStr = summary.getSummaryId().toString();
            headers.setContentDispositionFormData("attachment", "summary_report_" + summaryIdStr + ".pdf");

            headers.setContentLength(pdfBytes.length);

            return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);

        } 

        catch (Exception e) {
            e.printStackTrace();
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Failed to download summary: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }



    



}
