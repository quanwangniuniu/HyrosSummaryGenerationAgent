package com.adsummarybeast.adsummarybeast.service;

import com.itextpdf.text.*;
import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvException;
import org.jfree.chart.axis.CategoryAxis;
import org.jfree.chart.axis.CategoryLabelPositions;
import org.jfree.chart.labels.StandardCategoryItemLabelGenerator;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.BoxAndWhiskerRenderer;
import org.jfree.chart.renderer.category.StandardBarPainter;
import org.jfree.chart.renderer.xy.XYItemRenderer;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;
import org.jfree.data.statistics.DefaultBoxAndWhiskerCategoryDataset;
import java.io.ByteArrayOutputStream;
import org.jfree.data.xy.DefaultXYDataset;
import java.io.*;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

import org.jfree.chart.*;
import org.jfree.chart.plot.*;
import org.jfree.data.category.DefaultCategoryDataset;
import java.awt.Color;
import java.util.*;
import java.io.File;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfWriter;
import com.itextpdf.text.pdf.draw.LineSeparator;


import java.io.FileOutputStream;
import java.time.LocalDateTime;
import java.util.List;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.adsummarybeast.adsummarybeast.model.Summary;
import com.adsummarybeast.adsummarybeast.model.ReportUpload;
import com.adsummarybeast.adsummarybeast.model.AIConversationLog;
import com.adsummarybeast.adsummarybeast.repository.AIConversationLogRepository;
import com.adsummarybeast.adsummarybeast.repository.ReportUploadRepository;
import com.adsummarybeast.adsummarybeast.service.ai.AiEnhancementAdapter;
import com.adsummarybeast.adsummarybeast.service.ai.AiEnhancementRequest;
import com.adsummarybeast.adsummarybeast.service.ai.AiEnhancementResult;
import com.adsummarybeast.adsummarybeast.service.ai.AiEnhancementStatus;
import com.adsummarybeast.adsummarybeast.service.ai.AiEnhancementUsage;
import com.adsummarybeast.adsummarybeast.service.ai.AiConversationLogBuilder;
import com.adsummarybeast.adsummarybeast.service.ai.JsonUtils;
import com.adsummarybeast.adsummarybeast.service.AIConversationLogService;


@Service
public class SummaryGenerationService {

    private final DifyService difyService;
    private final AiEnhancementAdapter aiEnhancementAdapter;
    private final ReportUploadRepository reportUploadRepository;
    private final AIConversationLogService aiConversationLogService;
    private final AIConversationLogRepository aiConversationLogRepository;
    private final BigDecimal usdToAudRate;

    @org.springframework.beans.factory.annotation.Autowired
    public SummaryGenerationService(DifyService difyService,
                                    AiEnhancementAdapter aiEnhancementAdapter,
                                    ReportUploadRepository reportUploadRepository,
                                    AIConversationLogService aiConversationLogService,
                                    AIConversationLogRepository aiConversationLogRepository,
                                    @org.springframework.beans.factory.annotation.Value("${ai.logging.usd-to-aud-rate:1.53}") String usdToAudRate) {
        this.difyService = difyService;
        this.aiEnhancementAdapter = aiEnhancementAdapter;
        this.reportUploadRepository = reportUploadRepository;
        this.aiConversationLogService = aiConversationLogService;
        this.aiConversationLogRepository = aiConversationLogRepository;
        BigDecimal rate;
        try {
            rate = new BigDecimal(usdToAudRate);
        } catch (NumberFormatException ex) {
            rate = new BigDecimal("1.53");
        }
        this.usdToAudRate = rate;
    }

    public DifyService getDifyService() {
        return difyService;
    }

    private final List<Map<String, String>> csvData = new ArrayList<>();
    private final List<String> headers = new ArrayList<>();
    private final Map<String, Object> metrics = new LinkedHashMap<>();
    private final Set<String> numericColumns = new LinkedHashSet<>();
    private final Set<String> textColumns = new LinkedHashSet<>();
    private final Map<String, Map<String, Object>> metricsSummary = new LinkedHashMap<>();
    private final Map<String, String> aiInsightsCache = new ConcurrentHashMap<String, String>();



    /**
     * Step 1. Read CSV file from byte array
     */
    private void parseCsvFromBytes(byte[] csvBytes) throws IOException, CsvException {
        csvData.clear();
        headers.clear();

        try (CSVReader reader = new CSVReader(
                new InputStreamReader(new ByteArrayInputStream(csvBytes), StandardCharsets.UTF_8))) {

            List<String[]> allRows = reader.readAll();
            if (allRows == null || allRows.isEmpty()) {
                throw new IOException("CSV data is empty or unreadable");
            }

            headers.addAll(Arrays.asList(allRows.get(0)));

            for (int i = 1; i < allRows.size(); i++) {
                String[] row = allRows.get(i);
                Map<String, String> rowMap = new LinkedHashMap<>();

                for (int j = 0; j < headers.size(); j++) {
                    String value = (j < row.length) ? row[j] : "";
                    rowMap.put(headers.get(j), value);
                }

                // Skip empty rows
                if (rowMap.values().stream().allMatch(String::isEmpty)) continue;

                csvData.add(rowMap);
            }

            System.out.println("CSV parsed successfully: " + csvData.size() + " rows, columns: " + headers);
        }
    }

    /**
     * Step 1. Read CSV file from file path (legacy method)
     */
    private void parseCsvFile(String filePath) throws IOException, CsvException {
        csvData.clear();
        headers.clear();

        try (CSVReader reader = new CSVReader(
                new InputStreamReader(new FileInputStream(filePath), StandardCharsets.UTF_8))) {

            List<String[]> allRows = reader.readAll();
            if (allRows == null || allRows.isEmpty()) {
                throw new IOException("CSV file is empty or unreadable: " + filePath);
            }

            headers.addAll(Arrays.asList(allRows.get(0)));

            for (int i = 1; i < allRows.size(); i++) {
                String[] row = allRows.get(i);
                Map<String, String> rowMap = new LinkedHashMap<>();

                for (int j = 0; j < headers.size(); j++) {
                    String value = (j < row.length) ? row[j] : "";
                    rowMap.put(headers.get(j), value);
                }

                // Skip empty rows
                if (rowMap.values().stream().allMatch(String::isEmpty)) continue;

                csvData.add(rowMap);
            }

            System.out.println("CSV parsed successfully: " + csvData.size() + " rows, columns: " + headers);
        }
    }

    /**
     * Step 2. Detect numeric vs text columns
     */
    private void identifyColumns() {
        numericColumns.clear();
        textColumns.clear();

        for (String header : headers) {
            boolean isNumeric = true;

            for (Map<String, String> row : csvData) {
                String value = row.get(header);
                if (value == null || value.trim().isEmpty()) continue;

                try {
                    Double.parseDouble(value.trim());
                } catch (NumberFormatException e) {
                    isNumeric = false;
                    break;
                }
            }

            if (isNumeric) numericColumns.add(header);
            else textColumns.add(header);
        }

        System.out.println("Numeric columns detected: " + numericColumns);
        System.out.println("Text columns detected: " + textColumns);
    }

    /**
     * Step 3. Calculate metrics for numeric columns
     */

    /**
     * Calculate Sum, Average, Min, Max, and Top10 for numeric columns only.
     * Automatically ignores text columns (like Name, Info, Ad Source, etc.)
     */
    private void calculateMetrics() {
        metricsSummary.clear();

        for (String header : headers) {
            // ✅ Step 1. Skip ID-like columns (before processing)
            if (header.toLowerCase().contains("id")) {
                System.out.println("⚠️ Skipping ID column during metrics calculation: " + header);
                continue;
            }

            List<Double> values = new ArrayList<>();
            int nonNumericCount = 0;

            for (Map<String, String> row : csvData) {
                try {
                    String val = row.get(header);
                    if (val == null || val.trim().isEmpty()) continue;

                    // Clean special characters like $, %, commas
                    val = val.trim().replaceAll("[^0-9.\\-]", "");
                    if (val.isEmpty()) {
                        nonNumericCount++;
                        continue;
                    }

                    values.add(Double.parseDouble(val));
                } catch (NumberFormatException e) {
                    nonNumericCount++;
                }
            }

            // Determine if column is numeric
            boolean isNumeric = !values.isEmpty()
                    && ((double) values.size() / (values.size() + nonNumericCount)) >= 0.6;

            if (!isNumeric) {
                System.out.println("Skipping non-numeric column: " + header);
                continue;
            }

            // ✅ Step 2. Compute metrics (Sum, Avg, Min, Max)
            Map<String, Object> stats = new LinkedHashMap<>();
            double sum = values.stream().mapToDouble(Double::doubleValue).sum();
            double avg = sum / values.size();

            stats.put("Count", values.size());
            stats.put("Sum", String.format("%.2f", sum));
            stats.put("Average", String.format("%.2f", avg));

            metricsSummary.put(header, stats);
        }

        System.out.println("✅ Metrics summary calculated (ID columns filtered out):");
        for (String key : metricsSummary.keySet()) {
            System.out.println("  " + key);
        }
    }


    private void addCoverPage(Document document) throws DocumentException {
        // Title
        Paragraph title = new Paragraph("Marketing Performance Report",
                new Font(Font.FontFamily.HELVETICA, 22, Font.BOLD));
        title.setAlignment(Element.ALIGN_CENTER);
        document.add(title);

        // Spacer
        document.add(new Paragraph(" "));

        // Subtitle
        Paragraph subtitle = new Paragraph("Generated Automatically by ADSummaryBeast",
                new Font(Font.FontFamily.HELVETICA, 14, Font.ITALIC, BaseColor.GRAY));
        subtitle.setAlignment(Element.ALIGN_CENTER);
        document.add(subtitle);

        // Spacer
        document.add(new Paragraph(" "));

        // Generation time
        Paragraph timestamp = new Paragraph("Generated on: " + LocalDateTime.now(),
                new Font(Font.FontFamily.HELVETICA, 12));
        timestamp.setAlignment(Element.ALIGN_CENTER);
        document.add(timestamp);

        // Decorative line
        document.add(new Paragraph(" "));
        LineSeparator line = new LineSeparator();
        line.setLineColor(BaseColor.LIGHT_GRAY);
        document.add(line);

        // Footer text
        document.add(new Paragraph(" "));
        Paragraph footer = new Paragraph("Confidential - Internal Use Only",
                new Font(Font.FontFamily.HELVETICA, 10, Font.ITALIC, BaseColor.DARK_GRAY));
        footer.setAlignment(Element.ALIGN_CENTER);
        document.add(footer);

        System.out.println("🧱 Cover page added successfully.");
    }

    /**
     * Add the Executive Summary section.
     * This page provides a brief overview of the report content and dataset.
     */
    private void addExecutiveSummary(Document document) throws DocumentException {
        Paragraph title = new Paragraph("Executive Summary",
                new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD, BaseColor.BLACK));
        title.setSpacingAfter(10f);
        document.add(title);

        Paragraph intro = new Paragraph(
                "This section presents a quantitative overview of the dataset, "
                        + "highlighting aggregated values such as total sums and average performance metrics "
                        + "across all available numeric fields.",
                new Font(Font.FontFamily.HELVETICA, 12));
        intro.setAlignment(Element.ALIGN_JUSTIFIED);
        intro.setSpacingAfter(8f);
        document.add(intro);

        Paragraph note = new Paragraph(
                "All figures below are calculated directly from the uploaded CSV data, "
                        + "with identifier fields automatically excluded during preprocessing.",
                new Font(Font.FontFamily.HELVETICA, 12, Font.ITALIC, BaseColor.DARK_GRAY));
        note.setAlignment(Element.ALIGN_JUSTIFIED);
        note.setSpacingAfter(15f);
        document.add(note);

        Font normalFont = new Font(Font.FontFamily.HELVETICA, 12, Font.NORMAL);

        for (Map.Entry<String, Map<String, Object>> entry : metricsSummary.entrySet()) {
            String metricName = entry.getKey();
            Map<String, Object> stats = entry.getValue();

            String sum = stats.get("Sum").toString();
            String avg = stats.get("Average").toString();

            String line = String.format("- %-20s  Sum: %-12s | Avg: %-12s", metricName, sum, avg);
            Paragraph p = new Paragraph(line, normalFont);
            p.setSpacingAfter(4f);
            document.add(p);
        }

        System.out.println("📊 Key Metrics section added successfully (clean data).");
    }

    /**
     * Add AI Insights section to the PDF report
     */
    private void addAIInsightsSection(Document document) throws DocumentException {
        addAIInsightsSection(document, null);
    }

    private void addAIInsightsSection(Document document, @Nullable String aiInsightsText) throws DocumentException {
        try {
            Paragraph title = new Paragraph("AI-Powered Insights & Recommendations",
                    new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD, BaseColor.BLACK));
            title.setSpacingAfter(15f);
            document.add(title);

            if (aiInsightsText != null && aiInsightsText.trim().length() > 0) {
                String[] lines = aiInsightsText.split("\\r?\\n");
                Font bodyFont = new Font(Font.FontFamily.HELVETICA, 12);
                for (int i = 0; i < lines.length; i++) {
                    String line = lines[i];
                    if (line == null) {
                        continue;
                    }
                    String trimmed = line.trim();
                    if (trimmed.length() == 0) {
                        continue;
                    }
                    Paragraph dynamicParagraph = new Paragraph(trimmed, bodyFont);
                    dynamicParagraph.setAlignment(Element.ALIGN_JUSTIFIED);
                    dynamicParagraph.setSpacingAfter(6f);
                    document.add(dynamicParagraph);
                }
                System.out.println("🤖 AI Insights section populated with dynamic content.");
                return;
            }

            Paragraph intro = new Paragraph(
                    "This section contains AI-generated insights and actionable recommendations " +
                    "based on advanced analysis of your campaign data.",
                    new Font(Font.FontFamily.HELVETICA, 12));
            intro.setAlignment(Element.ALIGN_JUSTIFIED);
            intro.setSpacingAfter(15f);
            document.add(intro);

            Paragraph placeholder = new Paragraph(
                    "AI insights will be dynamically generated and displayed here based on your campaign metrics. " +
                    "This includes performance optimization recommendations, budget allocation suggestions, " +
                    "and strategic insights derived from your data patterns.",
                    new Font(Font.FontFamily.HELVETICA, 12, Font.ITALIC, BaseColor.DARK_GRAY));
            placeholder.setAlignment(Element.ALIGN_JUSTIFIED);
            placeholder.setSpacingAfter(10f);
            document.add(placeholder);

            Paragraph recTitle = new Paragraph("Key Recommendations:",
                    new Font(Font.FontFamily.HELVETICA, 14, Font.BOLD, BaseColor.BLUE));
            recTitle.setSpacingBefore(15f);
            recTitle.setSpacingAfter(10f);
            document.add(recTitle);

            String[] sampleRecs = {
                "• Performance Optimization: Analyze campaign performance metrics for optimization opportunities",
                "• Budget Allocation: Review budget distribution across campaigns based on ROAS data",
                "• Targeting Refinement: Evaluate audience targeting effectiveness using conversion metrics"
            };

            for (int i = 0; i < sampleRecs.length; i++) {
                String rec = sampleRecs[i];
                Paragraph recPara = new Paragraph(rec, new Font(Font.FontFamily.HELVETICA, 11));
                recPara.setSpacingAfter(5f);
                document.add(recPara);
            }

            System.out.println("🤖 AI Insights section added with default placeholder content.");

        } catch (Exception e) {
            System.err.println("Error adding AI insights section: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Add a Bar Chart section to the report.
     * Randomly selects one numeric metric from metricsSummary and plots Top 10 records.
     */

    private void addBarChartForMetric(Document document, String metricName) throws Exception {
        Paragraph title = new Paragraph("Bar Chart - Top 10 Records by " + metricName,
                new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 16,
                        com.itextpdf.text.Font.BOLD, BaseColor.BLACK));
        title.setSpacingAfter(10f);
        document.add(title);

        Paragraph intro = new Paragraph(
                "This bar chart visualizes the top 10 records ranked by " + metricName
                        + ", providing a quick visual comparison of the most significant values.",
                new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 12));
        intro.setAlignment(Element.ALIGN_JUSTIFIED);
        intro.setSpacingAfter(15f);
        document.add(intro);

        DefaultCategoryDataset dataset = new DefaultCategoryDataset();

        csvData.stream()
                .filter(row -> row.get(metricName) != null && !row.get(metricName).isEmpty())
                .limit(10)
                .forEach(row -> {
                    String label = row.getOrDefault("Name", "Record");
                    if (label.length() > 10) label = label.substring(0, 10) + "...";
                    try {
                        double value = Double.parseDouble(row.get(metricName).replaceAll("[^0-9.\\-]", ""));
                        dataset.addValue(value, metricName, label);
                    } catch (NumberFormatException ignored) {}
                });

        JFreeChart chart = ChartFactory.createBarChart(
                "Top 10 Records by " + metricName,
                "Record",
                metricName,
                dataset,
                PlotOrientation.VERTICAL,
                false, true, false);

        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setRangeGridlinePaint(Color.GRAY);

        BarRenderer renderer = (BarRenderer) plot.getRenderer();
        renderer.setSeriesPaint(0, new Color(52, 152, 219));
        renderer.setBarPainter(new StandardBarPainter());
        renderer.setShadowVisible(false);

        renderer.setDefaultItemLabelGenerator(new StandardCategoryItemLabelGenerator());
        renderer.setDefaultItemLabelsVisible(true);
        renderer.setDefaultItemLabelFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 12));

        CategoryAxis xAxis = plot.getDomainAxis();
        xAxis.setCategoryLabelPositions(CategoryLabelPositions.createUpRotationLabelPositions(Math.PI / 4));
        chart.getTitle().setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 16));

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ChartUtils.writeChartAsPNG(out, chart, 900, 500);

        Image image = Image.getInstance(out.toByteArray());
        image.scaleToFit(500, 300);
        image.setAlignment(Element.ALIGN_CENTER);
        document.add(image);

        System.out.println("Bar Chart generated for metric: " + metricName);
    }


    private void addBoxChartForMetric(Document document, String metricName) throws Exception {
        Paragraph title = new Paragraph("Box Chart - Distribution of " + metricName,
                new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 16,
                        com.itextpdf.text.Font.BOLD, BaseColor.BLACK));
        title.setSpacingAfter(10f);
        document.add(title);

        Paragraph intro = new Paragraph(
                "This box plot illustrates the statistical distribution of " + metricName
                        + ", showing the median, quartiles, and outliers across all records.",
                new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 12));
        intro.setSpacingAfter(15f);
        document.add(intro);

        List<Double> values = new ArrayList<>();
        for (Map<String, String> row : csvData) {
            String val = row.get(metricName);
            if (val == null || val.isEmpty()) continue;
            try {
                double num = Double.parseDouble(val.replaceAll("[^0-9.\\-]", ""));
                values.add(num);
            } catch (NumberFormatException ignored) {}
        }

        if (values.isEmpty()) {
            document.add(new Paragraph("No valid data for box chart: " + metricName));
            return;
        }

        DefaultBoxAndWhiskerCategoryDataset dataset = new DefaultBoxAndWhiskerCategoryDataset();
        dataset.add(values, metricName, "Distribution");

        JFreeChart chart = ChartFactory.createBoxAndWhiskerChart(
                "Distribution of " + metricName,
                "Metric",
                metricName,
                dataset,
                false);

        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setRangeGridlinePaint(Color.GRAY);
        BoxAndWhiskerRenderer renderer = (BoxAndWhiskerRenderer) plot.getRenderer();
        renderer.setFillBox(true);
        renderer.setSeriesPaint(0, new Color(52, 152, 219));

        chart.getTitle().setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 16));

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ChartUtils.writeChartAsPNG(out, chart, 900, 500);

        Image image = Image.getInstance(out.toByteArray());
        image.scaleToFit(500, 300);
        image.setAlignment(Element.ALIGN_CENTER);
        document.add(image);

        System.out.println("Box Chart generated for metric: " + metricName);
    }


    private void addScatterPlotForMetric(Document document, String metricName) throws Exception {
        List<String> metrics = new ArrayList<>(metricsSummary.keySet());
        metrics.remove(metricName);
        if (metrics.isEmpty()) return;
        String secondMetric = metrics.get(new Random().nextInt(metrics.size()));

        Paragraph title = new Paragraph("Scatter Plot - " + metricName + " vs " + secondMetric,
                new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 16,
                        com.itextpdf.text.Font.BOLD, BaseColor.BLACK));
        title.setSpacingAfter(10f);
        document.add(title);

        Paragraph intro = new Paragraph(
                "This scatter plot visualizes the relationship between " + metricName + " and " + secondMetric
                        + ", helping to reveal potential correlations between the two metrics.",
                new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 12));
        intro.setSpacingAfter(15f);
        document.add(intro);

        DefaultXYDataset dataset = new DefaultXYDataset();
        List<double[]> points = new ArrayList<>();

        for (Map<String, String> row : csvData) {
            try {
                String xVal = row.get(metricName);
                String yVal = row.get(secondMetric);
                if (xVal == null || yVal == null || xVal.isEmpty() || yVal.isEmpty()) continue;
                double x = Double.parseDouble(xVal.replaceAll("[^0-9.\\-]", ""));
                double y = Double.parseDouble(yVal.replaceAll("[^0-9.\\-]", ""));
                points.add(new double[]{x, y});
            } catch (NumberFormatException ignored) {}
        }

        if (points.isEmpty()) {
            document.add(new Paragraph("No valid data for scatter plot: " + metricName + " vs " + secondMetric));
            return;
        }

        double[][] data = new double[2][points.size()];
        for (int i = 0; i < points.size(); i++) {
            data[0][i] = points.get(i)[0];
            data[1][i] = points.get(i)[1];
        }
        dataset.addSeries(metricName + " vs " + secondMetric, data);

        JFreeChart chart = ChartFactory.createScatterPlot(
                metricName + " vs " + secondMetric,
                metricName,
                secondMetric,
                dataset,
                PlotOrientation.VERTICAL,
                false, true, false);

        XYPlot plot = chart.getXYPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setDomainGridlinePaint(Color.GRAY);
        plot.setRangeGridlinePaint(Color.GRAY);
        XYItemRenderer renderer = plot.getRenderer();
        renderer.setSeriesPaint(0, new Color(0, 0, 0));

        chart.getTitle().setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 16));

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ChartUtils.writeChartAsPNG(out, chart, 900, 500);

        Image image = Image.getInstance(out.toByteArray());
        image.scaleToFit(500, 300);
        image.setAlignment(Element.ALIGN_CENTER);
        document.add(image);

        System.out.println("Scatter Plot generated for: " + metricName + " vs " + secondMetric);
    }


    private void addCsvTableSection(Document document) throws Exception {
        Paragraph title = new Paragraph("Full CSV Data",
                new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 18,
                        com.itextpdf.text.Font.BOLD, BaseColor.BLACK));
        title.setSpacingBefore(15f);
        title.setSpacingAfter(10f);
        document.add(title);

        Paragraph intro = new Paragraph(
                "This appendix provides the complete dataset used to generate all analyses in this report. "
                        + "Each row corresponds to one campaign record extracted from the uploaded CSV file.",
                new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 12));
        intro.setSpacingAfter(15f);
        document.add(intro);

        if (csvData == null || csvData.isEmpty()) {
            document.add(new Paragraph("⚠ No CSV data available to display."));
            return;
        }

        int numCols = headers.size();
        PdfPTable table = new PdfPTable(numCols);
        table.setWidthPercentage(100);
        table.setSpacingBefore(10f);

        for (String header : headers) {
            PdfPCell cell = new PdfPCell(new Paragraph(header,
                    new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 10,
                            com.itextpdf.text.Font.BOLD, BaseColor.BLACK)));
            cell.setBackgroundColor(new BaseColor(211, 211, 211));
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            table.addCell(cell);
        }

        for (Map<String, String> row : csvData) {
            for (String header : headers) {
                String value = row.getOrDefault(header, "");
                PdfPCell cell = new PdfPCell(new Paragraph(value,
                        new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 9)));
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                table.addCell(cell);
            }
        }

        document.add(table);

        Paragraph note = new Paragraph(
                "End of Report • Generated automatically by SummaryGenerationService",
                new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 10,
                        com.itextpdf.text.Font.ITALIC, BaseColor.GRAY));
        note.setSpacingBefore(10f);
        note.setAlignment(Element.ALIGN_CENTER);
        document.add(note);

        System.out.println("Full CSV table added at the end of report.");
    }

    private void addMenuSection(Document document) throws Exception {
        // Title
        Paragraph title = new Paragraph("Table of Contents",
                new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 18,
                        com.itextpdf.text.Font.BOLD, BaseColor.BLACK));
        title.setSpacingAfter(15f);
        document.add(title);

        com.itextpdf.text.Font headingFont =
                new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 12,
                        com.itextpdf.text.Font.BOLD, BaseColor.BLACK);
        com.itextpdf.text.Font contentFont =
                new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 11,
                        com.itextpdf.text.Font.NORMAL, BaseColor.DARK_GRAY);

        Paragraph sec1 = new Paragraph("1. Executive Summary", headingFont);
        document.add(sec1);
        Paragraph desc1 = new Paragraph(
                "This report provides a comprehensive analysis of marketing campaign performance "
                        + "based on the uploaded CSV data. Key metrics include Total Cost, Revenue, "
                        + "Net Profit, ROI, and ROAS.", contentFont);
        desc1.setSpacingAfter(10f);
        document.add(desc1);

        Paragraph sec2 = new Paragraph("2. Cost Analysis by Campaign", headingFont);
        document.add(sec2);
        Paragraph desc2 = new Paragraph(
                "Top 10 campaigns by cost with a detailed breakdown and visual comparison of spending distribution.",
                contentFont);
        desc2.setSpacingAfter(10f);
        document.add(desc2);

        Paragraph sec3 = new Paragraph("3. Cost Distribution Chart", headingFont);
        document.add(sec3);
        Paragraph desc3 = new Paragraph(
                "This section illustrates the distribution of campaign costs across multiple categories "
                        + "using a box-and-whisker plot to highlight statistical variance.",
                contentFont);
        desc3.setSpacingAfter(10f);
        document.add(desc3);

        Paragraph sec4 = new Paragraph("4. Performance Analysis", headingFont);
        document.add(sec4);
        Paragraph desc4 = new Paragraph(
                "Detailed performance analysis including revenue, ROI, and profitability trends extracted from the CSV dataset.",
                contentFont);
        desc4.setSpacingAfter(10f);
        document.add(desc4);

        Paragraph sec5 = new Paragraph("5. ROI vs Cost Scatter Plot", headingFont);
        document.add(sec5);
        Paragraph desc5 = new Paragraph(
                "This scatter plot visualizes the correlation between campaign cost and ROI, "
                        + "helping identify efficient and inefficient spending patterns.",
                contentFont);
        desc5.setSpacingAfter(10f);
        document.add(desc5);

        Paragraph sec6 = new Paragraph("6. Appendix", headingFont);
        document.add(sec6);
        Paragraph desc6 = new Paragraph(
                "Full dataset table containing all records used for this report. "
                        + "This section provides transparency and traceability for all analytics.",
                contentFont);
        desc6.setSpacingAfter(15f);
        document.add(desc6);

        Paragraph note = new Paragraph(
                "This Table of Contents summarizes all report sections dynamically included in the generated PDF.",
                new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 10,
                        com.itextpdf.text.Font.ITALIC, BaseColor.GRAY));
        note.setSpacingBefore(20f);
        document.add(note);

        System.out.println("Text-based Table of Contents added successfully.");
    }



    public byte[] generateReportFromBytes(byte[] csvBytes) {
        return generateReportFromBytes(csvBytes, null);
    }

    public byte[] generateReportFromBytes(byte[] csvBytes, @Nullable String aiInsightsText) {
        try {
            parseCsvFromBytes(csvBytes);
            identifyColumns();
            calculateMetrics();

            System.out.println("CSV parsed successfully: " + csvData.size() + " rows, columns: " + headers);

            String resolvedAiInsights = resolveAiInsightsForCsv(csvBytes, aiInsightsText);
            cacheAiInsights(csvBytes, resolvedAiInsights);

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            Document document = new Document(PageSize.A4, 50, 50, 50, 50);
            PdfWriter.getInstance(document, outputStream);
            document.open();

            addCoverPage(document);
            addMenuSection(document);
            document.newPage();

            addExecutiveSummary(document);
            document.newPage();

            addAIInsightsSection(document, resolvedAiInsights);
            document.newPage();

            Paragraph barSection = new Paragraph("Section 1: Bar Charts (Top 10 Metrics)",
                    new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 20,
                            com.itextpdf.text.Font.BOLD, BaseColor.BLACK));
            barSection.setSpacingAfter(15f);
            document.add(barSection);

            for (String metric : metricsSummary.keySet()) {
                addBarChartForMetric(document, metric);
                document.newPage();
            }

            Paragraph boxSection = new Paragraph("Section 2: Box Charts (Distribution by Metric)",
                    new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 20,
                            com.itextpdf.text.Font.BOLD, BaseColor.BLACK));
            boxSection.setSpacingAfter(15f);
            document.add(boxSection);

            for (String metric : metricsSummary.keySet()) {
                addBoxChartForMetric(document, metric);
                document.newPage();
            }

            Paragraph scatterSection = new Paragraph("Section 3: Scatter Plots (Metric Correlations)",
                    new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 20,
                            com.itextpdf.text.Font.BOLD, BaseColor.BLACK));
            scatterSection.setSpacingAfter(15f);
            document.add(scatterSection);

            for (String metric : metricsSummary.keySet()) {
                addScatterPlotForMetric(document, metric);
                document.newPage();
            }

            document.newPage();
            addCsvTableSection(document);

            System.out.println("All grouped chart sections generated successfully.");

            document.close();

            byte[] pdfBytes = outputStream.toByteArray();
            System.out.println("PDF generated successfully, size: " + pdfBytes.length + " bytes");
            return pdfBytes;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Enhanced method to generate summary with real CSV data extraction and storage
     */
    public SummaryGenerationResult generateSummaryWithDetails(byte[] csvBytes, Long uploadId, String name, String tone, String granularity, Boolean useAI) {
        try {
            parseCsvFromBytes(csvBytes);
            identifyColumns();
            calculateMetrics();

            Map<String, Object> csvMetrics = extractRealMetrics();
            Map<String, Object> campaignData = extractCampaignData();
            Map<String, Object> insights = generateInsights(csvMetrics);

            Map<String, Object> difyInsights = null;
            AiEnhancementResult adapterResult = null;
            AiEnhancementUsage usage = AiEnhancementUsage.empty();
            boolean aiRequested = useAI != null && useAI;
            List<String> responseWarnings = new ArrayList<>();
            List<String> responseErrors = new ArrayList<>();
            AiEnhancementStatus aiStatus = AiEnhancementStatus.FALLBACK;
            String conversationId = null;
            Map<String, Object> aiPayload = Collections.emptyMap();
            UUID difyLogId = null;

            if (aiRequested) {
                System.out.println("AI enhancement requested; loading upload context...");
                ReportUpload uploadContext = reportUploadRepository.findById(uploadId).orElse(null);

                if (uploadContext == null) {
                    System.err.println("Upload context not found for AI enhancement, falling back to legacy insights.");
                    responseWarnings.add("Upload context missing for AI enhancement.");
                } else {
                    AiEnhancementRequest request = AiEnhancementRequest.builder()
                            .metrics(csvMetrics)
                            .campaignData(campaignData)
                            .metricsText(buildMetricsText(csvMetrics))
                            .campaignDataText(buildCampaignDataText(campaignData))
                            .industry(uploadContext.getIndustry())
                            .description(uploadContext.getDescription())
                            .tone(tone)
                            .granularity(granularity)
                            .startDate(uploadContext.getReportingStart())
                            .endDate(uploadContext.getReportingEnd())
                            .userIdentifier(buildUserIdentifier(uploadContext))
                            .organizationId(uploadContext.getOrganizationId())
                            .ownerUserId(uploadContext.getOwnerUserId())
                            .uploadId(uploadId)
                            .summaryName(name)
                            .build();

                    adapterResult = aiEnhancementAdapter.enhance(request);

                    if (adapterResult != null) {
                        aiStatus = adapterResult.getStatus();
                        conversationId = adapterResult.getConversationId();
                        aiPayload = adapterResult.getPayload() != null ? adapterResult.getPayload() : Collections.emptyMap();
                        responseWarnings.addAll(adapterResult.getWarnings());
                        responseErrors.addAll(adapterResult.getErrors());

                        if (adapterResult.getStatus() == AiEnhancementStatus.SUCCESS) {
                            difyInsights = adapterResult.getPayload();
                            usage = adapterResult.getUsage() != null ? adapterResult.getUsage() : AiEnhancementUsage.empty();
                            System.out.println("AI enhancement adapter returned success.");
                        } else if (adapterResult.getStatus() == AiEnhancementStatus.ERROR) {
                            System.err.println("AI enhancement adapter failed: " + adapterResult.getErrors());
                        } else {
                            System.out.println("AI enhancement adapter returned fallback: " + adapterResult.getWarnings());
                        }
                    }

                    persistConversationLog(uploadContext, request, adapterResult, responseWarnings);

                    if (conversationId != null && !conversationId.trim().isEmpty() && aiConversationLogRepository != null) {
                        Optional<AIConversationLog> latestLog = aiConversationLogRepository
                                .findFirstByConversationIdOrderByCreatedAtDesc(conversationId.trim());
                        if (latestLog.isPresent()) {
                            difyLogId = latestLog.get().getId();
                        } else {
                            String warnMessage = "AI conversation log not found for conversationId=" + conversationId
                                    + " when resolving difyLogId.";
                            System.err.println(warnMessage);
                            responseWarnings.add(warnMessage);
                        }
                    }
                }
            } else {
                System.out.println("Skipping AI insights generation (useAI = false)");
            }

            Summary summary = new Summary();
            summary.setUploadId(uploadId);
            summary.setName(name);
            summary.setTone(tone);
            summary.setGranularity(granularity);
            summary.setStatus("COMPLETED");
            summary.setCreatedAt(LocalDateTime.now());
            summary.setGeneratedAt(LocalDateTime.now());
            summary.setTokenCost(usage.getTotalTokens().intValue());

            ObjectMapper objectMapper = new ObjectMapper();
            summary.setCsvMetrics(objectMapper.writeValueAsString(csvMetrics));
            summary.setCampaignData(objectMapper.writeValueAsString(campaignData));
            summary.setInsights(objectMapper.writeValueAsString(insights));
            if (difyInsights != null) {
                summary.setDifyInsights(objectMapper.writeValueAsString(difyInsights));
            }

            String aiText = renderDifyInsightsToText(difyInsights);
            cacheAiInsights(csvBytes, aiText);

            String content = generateContentFromData(csvMetrics, campaignData, insights, difyInsights);
            summary.setContent(content);
            summary.setMetricsSelected(objectMapper.writeValueAsString(csvMetrics));

            return SummaryGenerationResult.builder()
                    .summary(summary)
                    .aiRequested(aiRequested)
                    .aiStatus(aiStatus)
                    .difyLogId(difyLogId)
                    .conversationId(conversationId)
                    .aiPayload(aiPayload)
                    .usage(usage)
                    .warnings(responseWarnings)
                    .errors(responseErrors)
                    .build();

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to generate summary with data: " + e.getMessage());
        }
    }

    public Summary generateSummaryWithData(byte[] csvBytes, Long uploadId, String name, String tone, String granularity, Boolean useAI) {
        return generateSummaryWithDetails(csvBytes, uploadId, name, tone, granularity, useAI).getSummary();
    }

    public String buildAiInsightsText(Map<String, Object> payload) {
        return renderDifyInsightsToText(payload);
    }

    public String buildAiInsightsTextFromJson(String payloadJson) {
        if (payloadJson == null || payloadJson.trim().length() == 0) {
            return null;
        }

        try {
            ObjectMapper mapper = new ObjectMapper();
            @SuppressWarnings("unchecked")
            Map<String, Object> payload = mapper.readValue(payloadJson, Map.class);
            return renderDifyInsightsToText(payload);
        } catch (IOException ex) {
            System.err.println("Failed to parse AI insights JSON: " + ex.getMessage());
            return null;
        }
    }

    private String renderDifyInsightsToText(Map<String, Object> payload) {
        if (payload == null || payload.isEmpty()) {
            return null;
        }

        StringBuilder builder = new StringBuilder();
        appendPayloadSegment(builder, "Recommendations", payload.get("recommendations"));
        appendPayloadSegment(builder, "Analysis", payload.get("insights"));
        appendPayloadSegment(builder, "Note", payload.get("note"));

        String rendered = builder.toString().trim();
        return rendered.isEmpty() ? null : rendered;
    }

    private void appendPayloadSegment(StringBuilder builder, String heading, Object value) {
        String normalized = normalizePayloadValue(value);
        if (normalized == null || normalized.trim().isEmpty()) {
            return;
        }

        if (builder.length() > 0) {
            builder.append("\n\n");
        }

        builder.append(heading).append(":").append("\n");
        builder.append(normalized.trim());
    }

    private String normalizePayloadValue(Object value) {
        if (value == null) {
            return null;
        }

        if (value instanceof CharSequence) {
            return value.toString();
        }

        if (value instanceof Collection) {
            StringBuilder builder = new StringBuilder();
            Iterator<?> iterator = ((Collection<?>) value).iterator();
            while (iterator.hasNext()) {
                Object item = iterator.next();
                String text = normalizePayloadValue(item);
                if (text != null && !text.trim().isEmpty()) {
                    builder.append("• ").append(text.trim());
                    if (iterator.hasNext()) {
                        builder.append('\n');
                    }
                }
            }
            return builder.toString();
        }

        if (value instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<Object, Object> map = (Map<Object, Object>) value;
            StringBuilder builder = new StringBuilder();
            Iterator<Map.Entry<Object, Object>> iterator = map.entrySet().iterator();
            while (iterator.hasNext()) {
                Map.Entry<Object, Object> entry = iterator.next();
                String key = entry.getKey() != null ? entry.getKey().toString() : "";
                String text = normalizePayloadValue(entry.getValue());
                if (text != null && !text.trim().isEmpty()) {
                    if (!key.trim().isEmpty()) {
                        builder.append(key).append(": ");
                    }
                    builder.append(text.trim());
                    if (iterator.hasNext()) {
                        builder.append('\n');
                    }
                }
            }
            return builder.toString();
        }

        return value.toString();
    }

    private void cacheAiInsights(byte[] csvBytes, String aiInsightsText) {
        if (csvBytes == null || aiInsightsText == null) {
            return;
        }

        String trimmed = aiInsightsText.trim();
        if (trimmed.isEmpty()) {
            return;
        }

        String signature = computeCsvSignature(csvBytes);
        if (signature != null) {
            aiInsightsCache.put(signature, trimmed);
        }
    }

    private String getCachedAiInsights(byte[] csvBytes) {
        if (csvBytes == null) {
            return null;
        }
        String signature = computeCsvSignature(csvBytes);
        if (signature == null) {
            return null;
        }
        return aiInsightsCache.get(signature);
    }

    private String resolveAiInsightsForCsv(byte[] csvBytes, String aiInsightsText) {
        if (aiInsightsText != null) {
            String trimmed = aiInsightsText.trim();
            if (trimmed.length() > 0) {
                return trimmed;
            }
        }
        return getCachedAiInsights(csvBytes);
    }

    private String computeCsvSignature(byte[] csvBytes) {
        if (csvBytes == null || csvBytes.length == 0) {
            return null;
        }
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(csvBytes);
            StringBuilder hex = new StringBuilder(hash.length * 2);
            for (int i = 0; i < hash.length; i++) {
                String part = Integer.toHexString(0xff & hash[i]);
                if (part.length() == 1) {
                    hex.append('0');
                }
                hex.append(part);
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 MessageDigest not available", e);
        }
    }

    /**
     * Extract real metrics from CSV data
     */
    private Map<String, Object> extractRealMetrics() {
        Map<String, Object> realMetrics = new LinkedHashMap<>();

        // Calculate overall metrics
        double totalRevenue = 0;
        double totalCost = 0;
        int totalClicks = 0;
        int totalLeads = 0;
        int totalSales = 0;
        int campaignCount = 0;
        double totalRoas = 0;
        int activeCampaigns = 0;

        System.out.println("Headers found: " + headers);
        System.out.println("Total CSV rows to process: " + csvData.size());

        for (Map<String, String> row : csvData) {
            // Skip the "Total" row if it exists
            String nameValue = row.get("Name");
            if (nameValue != null && nameValue.equals("Total")) {
                continue;
            }
            
            campaignCount++;
            
            // Extract values using exact column names from CSV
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

                // Get Sales
                String salesStr = row.get("Sales");
                if (salesStr != null && !salesStr.trim().isEmpty()) {
                    double sales = Double.parseDouble(salesStr.replaceAll("[^0-9.\\-]", ""));
                    totalSales += (int) sales;
                }

                // Get ROAS
                String roasStr = row.get("ROAS");
                if (roasStr != null && !roasStr.trim().isEmpty()) {
                    double roas = Double.parseDouble(roasStr.replaceAll("[^0-9.\\-]", ""));
                    totalRoas += roas;
                }

                // Check if campaign is active
                String status = row.get("Status");
                if (status != null && status.equals("ACTIVE")) {
                    activeCampaigns++;
                }

            } catch (NumberFormatException e) {
                System.out.println("Error parsing row: " + row + " - " + e.getMessage());
            }
        }

        // Calculate derived metrics
        double roas = totalCost > 0 ? totalRevenue / totalCost : 0;
        double cpc = totalClicks > 0 ? totalCost / totalClicks : 0;
        double cpl = totalLeads > 0 ? totalCost / totalLeads : 0;
        double conversionRate = totalClicks > 0 ? (double) totalLeads / totalClicks * 100 : 0;
        double averageRoas = campaignCount > 0 ? totalRoas / campaignCount : 0;

        realMetrics.put("totalRevenue", totalRevenue);
        realMetrics.put("totalCost", totalCost);
        realMetrics.put("totalClicks", totalClicks);
        realMetrics.put("totalLeads", totalLeads);
        realMetrics.put("totalSales", totalSales);
        realMetrics.put("campaignCount", campaignCount);
        realMetrics.put("activeCampaigns", activeCampaigns);
        realMetrics.put("roas", roas);
        realMetrics.put("averageRoas", averageRoas);
        realMetrics.put("cpc", cpc);
        realMetrics.put("cpl", cpl);
        realMetrics.put("conversionRate", conversionRate);
        realMetrics.put("netProfit", totalRevenue - totalCost);

        System.out.println("Extracted metrics: " + realMetrics);

        // Add detailed metrics from metricsSummary
        realMetrics.put("detailedMetrics", metricsSummary);

        return realMetrics;
    }

    private String buildUserIdentifier(ReportUpload uploadContext) {
        Long orgId = uploadContext.getOrganizationId();
        Long ownerId = uploadContext.getOwnerUserId();
        String orgPart = orgId != null ? String.valueOf(orgId) : "unknown";
        String ownerPart = ownerId != null ? String.valueOf(ownerId) : "unknown";
        return "org" + orgPart + "-user" + ownerPart;
    }

    private String buildMetricsText(Map<String, Object> metrics) {
        if (metrics == null || metrics.isEmpty()) {
            return "";
        }
        StringBuilder builder = new StringBuilder();
        metrics.forEach((key, value) -> {
            if (value instanceof Number || value instanceof String) {
                builder.append(key).append(": ").append(value).append("; ");
            }
        });
        return truncate(builder.toString());
    }

    private String buildCampaignDataText(Map<String, Object> campaignData) {
        if (campaignData == null || campaignData.isEmpty()) {
            return "";
        }
        Object topCampaigns = campaignData.get("topCampaigns");
        if (topCampaigns instanceof List) {
            List<?> list = (List<?>) topCampaigns;
            StringBuilder builder = new StringBuilder();
            for (Object item : list) {
                if (item instanceof Map) {
                    Map<?, ?> campaign = (Map<?, ?>) item;
                    Object name = campaign.get("name");
                    Object revenue = campaign.get("revenue");
                    Object cost = campaign.get("cost");
                    builder.append(name).append(" - revenue: ").append(revenue)
                            .append(", cost: ").append(cost).append("; ");
                }
            }
            return truncate(builder.toString());
        }
        return truncate(campaignData.toString());
    }

    private String truncate(String value) {
        if (value == null) {
            return "";
        }
        String trimmed = value.trim();
        return trimmed.length() > 512 ? trimmed.substring(0, 512) + "…" : trimmed;
    }

    private void persistConversationLog(ReportUpload uploadContext,
                                        AiEnhancementRequest request,
                                        AiEnhancementResult result,
                                        List<String> responseWarnings) {
        if (aiConversationLogService == null || result == null) {
            return;
        }

        try {
            AIConversationLog log = AiConversationLogBuilder.buildBase(request);

            Map<String, Object> inputs = new LinkedHashMap<>();
            inputs.put("mode", request.getMode());
            inputs.put("tone", request.getTone());
            inputs.put("granularity", request.getGranularity());
            inputs.put("description", request.getDescription());
            inputs.put("industry", request.getIndustry());
            if (request.getStartDate() != null) {
                inputs.put("startDate", request.getStartDate().toString());
            }
            if (request.getEndDate() != null) {
                inputs.put("endDate", request.getEndDate().toString());
            }
            inputs.put("metrics", request.getMetricsText());
            inputs.put("campaignData", request.getCampaignDataText());

            Map<String, Object> requestPayload = new LinkedHashMap<>();
            requestPayload.put("inputs", inputs);
            requestPayload.put("query", request.getQuery());
            requestPayload.put("user", request.getUserIdentifier());

            Map<String, Object> responsePayload = result.getPayload();
            List<Map<String, Object>> rawEvents = Collections.emptyList();
            if (result.getRawEvents() != null) {
                Object events = result.getRawEvents().get("events");
                if (events instanceof List) {
                    rawEvents = new ArrayList<>((List<Map<String, Object>>) events);
                }
            }

            AiConversationLogBuilder.applyResult(log, result, requestPayload, responsePayload, rawEvents);

            aiConversationLogService.recordConversation(log, rawEvents, usdToAudRate);

        } catch (Exception e) {
            System.err.println("Failed to persist AI conversation log: " + e.getMessage());
            if (responseWarnings != null) {
                responseWarnings.add("AI conversation log persistence failed: " + e.getMessage());
            }
        }
    }

    /**
     * Extract campaign data for display
     */
    private Map<String, Object> extractCampaignData() {
        Map<String, Object> campaignData = new LinkedHashMap<>();
        
        List<Map<String, Object>> topCampaigns = new ArrayList<>();
        List<Map<String, Object>> allCampaigns = new ArrayList<>();

        // Process each campaign (skip the "Total" row)
        for (Map<String, String> row : csvData) {
            String nameValue = row.get("Name");
            if (nameValue == null || nameValue.equals("Total")) {
                continue;
            }
            
            Map<String, Object> campaign = new LinkedHashMap<>();
            
            // Extract campaign name
            String campaignName = nameValue != null ? nameValue : "Unknown Campaign";
            campaign.put("name", campaignName);
            
            // Extract status
            String status = row.get("Status");
            campaign.put("status", status != null ? status : "UNKNOWN");
            
            // Extract numeric metrics using exact column names
            try {
                // Get Clicks
                String clicksStr = row.get("Clicks");
                double clicks = 0;
                if (clicksStr != null && !clicksStr.trim().isEmpty()) {
                    clicks = Double.parseDouble(clicksStr.replaceAll("[^0-9.\\-]", ""));
                }
                campaign.put("clicks", clicks);

                // Get Cost
                String costStr = row.get("Cost");
                double cost = 0;
                if (costStr != null && !costStr.trim().isEmpty()) {
                    cost = Double.parseDouble(costStr.replaceAll("[^0-9.\\-]", ""));
                }
                campaign.put("cost", cost);

                // Get Total Revenue (prefer this over Revenue)
                String revenueStr = row.get("Total Revenue");
                if (revenueStr == null || revenueStr.trim().isEmpty()) {
                    revenueStr = row.get("Revenue");
                }
                double revenue = 0;
                if (revenueStr != null && !revenueStr.trim().isEmpty()) {
                    revenue = Double.parseDouble(revenueStr.replaceAll("[^0-9.\\-]", ""));
                }
                campaign.put("revenue", revenue);

                // Get ROAS
                String roasStr = row.get("ROAS");
                double roas = 0;
                if (roasStr != null && !roasStr.trim().isEmpty()) {
                    roas = Double.parseDouble(roasStr.replaceAll("[^0-9.\\-]", ""));
                } else {
                    roas = cost > 0 ? revenue / cost : 0;
                }
                campaign.put("roas", roas);

                // Get Leads
                String leadsStr = row.get("Leads");
                double leads = 0;
                if (leadsStr != null && !leadsStr.trim().isEmpty()) {
                    leads = Double.parseDouble(leadsStr.replaceAll("[^0-9.\\-]", ""));
                }
                campaign.put("leads", leads);

                // Get New Leads (separate from Leads)
                String newLeadsStr = row.get("New Leads");
                double newLeads = 0;
                if (newLeadsStr != null && !newLeadsStr.trim().isEmpty()) {
                    newLeads = Double.parseDouble(newLeadsStr.replaceAll("[^0-9.\\-]", ""));
                }
                campaign.put("newLeads", newLeads);

                // Get Sales
                String salesStr = row.get("Sales");
                double sales = 0;
                if (salesStr != null && !salesStr.trim().isEmpty()) {
                    sales = Double.parseDouble(salesStr.replaceAll("[^0-9.\\-]", ""));
                }
                campaign.put("sales", sales);

                // Get Calls
                String callsStr = row.get("Calls");
                double calls = 0;
                if (callsStr != null && !callsStr.trim().isEmpty()) {
                    calls = Double.parseDouble(callsStr.replaceAll("[^0-9.\\-]", ""));
                }
                campaign.put("calls", calls);

                // Get Cost per Call (if present) or derive from cost/calls
                String cpcallStr = row.get("Cost per Call");
                double costPerCall = 0;
                if (cpcallStr != null && !cpcallStr.trim().isEmpty()) {
                    costPerCall = Double.parseDouble(cpcallStr.replaceAll("[^0-9.\\-]", ""));
                } else if (calls > 0) {
                    costPerCall = cost / calls;
                }
                campaign.put("costPerCall", costPerCall);

            } catch (NumberFormatException e) {
                System.out.println("Error parsing campaign row: " + row + " - " + e.getMessage());
                // Set defaults
                campaign.put("clicks", 0);
                campaign.put("cost", 0);
                campaign.put("revenue", 0);
                campaign.put("roas", 0);
                campaign.put("leads", 0);
                campaign.put("sales", 0);
            }
            
            allCampaigns.add(campaign);
        }

        // Sort campaigns by revenue and get top performers
        allCampaigns.sort((a, b) -> {
            double revenueA = (Double) a.get("revenue");
            double revenueB = (Double) b.get("revenue");
            return Double.compare(revenueB, revenueA); // Descending order
        });

        // Get top 10 campaigns
        topCampaigns = allCampaigns.stream()
            .limit(10)
            .collect(java.util.stream.Collectors.toList());

        campaignData.put("topCampaigns", topCampaigns);
        campaignData.put("allCampaigns", allCampaigns);
        campaignData.put("totalCampaigns", allCampaigns.size());

        return campaignData;
    }

    /**
     * Generate insights based on extracted metrics
     */
    private Map<String, Object> generateInsights(Map<String, Object> metrics) {
        Map<String, Object> insights = new LinkedHashMap<>();
        List<Map<String, Object>> insightList = new ArrayList<>();

        double roas = (Double) metrics.get("roas");
        double conversionRate = (Double) metrics.get("conversionRate");
        int totalCampaigns = (Integer) metrics.get("campaignCount");
        int activeCampaigns = (Integer) metrics.get("activeCampaigns");
        double totalRevenue = (Double) metrics.get("totalRevenue");
        double totalCost = (Double) metrics.get("totalCost");
        double netProfit = (Double) metrics.get("netProfit");

        // Insight 1: ROAS Performance
        Map<String, Object> roasInsight = new LinkedHashMap<>();
        roasInsight.put("title", "ROAS Performance Analysis");
        if (roas > 2.0) {
            roasInsight.put("description", "Excellent ROAS of " + String.format("%.2fx", roas) + " indicates strong campaign performance and profitable ad spend");
            roasInsight.put("severity", "positive");
        } else if (roas > 1.0) {
            roasInsight.put("description", "ROAS of " + String.format("%.2fx", roas) + " shows positive returns but suggests room for optimization");
            roasInsight.put("severity", "warning");
        } else {
            roasInsight.put("description", "ROAS of " + String.format("%.2fx", roas) + " indicates campaigns are losing money and require immediate attention");
            roasInsight.put("severity", "error");
        }
        insightList.add(roasInsight);

        // Insight 2: Campaign Portfolio Management
        Map<String, Object> portfolioInsight = new LinkedHashMap<>();
        portfolioInsight.put("title", "Campaign Portfolio Analysis");
        double activePercentage = totalCampaigns > 0 ? (double) activeCampaigns / totalCampaigns * 100 : 0;
        if (activePercentage > 80) {
            portfolioInsight.put("description", totalCampaigns + " total campaigns with " + activeCampaigns + " active (" + String.format("%.0f%%", activePercentage) + "). High activity level suggests good campaign management");
            portfolioInsight.put("severity", "positive");
        } else if (activePercentage > 50) {
            portfolioInsight.put("description", totalCampaigns + " total campaigns with " + activeCampaigns + " active (" + String.format("%.0f%%", activePercentage) + "). Moderate activity level");
            portfolioInsight.put("severity", "info");
        } else {
            portfolioInsight.put("description", totalCampaigns + " total campaigns with only " + activeCampaigns + " active (" + String.format("%.0f%%", activePercentage) + "). Consider reactivating paused campaigns");
            portfolioInsight.put("severity", "warning");
        }
        insightList.add(portfolioInsight);

        // Insight 3: Revenue Performance
        Map<String, Object> revenueInsight = new LinkedHashMap<>();
        revenueInsight.put("title", "Revenue Performance Analysis");
        if (netProfit > 0) {
            revenueInsight.put("description", "Positive net profit of $" + String.format("%.2f", netProfit) + " from $" + String.format("%.2f", totalRevenue) + " revenue indicates profitable operations");
            revenueInsight.put("severity", "positive");
        } else if (netProfit == 0) {
            revenueInsight.put("description", "Break-even performance with $" + String.format("%.2f", totalRevenue) + " revenue matching $" + String.format("%.2f", totalCost) + " costs");
            revenueInsight.put("severity", "info");
        } else {
            revenueInsight.put("description", "Negative net profit of $" + String.format("%.2f", netProfit) + " indicates campaigns are losing money despite $" + String.format("%.2f", totalRevenue) + " in revenue");
            revenueInsight.put("severity", "error");
        }
        insightList.add(revenueInsight);

        // Insight 4: Conversion Performance
        if (conversionRate > 0) {
            Map<String, Object> conversionInsight = new LinkedHashMap<>();
            conversionInsight.put("title", "Conversion Rate Analysis");
            if (conversionRate > 10) {
                conversionInsight.put("description", "Strong conversion rate of " + String.format("%.1f%%", conversionRate) + " indicates effective targeting and campaign optimization");
                conversionInsight.put("severity", "positive");
            } else if (conversionRate > 5) {
                conversionInsight.put("description", "Moderate conversion rate of " + String.format("%.1f%%", conversionRate) + " suggests good performance with room for improvement");
                conversionInsight.put("severity", "info");
            } else {
                conversionInsight.put("description", "Low conversion rate of " + String.format("%.1f%%", conversionRate) + " suggests targeting or creative optimization opportunities");
                conversionInsight.put("severity", "warning");
            }
            insightList.add(conversionInsight);
        }

        insights.put("insights", insightList);
        insights.put("generatedAt", LocalDateTime.now().toString());
        insights.put("totalInsights", insightList.size());

        return insights;
    }

    /**
     * Generate content based on real data and Dify insights
     */
    private String generateContentFromData(Map<String, Object> metrics, Map<String, Object> campaignData, Map<String, Object> insights, Map<String, Object> difyInsights) {
        StringBuilder content = new StringBuilder();
        
        double totalRevenue = (Double) metrics.get("totalRevenue");
        double totalCost = (Double) metrics.get("totalCost");
        int totalClicks = (Integer) metrics.get("totalClicks");
        int totalLeads = (Integer) metrics.get("totalLeads");
        int totalSales = (Integer) metrics.get("totalSales");
        int activeCampaigns = (Integer) metrics.get("activeCampaigns");
        double roas = (Double) metrics.get("roas");
        int campaignCount = (Integer) metrics.get("campaignCount");
        double netProfit = (Double) metrics.get("netProfit");

        content.append("## Executive Summary\n\n");
        content.append("This comprehensive analysis covers ").append(totalClicks).append(" clicks ");
        content.append("across ").append(campaignCount).append(" campaigns (").append(activeCampaigns).append(" active) with a total spend of ");
        content.append("$").append(String.format("%.2f", totalCost)).append(", generating ");
        content.append("$").append(String.format("%.2f", totalRevenue)).append(" in revenue.\n\n");
        
        content.append("### Key Performance Highlights\n");
        content.append("- **Overall ROAS:** ").append(String.format("%.2fx", roas)).append("\n");
        content.append("- **Total Leads Generated:** ").append(totalLeads).append("\n");
        content.append("- **Total Sales:** ").append(totalSales).append("\n");
        content.append("- **Net Profit:** $").append(String.format("%.2f", netProfit)).append("\n");
        content.append("- **Average CPC:** $").append(String.format("%.2f", (Double) metrics.get("cpc"))).append("\n");
        content.append("- **Conversion Rate:** ").append(String.format("%.1f%%", (Double) metrics.get("conversionRate"))).append("\n");
        content.append("- **Active Campaigns:** ").append(activeCampaigns).append(" out of ").append(campaignCount).append(" (").append(String.format("%.0f%%", campaignCount > 0 ? (double) activeCampaigns / campaignCount * 100 : 0)).append(")\n\n");

        // Add Dify AI Insights section
        content.append("## AI-Powered Insights & Recommendations\n\n");
        if (difyInsights != null && difyInsights.containsKey("recommendations")) {
            Object recommendations = difyInsights.get("recommendations");
            if (recommendations instanceof Map) {
                Map<String, Object> recMap = (Map<String, Object>) recommendations;
                for (Map.Entry<String, Object> entry : recMap.entrySet()) {
                    content.append("### ").append(entry.getKey().replace("_", " ").toUpperCase()).append("\n");
                    content.append("- ").append(entry.getValue().toString()).append("\n\n");
                }
            }
        }
        
        if (difyInsights != null && difyInsights.containsKey("insights")) {
            Object insightsObj = difyInsights.get("insights");
            if (insightsObj != null) {
                content.append("### Additional AI Analysis\n");
                content.append(insightsObj.toString()).append("\n\n");
            }
        }
        
        if (difyInsights != null && difyInsights.containsKey("note")) {
            content.append("**Note:** ").append(difyInsights.get("note")).append("\n\n");
        }

        // Add performance assessment
        if (netProfit > 0) {
            content.append("### Performance Assessment\n");
            content.append("The campaign portfolio shows **profitable performance** with positive net profit. ");
            if (roas > 2.0) {
                content.append("The strong ROAS indicates excellent campaign optimization and efficient ad spend.");
            } else if (roas > 1.0) {
                content.append("The positive ROAS shows good performance with potential for further optimization.");
            } else {
                content.append("While profitable overall, the low ROAS suggests some campaigns may need optimization.");
            }
        } else if (netProfit == 0) {
            content.append("### Performance Assessment\n");
            content.append("The campaign portfolio shows **break-even performance** with revenue matching costs. ");
            content.append("This indicates the need for optimization to achieve profitability.");
        } else {
            content.append("### Performance Assessment\n");
            content.append("The campaign portfolio shows **negative performance** with losses exceeding revenue. ");
            content.append("Immediate optimization is required to improve campaign efficiency and reduce costs.");
        }

        return content.toString();
    }

}
