package com.adsummarybeast.adsummarybeast.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.RequestParam;

import com.adsummarybeast.adsummarybeast.model.*;
import com.adsummarybeast.adsummarybeast.repository.ReportUploadRepository;
import com.adsummarybeast.adsummarybeast.service.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.Cookie;
import java.io.IOException;
import javax.annotation.PostConstruct;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.Optional;
import java.util.ArrayList;
import java.util.Arrays;


@RestController
@RequestMapping("/api/reports")
public class ReportController {
    @Autowired
    private ReportUploadService reportUploadService;

    @Autowired
    private SummaryGenerationService summaryGenerationService;

    @Autowired
    private ReportUploadRepository reportUploadRepository;

    private final ReportUploadService uploadService;
    private final JwtService jwtService;
    private final UserService userService;

    public ReportController(ReportUploadService uploadService, JwtService jwtService, UserService userService) {
        this.uploadService = uploadService;
        this.jwtService = jwtService;
        this.userService = userService;
    }

@PostMapping("/upload")
    public ResponseEntity<?> uploadReport(
        HttpServletRequest request,
        @RequestParam("file") MultipartFile file,
        @RequestParam("reportName") String reportName,
        @RequestParam("industry") String industry,
        @RequestParam("description") String description,
        @RequestParam("startDate") String startDate,
        @RequestParam("endDate") String endDate,
        @RequestParam("isPublic") boolean isPublic,
        @RequestParam("autoProcess") boolean autoProcess
    ) {
    
    

        Cookie[] cookies = request.getCookies();

        if (cookies != null){
            for (Cookie cookie: cookies){
                if ("jwt".equals(cookie.getName()) && cookie.getValue()!=null){
                    String email = jwtService.extractEmail(cookie.getValue());
                    AppUser user = userService.getUser(email);
                    Long ownerUserId = user.getUserId();
                    Long orgId = user.getOrganization().getId();

                    ReportUpload savedUpload = uploadService.uploadReport(orgId, ownerUserId, file, reportName,
                    industry, description, startDate, endDate, isPublic, autoProcess);

                    Map<String, Object> response = new HashMap<>();
                    response.put("message", "Upload successful");
                    response.put("uploadId", savedUpload.getUploadId());
                    
                    return ResponseEntity.ok(response);
                }
            }
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Not logged in");
    }

    @GetMapping("/list")
    public ResponseEntity<?> getReports(HttpServletRequest request) {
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

            List<ReportUpload> reports = reportUploadRepository.findByOrganizationId(orgId);
            
            // Process each report to extract CSV metrics
            List<Map<String, Object>> reportsWithMetrics = new ArrayList<>();
            for (ReportUpload report : reports) {
                Map<String, Object> reportData = new HashMap<>();
                reportData.put("uploadId", report.getUploadId());
                reportData.put("fileName", report.getFileName());
                reportData.put("status", report.getStatus());
                reportData.put("createdAt", report.getCreatedAt());
                reportData.put("industry", report.getIndustry());
                reportData.put("description", report.getDescription());
                reportData.put("reportingStart", report.getReportingStart());
                reportData.put("reportingEnd", report.getReportingEnd());
                reportData.put("fileSizeBytes", report.getFileSizeBytes());
                reportData.put("ownerUserId", report.getOwnerUserId());
                reportData.put("organizationId", report.getOrganizationId());
                reportData.put("isPublic", report.isPublic());
                
                // Extract metrics from CSV data
                Map<String, Object> metrics = extractMetricsFromCSV(report.getFileData());
                reportData.put("metrics", metrics);
                
                reportsWithMetrics.add(reportData);
            }
            
            return ResponseEntity.ok(reportsWithMetrics);

        } catch (Exception e) {
            e.printStackTrace();
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Failed to fetch reports: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Extract basic metrics from CSV data for reports list
     */
    private Map<String, Object> extractMetricsFromCSV(byte[] csvBytes) {
        Map<String, Object> metrics = new HashMap<>();
        
        try {
            // Use the same CSV parsing logic as SummaryGenerationService
            List<Map<String, String>> csvData = new ArrayList<>();
            List<String> headers = new ArrayList<>();

            try (java.io.ByteArrayInputStream inputStream = new java.io.ByteArrayInputStream(csvBytes);
                 java.io.InputStreamReader reader = new java.io.InputStreamReader(inputStream, java.nio.charset.StandardCharsets.UTF_8);
                 com.opencsv.CSVReader csvReader = new com.opencsv.CSVReader(reader)) {

                List<String[]> allRows = csvReader.readAll();
                if (allRows == null || allRows.isEmpty()) {
                    return getDefaultMetrics();
                }

                headers.addAll(Arrays.asList(allRows.get(0)));

                for (int i = 1; i < allRows.size(); i++) {
                    String[] row = allRows.get(i);
                    Map<String, String> rowMap = new java.util.LinkedHashMap<>();

                    for (int j = 0; j < headers.size(); j++) {
                        String value = (j < row.length) ? row[j] : "";
                        rowMap.put(headers.get(j), value);
                    }

                    // Skip empty rows
                    if (rowMap.values().stream().allMatch(String::isEmpty)) continue;
                    csvData.add(rowMap);
                }
            }

            // Calculate metrics
            double totalRevenue = 0;
            double totalCost = 0;
            int totalClicks = 0;
            int totalLeads = 0;
            int campaignCount = 0;

            for (Map<String, String> row : csvData) {
                String nameValue = row.get("Name");
                if (nameValue != null && nameValue.equals("Total")) {
                    continue;
                }
                
                campaignCount++;
                
                try {
                    // Get Clicks
                    String clicksStr = row.get("Clicks");
                    if (clicksStr != null && !clicksStr.trim().isEmpty()) {
                        double clicks = Double.parseDouble(clicksStr.replaceAll("[^0-9.\\-]", ""));
                        totalClicks += (int) clicks;
                    }

                    // Get Cost
                    String costStr = row.get("Cost");
                    if (costStr != null && !costStr.trim().isEmpty()) {
                        double cost = Double.parseDouble(costStr.replaceAll("[^0-9.\\-]", ""));
                        totalCost += cost;
                    }

                    // Get Total Revenue (prefer this over Revenue)
                    String revenueStr = row.get("Total Revenue");
                    if (revenueStr == null || revenueStr.trim().isEmpty()) {
                        revenueStr = row.get("Revenue");
                    }
                    if (revenueStr != null && !revenueStr.trim().isEmpty()) {
                        double revenue = Double.parseDouble(revenueStr.replaceAll("[^0-9.\\-]", ""));
                        totalRevenue += revenue;
                    }

                    // Get Leads
                    String leadsStr = row.get("Leads");
                    if (leadsStr != null && !leadsStr.trim().isEmpty()) {
                        double leads = Double.parseDouble(leadsStr.replaceAll("[^0-9.\\-]", ""));
                        totalLeads += (int) leads;
                    }

                } catch (NumberFormatException e) {
                    // Skip rows with parsing errors
                }
            }

            // Calculate derived metrics
            double roas = totalCost > 0 ? totalRevenue / totalCost : 0;
            double cpc = totalClicks > 0 ? totalCost / totalClicks : 0;

            metrics.put("totalRevenue", totalRevenue);
            metrics.put("totalCost", totalCost);
            metrics.put("totalClicks", totalClicks);
            metrics.put("totalLeads", totalLeads);
            metrics.put("campaignCount", campaignCount);
            metrics.put("roas", roas);
            metrics.put("cpc", cpc);

        } catch (Exception e) {
            System.out.println("Error extracting metrics from CSV: " + e.getMessage());
            return getDefaultMetrics();
        }

        return metrics;
    }

    /**
     * Get default metrics when CSV parsing fails
     */
    private Map<String, Object> getDefaultMetrics() {
        Map<String, Object> defaultMetrics = new HashMap<>();
        defaultMetrics.put("totalRevenue", 0);
        defaultMetrics.put("totalCost", 0);
        defaultMetrics.put("totalClicks", 0);
        defaultMetrics.put("totalLeads", 0);
        defaultMetrics.put("campaignCount", 0);
        defaultMetrics.put("roas", 0);
        defaultMetrics.put("cpc", 0);
        return defaultMetrics;
    }

    @GetMapping("/{uploadId}")
    public ResponseEntity<?> getReport(HttpServletRequest request, @PathVariable Long uploadId) {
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

            Optional<ReportUpload> reportOpt = reportUploadRepository.findById(uploadId);
            if (!reportOpt.isPresent()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Report not found");
            }

            ReportUpload report = reportOpt.get();
            
            // Verify ownership
            if (!report.getOrganizationId().equals(orgId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied");
            }

            return ResponseEntity.ok(report);

        } catch (Exception e) {
            e.printStackTrace();
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Failed to fetch report: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

}
