package com.adsummarybeast.adsummarybeast.controller;

import com.adsummarybeast.adsummarybeast.model.Summary;
import com.adsummarybeast.adsummarybeast.model.ReportUpload;
import com.adsummarybeast.adsummarybeast.model.ShareLink;
import com.adsummarybeast.adsummarybeast.repository.SummaryRepository;
import com.adsummarybeast.adsummarybeast.repository.ReportUploadRepository;
import com.adsummarybeast.adsummarybeast.service.SummaryGenerationService;
import com.adsummarybeast.adsummarybeast.service.AIConversationLogService;
import com.adsummarybeast.adsummarybeast.service.SummaryGenerationResult;
import com.adsummarybeast.adsummarybeast.service.ai.AiEnhancementStatus;
import com.adsummarybeast.adsummarybeast.service.ai.AiEnhancementUsage;
import com.adsummarybeast.adsummarybeast.service.JwtService;
import com.adsummarybeast.adsummarybeast.service.UserService;
import com.adsummarybeast.adsummarybeast.service.ShareLinkService;
import com.adsummarybeast.adsummarybeast.model.AppUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.Cookie;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import com.fasterxml.jackson.databind.ObjectMapper;

@RestController
@RequestMapping("/api/summaries")
public class SummaryController {

    private final SummaryRepository summaryRepo;
    private final ReportUploadRepository reportUploadRepo;
    private final SummaryGenerationService summaryGenerationService;
    private final AIConversationLogService aiConversationLogService;
    private final JwtService jwtService;
    private final UserService userService;
    private final ShareLinkService shareLinkService;

    public SummaryController(SummaryRepository summaryRepo, 
                           ReportUploadRepository reportUploadRepo,
                           SummaryGenerationService summaryGenerationService,
                           AIConversationLogService aiConversationLogService,
                           JwtService jwtService,
                           UserService userService,
                           ShareLinkService shareLinkService) {
        this.summaryRepo = summaryRepo;
        this.reportUploadRepo = reportUploadRepo;
        this.summaryGenerationService = summaryGenerationService;
        this.aiConversationLogService = aiConversationLogService;
        this.jwtService = jwtService;
        this.userService = userService;
        this.shareLinkService = shareLinkService;
    }

    // 获取所有 summaries
    @GetMapping
    public List<Summary> getAll() {
        return summaryRepo.findAll();
    }

    // 根据 ID 获取 summary
    @GetMapping("/{id}")
    public Summary getById(@PathVariable Long id) {
        return summaryRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Summary not found with id: " + id));
    }

    // 创建新的 summary
    @PostMapping
    public Summary create(@RequestBody Summary summary) {
        return summaryRepo.save(summary);
    }

    // 更新 summary
    @PutMapping("/{id}")
    public Summary update(@PathVariable Long id, @RequestBody Summary update) {
        Summary summary = summaryRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Summary not found with id: " + id));

        summary.setTitle(update.getTitle());
        summary.setContent(update.getContent());
        summary.setUpdatedAt(update.getUpdatedAt());

        return summaryRepo.save(summary);
    }

    // 删除 summary
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        if (!summaryRepo.existsById(id)) {
            throw new RuntimeException("Summary not found with id: " + id);
        }
        summaryRepo.deleteById(id);
    }

    // 生成新的 summary
    @PostMapping("/generate")
    public ResponseEntity<?> generateSummary(
            HttpServletRequest request,
            @RequestBody Map<String, Object> requestBody) {
        
        try {
            // 获取用户信息
            Cookie[] cookies = request.getCookies();
            if (cookies == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Not logged in");
            }

            String email = null;
            for (Cookie cookie : cookies) {
                if ("jwt".equals(cookie.getName()) && cookie.getValue() != null) {
                    email = jwtService.extractEmail(cookie.getValue());
                    break;
                }
            }

            if (email == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Not logged in");
            }

            AppUser user = userService.getUser(email);
            Long ownerUserId = user.getUserId();
            Long orgId = user.getOrganization().getId();

            // 获取请求参数
            Long uploadId = Long.valueOf(requestBody.get("uploadId").toString());
            String name = requestBody.getOrDefault("name", "Generated Summary").toString();
            String tone = requestBody.getOrDefault("tone", "professional").toString();
            String granularity = requestBody.getOrDefault("granularity", "detailed").toString();
            Boolean useAI = Boolean.valueOf(requestBody.getOrDefault("useAI", false).toString());

            // 获取上传的文件
            ReportUpload reportUpload = reportUploadRepo.findById(uploadId)
                    .orElseThrow(() -> new RuntimeException("Report upload not found with id: " + uploadId));

            // 验证文件所有权
            if (!reportUpload.getOrganizationId().equals(orgId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied");
            }

            // 使用增强的生成方法创建 Summary 记录
            SummaryGenerationResult generationResult = summaryGenerationService.generateSummaryWithDetails(
                reportUpload.getFileData(),
                uploadId,
                name,
                tone,
                granularity,
                useAI
            );
            Summary summary = generationResult.getSummary();
            
            // 设置组织和用户信息
            summary.setOrganizationId(orgId);
            summary.setOwnerUserId(ownerUserId);
            
            // 生成 PDF
            String aiInsightsText = summaryGenerationService.buildAiInsightsText(generationResult.getAiPayload());
            byte[] pdfBytes = summaryGenerationService.generateReportFromBytes(reportUpload.getFileData(), aiInsightsText);
            
            if (pdfBytes == null) {
                summary.setStatus("FAILED");
                summaryRepo.save(summary);
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body("Failed to generate PDF");
            }

            // 保存 Summary 记录
            Summary savedSummary = summaryRepo.save(summary);
            if (generationResult.getDifyLogId() != null) {
                aiConversationLogService.backfillSummaryId(generationResult.getDifyLogId(), savedSummary.getSummaryId());
            } else {
                aiConversationLogService.backfillSummaryId(generationResult.getConversationId(), savedSummary.getSummaryId());
            }

            Map<String, Object> response = buildResponsePayload(generationResult);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();
            Map<String, Object> errorBody = new HashMap<>();
            errorBody.put("error", "Failed to generate summary: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorBody);
        }
    }

    private Map<String, Object> buildResponsePayload(SummaryGenerationResult generationResult) {
        Summary summary = generationResult.getSummary();
        Map<String, Object> response = new HashMap<>();
        response.put("summaryId", summary.getSummaryId());
        response.put("status", summary.getStatus());
        response.put("message", "Summary generated successfully");
        response.put("useAI", generationResult.isAiRequested());
        response.put("tokenCost", summary.getTokenCost());

        Map<String, Object> aiEnhancement = new HashMap<>();
        aiEnhancement.put("enabled", generationResult.isAiRequested());
        aiEnhancement.put("status", resolveAiStatus(generationResult));
        aiEnhancement.put("difyLogId", generationResult.getDifyLogId());
        aiEnhancement.put("conversationId", generationResult.getConversationId());
        aiEnhancement.put("payload", generationResult.getAiPayload());
        aiEnhancement.put("warnings", new ArrayList<>(generationResult.getWarnings()));
        aiEnhancement.put("errors", new ArrayList<>(generationResult.getErrors()));
        aiEnhancement.put("usage", buildUsageMap(generationResult.getUsage(), summary.getTokenCost()));
        aiEnhancement.put("version", 1);
        response.put("aiEnhancement", aiEnhancement);

        Map<String, Object> legacySummary = new HashMap<>();
        legacySummary.put("content", summary.getContent());
        legacySummary.put("csvMetrics", summary.getCsvMetrics());
        legacySummary.put("campaignData", summary.getCampaignData());
        legacySummary.put("insights", summary.getInsights());
        response.put("legacySummary", legacySummary);

        return response;
    }

    private Map<String, Object> buildUsageMap(AiEnhancementUsage usage, Integer tokenCost) {
        Map<String, Object> usageMap = new HashMap<>();
        usageMap.put("tokenCost", tokenCost != null ? tokenCost : 0);
        if (usage != null) {
            usageMap.put("totalTokens", usage.getTotalTokens());
            usageMap.put("totalPriceUsd", usage.getTotalPriceUsd());
            usageMap.put("totalPriceAud", usage.getTotalPriceAud());
            usageMap.put("durationMs", usage.getDurationMs());
        }
        return usageMap;
    }

    private String resolveAiStatus(SummaryGenerationResult generationResult) {
        if (!generationResult.isAiRequested()) {
            return "disabled";
        }
        AiEnhancementStatus status = generationResult.getAiStatus();
        switch (status) {
            case SUCCESS:
                return "success";
            case ERROR:
                return "error";
            default:
                return "fallback";
        }
    }

    // 下载 PDF
    @GetMapping("/{id}/download")
    public ResponseEntity<?> downloadSummary(@PathVariable Long id, HttpServletRequest request) {
        try {
            // 获取用户信息
            Cookie[] cookies = request.getCookies();
            if (cookies == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Not logged in");
            }

            String email = null;
            for (Cookie cookie : cookies) {
                if ("jwt".equals(cookie.getName()) && cookie.getValue() != null) {
                    email = jwtService.extractEmail(cookie.getValue());
                    break;
                }
            }

            if (email == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Not logged in");
            }

            AppUser user = userService.getUser(email);
            Long orgId = user.getOrganization().getId();

            // 获取 Summary
            Summary summary = summaryRepo.findById(id)
                    .orElseThrow(() -> new RuntimeException("Summary not found with id: " + id));

            // 验证权限
            if (!summary.getOrganizationId().equals(orgId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied");
            }

            if (!"COMPLETED".equals(summary.getStatus())) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Summary is not ready for download");
            }

            // 重新生成 PDF（或者从缓存中获取）
            // 这里我们需要获取原始文件数据
            List<ReportUpload> reportUploads = reportUploadRepo.findByOrganizationId(orgId);
            ReportUpload reportUpload = null;
            for (ReportUpload upload : reportUploads) {
                if (upload.getOrganizationId().equals(orgId)) {
                    reportUpload = upload;
                    break;
                }
            }

            if (reportUpload == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Original report data not found");
            }

            String aiInsightsJson = summary.getDifyInsights();
            String aiInsightsText = summaryGenerationService.buildAiInsightsTextFromJson(aiInsightsJson);
            byte[] pdfBytes = summaryGenerationService.generateReportFromBytes(reportUpload.getFileData(), aiInsightsText);
            
            if (pdfBytes == null) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body("Failed to generate PDF");
            }

            // 设置响应头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", 
                    "summary_report_" + id + ".pdf");
            headers.setContentLength(pdfBytes.length);

            return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);

        } catch (Exception e) {
            e.printStackTrace();
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Failed to download summary: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    // Get summary with detailed metrics and CSV data
    @GetMapping("/{id}/data")
    public ResponseEntity<?> getSummaryData(@PathVariable Long id, HttpServletRequest request) {
        try {
            Cookie[] cookies = request.getCookies();
            if (cookies == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Not logged in");
            }

            String email = null;
            for (Cookie cookie : cookies) {
                if ("jwt".equals(cookie.getName()) && cookie.getValue() != null) {
                    email = jwtService.extractEmail(cookie.getValue());
                    break;
                }
            }

            if (email == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Not logged in");
            }

            AppUser user = userService.getUser(email);
            Long orgId = user.getOrganization().getId();

            Optional<Summary> summaryOpt = summaryRepo.findById(id);
            if (!summaryOpt.isPresent()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Summary not found");
            }

            Summary summary = summaryOpt.get();
            
            // Verify ownership
            if (!summary.getOrganizationId().equals(orgId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied");
            }

            Map<String, Object> response = new HashMap<>();
            
            // Create a combined summary object with parsed JSON data
            Map<String, Object> summaryData = new HashMap<>();
            summaryData.put("summaryId", summary.getSummaryId());
            summaryData.put("name", summary.getName());
            summaryData.put("status", summary.getStatus());
            summaryData.put("content", summary.getContent());
            summaryData.put("generatedAt", summary.getGeneratedAt());
            summaryData.put("tokenCost", summary.getTokenCost());
            summaryData.put("uploadId", summary.getUploadId());
            
            // Parse and add CSV metrics if available
            if (summary.getCsvMetrics() != null && !summary.getCsvMetrics().isEmpty()) {
                try {
                    ObjectMapper objectMapper = new ObjectMapper();
                    Map<String, Object> csvMetrics = objectMapper.readValue(summary.getCsvMetrics(), Map.class);
                    summaryData.put("csvMetrics", csvMetrics);
                } catch (Exception e) {
                    System.out.println("Error parsing csvMetrics: " + e.getMessage());
                }
            }
            
            // Parse and add campaign data if available
            if (summary.getCampaignData() != null && !summary.getCampaignData().isEmpty()) {
                try {
                    ObjectMapper objectMapper = new ObjectMapper();
                    Map<String, Object> campaignData = objectMapper.readValue(summary.getCampaignData(), Map.class);
                    summaryData.put("campaignData", campaignData);
                } catch (Exception e) {
                    System.out.println("Error parsing campaignData: " + e.getMessage());
                }
            }
            
            // Parse and add insights if available
            if (summary.getInsights() != null && !summary.getInsights().isEmpty()) {
                try {
                    ObjectMapper objectMapper = new ObjectMapper();
                    Map<String, Object> insights = objectMapper.readValue(summary.getInsights(), Map.class);
                    summaryData.put("insights", insights);
                } catch (Exception e) {
                    System.out.println("Error parsing insights: " + e.getMessage());
                }
            }
            
            // Parse and add Dify AI insights if available
            if (summary.getDifyInsights() != null && !summary.getDifyInsights().isEmpty()) {
                try {
                    ObjectMapper objectMapper = new ObjectMapper();
                    Map<String, Object> difyInsights = objectMapper.readValue(summary.getDifyInsights(), Map.class);
                    summaryData.put("difyInsights", difyInsights);
                } catch (Exception e) {
                    System.out.println("Error parsing Dify insights: " + e.getMessage());
                }
            }
            
            response.put("summary", summaryData);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Failed to fetch summary data: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    // Test Dify connection and diagnose issues
    @GetMapping("/test-dify")
    public ResponseEntity<?> testDifyConnection(HttpServletRequest request) {
        try {
            Map<String, Object> diagnosis = summaryGenerationService.getDifyService().testConnectionAndDiagnose();
            return ResponseEntity.ok(diagnosis);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Failed to test Dify connection: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    // Get summaries for a specific user/organization
    @GetMapping("/user")
    public ResponseEntity<?> getUserSummaries(HttpServletRequest request) {
        try {
            Cookie[] cookies = request.getCookies();
            if (cookies == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Not logged in");
            }

            String email = null;
            for (Cookie cookie : cookies) {
                if ("jwt".equals(cookie.getName()) && cookie.getValue() != null) {
                    email = jwtService.extractEmail(cookie.getValue());
                    break;
                }
            }

            if (email == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Not logged in");
            }

            AppUser user = userService.getUser(email);
            Long orgId = user.getOrganization().getId();

            // Get all summaries for the organization
            List<Summary> summaries = summaryRepo.findAll().stream()
                .filter(s -> s.getOrganizationId().equals(orgId))
                .collect(java.util.stream.Collectors.toList());

            return ResponseEntity.ok(summaries);

        } catch (Exception e) {
            e.printStackTrace();
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Failed to fetch user summaries: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    // Public access to summary via share link token (guest users)
    @GetMapping("/public/{token}")
    public ResponseEntity<?> getSummaryPublic(@PathVariable String token) {
        try {
            // 1️⃣ Validate the share link token
            Optional<ShareLink> optionalLink = shareLinkService.validateAndGetShareLink(token);

            if (!optionalLink.isPresent()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Invalid or expired token");
            }

            ShareLink link = optionalLink.get();

            // 2️⃣ Check revocation / expiration
            if (link.isRevoked()) {
                return ResponseEntity.status(HttpStatus.GONE).body("This link has been revoked");
            }

            if (link.getExpiresAt() != null && Instant.now().isAfter(link.getExpiresAt())) {
                return ResponseEntity.status(HttpStatus.GONE).body("This link has expired");
            }

            // 3️⃣ Fetch the associated summary
            Summary summary = summaryRepo.findById(link.getSummaryId())
                    .orElseThrow(() -> new RuntimeException("Summary not found"));

            // Only send safe fields for guest view
            Map<String, Object> summaryData = new HashMap<>();
            summaryData.put("summaryId", summary.getSummaryId());
            summaryData.put("name", summary.getName());
            summaryData.put("status", summary.getStatus());
            summaryData.put("content", summary.getContent());
            summaryData.put("generatedAt", summary.getGeneratedAt());
            summaryData.put("tokenCost", summary.getTokenCost());
            summaryData.put("uploadId", summary.getUploadId());

            // Optionally parse CSV metrics / insights if you want them public
            // (similar to your getSummaryData method)

            Map<String, Object> response = new HashMap<>();
            response.put("summary", summaryData);


            
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Failed to fetch public summary: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }



}
