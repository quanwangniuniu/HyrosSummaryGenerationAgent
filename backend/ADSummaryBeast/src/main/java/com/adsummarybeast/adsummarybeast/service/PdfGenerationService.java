package com.adsummarybeast.adsummarybeast.service;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvException;
import org.jfree.chart.axis.CategoryAxis;
import org.jfree.chart.axis.CategoryLabelPositions;
import org.jfree.chart.labels.ItemLabelAnchor;
import org.jfree.chart.labels.ItemLabelPosition;
import org.jfree.chart.labels.StandardCategoryItemLabelGenerator;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.BoxAndWhiskerRenderer;
import org.jfree.chart.renderer.category.StandardBarPainter;
import org.jfree.chart.renderer.xy.XYItemRenderer;
import org.jfree.chart.ui.TextAnchor;
import org.jfree.data.xy.XYSeriesCollection;
import org.springframework.stereotype.Service;
import org.jfree.data.statistics.DefaultBoxAndWhiskerCategoryDataset;
import java.io.ByteArrayOutputStream;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.*;

import org.jfree.chart.*;
import org.jfree.chart.plot.*;
import org.jfree.data.category.DefaultCategoryDataset;
import java.awt.Color;
import java.util.*;
import java.io.File;

import com.itextpdf.text.pdf.draw.LineSeparator;


import java.io.FileOutputStream;
import java.time.LocalDateTime;
import java.util.List;
import com.adsummarybeast.adsummarybeast.model.Summary;
import java.util.stream.Collectors;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.XYPlot;
import org.jfree.data.xy.XYSeries;


@Service
public class PdfGenerationService {

    private final DifyService difyService;

    public PdfGenerationService(DifyService difyService) {
        this.difyService = difyService;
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
//    private void parseCsvFile(String filePath) throws IOException, CsvException {
//        csvData.clear();
//        headers.clear();
//
//        try (CSVReader reader = new CSVReader(
//                new InputStreamReader(new FileInputStream(filePath), StandardCharsets.UTF_8))) {
//
//            List<String[]> allRows = reader.readAll();
//            if (allRows == null || allRows.isEmpty()) {
//                throw new IOException("CSV file is empty or unreadable: " + filePath);
//            }
//
//            headers.addAll(Arrays.asList(allRows.get(0)));
//            for (int i = 1; i < allRows.size(); i++) {
//                String[] row = allRows.get(i);
//                Map<String, String> rowMap = new LinkedHashMap<>();
//
//                for (int j = 0; j < headers.size(); j++) {
//                    String value = (j < row.length) ? row[j] : "";
//                    rowMap.put(headers.get(j), value);
//                }
//
//                // Skip empty rows
//                if (rowMap.values().stream().allMatch(String::isEmpty)) continue;
//
//                csvData.add(rowMap);
//            }
//
//            System.out.println("CSV parsed successfully: " + csvData.size() + " rows, columns: " + headers);
//        }
//    }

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
            // Step 1. Skip ID-like columns (before processing)
            if (header.toLowerCase().contains("id")) {
                System.out.println("Skipping ID column during metrics calculation: " + header);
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

            // Step 2. Compute metrics (Sum, Avg, Min, Max)
            Map<String, Object> stats = new LinkedHashMap<>();
            double sum = values.stream().mapToDouble(Double::doubleValue).sum();
            double avg = sum / values.size();

            stats.put("Count", values.size());
            stats.put("Sum", String.format("%.2f", sum));
            stats.put("Average", String.format("%.2f", avg));

            metricsSummary.put(header, stats);
        }

        System.out.println("Metrics summary calculated (ID columns filtered out):");
        for (String key : metricsSummary.keySet()) {
            System.out.println("  " + key);
        }
    }


    private LinkedHashMap<String, Double> extractTop10(
            List<Map<String, String>> csvData,
            List<String> headers,
            String targetColumn
    ) {
        LinkedHashMap<String, Double> top10 = new LinkedHashMap<>();

        if (csvData == null || csvData.isEmpty() || headers == null || headers.isEmpty()) {
            System.err.println("extractTop10: No valid value");
            return top10;
        }

        // 检查目标列是否存在
        if (!headers.contains(targetColumn)) {
            System.err.println("Didn't find ：" + targetColumn);
            return top10;
        }

        String nameKey = headers.get(0);
        List<Map.Entry<String, Double>> pairs = new ArrayList<>();

        for (Map<String, String> row : csvData) {
            if (row.containsKey(nameKey) && row.containsKey(targetColumn)) {
                String name = row.get(nameKey);
                String valueStr = row.get(targetColumn);

                try {
                    double value = Double.parseDouble(valueStr);
                    pairs.add(new AbstractMap.SimpleEntry<>(name, value));
                } catch (NumberFormatException ignored) {
                }
            }
        }

        if (pairs.isEmpty()) {
            System.err.println("Column " + targetColumn + " do not have vaild value");
            return top10;
        }

        pairs.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));
        pairs.stream().limit(10).forEach(e -> top10.put(e.getKey(), e.getValue()));

        System.out.println("Top10 for " + targetColumn + ": " + top10);
        return top10;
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

        System.out.println("Cover page added successfully.");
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

        System.out.println("Key Metrics section added successfully (clean data).");
    }

    /**
     * Add AI Insights section to the PDF report
     */

    private void addBarChartForMetric(Document document, String metricName,
                                      LinkedHashMap<String, Double> top10Data) throws Exception {
//        System.out.println("\n===== Data used for metric: " + metricName + " =====");
//        if (top10Data == null || top10Data.isEmpty()) {
//            System.out.println("No valid numeric data found for " + metricName);
//        } else {
//            for (Map.Entry<String, Double> entry : top10Data.entrySet()) {
//                System.out.printf("%-20s : %.4f%n", entry.getKey(), entry.getValue());
//            }
//        }
//        System.out.println("=========================================\n");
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
        for (Map.Entry<String, Double> entry : top10Data.entrySet()) {
            dataset.addValue(entry.getValue(), "Value", entry.getKey());
        }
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

        CategoryAxis xAxis = plot.getDomainAxis();
        xAxis.setCategoryLabelPositions(CategoryLabelPositions.createUpRotationLabelPositions(Math.PI / 4));
        xAxis.setCategoryMargin(0.05);

        BarRenderer renderer = (BarRenderer) plot.getRenderer();
        renderer.setMaximumBarWidth(0.08);
        renderer.setItemMargin(0.0);
        renderer.setBarPainter(new StandardBarPainter());
        renderer.setShadowVisible(false);
        renderer.setSeriesPaint(0, new Color(52, 152, 219));
        renderer.setDefaultItemLabelGenerator(new StandardCategoryItemLabelGenerator());
        renderer.setDefaultItemLabelsVisible(true);
        renderer.setDefaultPositiveItemLabelPosition(
                new ItemLabelPosition(ItemLabelAnchor.OUTSIDE12, TextAnchor.BASELINE_CENTER));
        renderer.setDefaultItemLabelFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 12));
        chart.getTitle().setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 16));

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ChartUtils.writeChartAsPNG(out, chart, 1400, 600);

        Image image = Image.getInstance(out.toByteArray());
        image.scaleToFit(500, 300);
        image.setAlignment(Element.ALIGN_CENTER);
        document.add(image);

        System.out.println("Bar Chart generated for metric: " + metricName);
    }



    private boolean addBoxChartForMetric(Document document, String metricName) throws Exception {
        List<Double> values = csvData.stream()
                .filter(row -> !row.getOrDefault("Name", "").toLowerCase().contains("total"))
                .map(row -> row.get(metricName))
                .filter(Objects::nonNull)
                .map(v -> v.replaceAll("[^0-9.\\-]", ""))
                .filter(s -> s.matches("-?\\d+(\\.\\d+)?"))
                .map(Double::parseDouble)
                .sorted()
                .collect(Collectors.toList());

        if (values.size() < 5) {
            System.out.println("Skipping " + metricName + " (too few numeric samples: " + values.size() + ")");
            return false;
        }

        double min = values.get(0);
        double q1 = values.get(values.size() / 4);
        double median = values.get(values.size() / 2);
        double q3 = values.get(values.size() * 3 / 4);
        double max = values.get(values.size() - 1);
        double range = max - min;
        double iqr = q3 - q1;

        if (range < 1e-6 || iqr < 1e-8) {
            System.out.println("Skipping " + metricName + " (insufficient variation)");
            return false;
        }

        double lowerBound = q1 - 1.5 * iqr;
        double upperBound = q3 + 1.5 * iqr;
        List<Double> outliers = values.stream()
                .filter(v -> v < lowerBound || v > upperBound)
                .collect(Collectors.toList());

        System.out.println("\n===== Box Chart Data for " + metricName + " =====");
        System.out.println("All numeric values (" + values.size() + "): " + values);
        System.out.printf("Min: %.6f, Q1: %.6f, Median: %.6f, Q3: %.6f, Max: %.6f%n",
                min, q1, median, q3, max);
        System.out.printf("IQR: %.6f  →  Normal range: [%.6f, %.6f]%n", iqr, lowerBound, upperBound);
        if (outliers.isEmpty())
            System.out.println("No outliers detected.");
        else
            System.out.println("Outliers (" + outliers.size() + "): " + outliers);
        System.out.println("=========================================\n");

        Paragraph title = new Paragraph("Box Plot - Distribution of " + metricName,
                new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 16,
                        com.itextpdf.text.Font.BOLD, BaseColor.BLACK));
        title.setSpacingAfter(10f);
        document.add(title);

        Paragraph intro = new Paragraph(
                "This box plot shows the distribution of values for " + metricName +
                        ", including minimum, first quartile (Q1), median, third quartile (Q3), and maximum values. " +
                        "Outliers are shown as individual points beyond the whiskers.",
                new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 12));
        intro.setAlignment(Element.ALIGN_JUSTIFIED);
        intro.setSpacingAfter(15f);
        document.add(intro);

        DefaultBoxAndWhiskerCategoryDataset dataset = new DefaultBoxAndWhiskerCategoryDataset();
        dataset.add(values, "Value", metricName);

        JFreeChart chart = ChartFactory.createBoxAndWhiskerChart(
                "Distribution of " + metricName,
                "Metric",
                "Value",
                dataset,
                false);

        CategoryPlot plot = (CategoryPlot) chart.getPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setRangeGridlinePaint(Color.GRAY);

        BoxAndWhiskerRenderer renderer = (BoxAndWhiskerRenderer) plot.getRenderer();
        renderer.setFillBox(true);
        renderer.setSeriesPaint(0, new Color(46, 204, 113));
        renderer.setMeanVisible(true);
        renderer.setMedianVisible(true);
        renderer.setUseOutlinePaintForWhiskers(true);
        renderer.setMaximumBarWidth(0.15);

        chart.getTitle().setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 16));

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ChartUtils.writeChartAsPNG(out, chart, 900, 500);

        Image image = Image.getInstance(out.toByteArray());
        image.scaleToFit(500, 300);
        image.setAlignment(Element.ALIGN_CENTER);
        document.add(image);

        System.out.println("Box Chart generated for metric: " + metricName);
        return true;
    }



    private boolean addScatterPlotForMetric(Document document, String metricName) throws Exception {
        String xColumn = numericColumns.stream()
                .filter(col -> !col.equals(metricName))
                .findFirst()
                .orElse(null);

        if (xColumn == null) {
            System.out.println("Skipping " + metricName + " (no other numeric column for scatter comparison)");
            return false;
        }

        List<double[]> points = csvData.stream()
                .filter(row -> {
                    String name = row.getOrDefault("Name", "").toLowerCase();
                    return !name.contains("total") && !name.contains("summary") && !name.contains("overall");
                })
                .map(row -> {
                    try {
                        double x = Double.parseDouble(row.get(xColumn).replaceAll("[^0-9.\\-]", ""));
                        double y = Double.parseDouble(row.get(metricName).replaceAll("[^0-9.\\-]", ""));
                        return new double[]{x, y};
                    } catch (Exception e) {
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());


        if (points.size() < 5) {
            System.out.println("Skipping " + metricName + " (too few valid points: " + points.size() + ")");
            return false;
        }

        double minX = points.stream().mapToDouble(p -> p[0]).min().orElse(0);
        double maxX = points.stream().mapToDouble(p -> p[0]).max().orElse(0);
        double minY = points.stream().mapToDouble(p -> p[1]).min().orElse(0);
        double maxY = points.stream().mapToDouble(p -> p[1]).max().orElse(0);

        double rangeX = maxX - minX;
        double rangeY = maxY - minY;

        if (rangeX < 1e-9 || rangeY < 1e-9) {
            System.out.println("Skipping " + metricName + " (insufficient variation for scatter plot)");
            return false;
        }

//        System.out.println("\n===== Scatter Plot Data for " + metricName + " vs " + xColumn + " =====");
//        System.out.println("Valid pairs: " + points.size());
//        System.out.printf("X range: %.6f → %.6f (Δ=%.6f)%n", minX, maxX, rangeX);
//        System.out.printf("Y range: %.6f → %.6f (Δ=%.6f)%n", minY, maxY, rangeY);
//        System.out.println("=========================================\n");

        Paragraph title = new Paragraph("Scatter Plot - " + xColumn + " vs " + metricName,
                new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 16,
                        com.itextpdf.text.Font.BOLD, BaseColor.BLACK));
        title.setSpacingAfter(10f);
        document.add(title);

        Paragraph intro = new Paragraph(
                "This scatter plot illustrates the relationship between " + xColumn + " and " + metricName +
                        ". Each point represents one record from the dataset.",
                new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 12));
        intro.setAlignment(Element.ALIGN_JUSTIFIED);
        intro.setSpacingAfter(15f);
        document.add(intro);

        XYSeries series = new XYSeries(metricName);
        for (double[] p : points) series.add(p[0], p[1]);

        XYSeriesCollection dataset = new XYSeriesCollection();
        dataset.addSeries(series);

        JFreeChart chart = ChartFactory.createScatterPlot(
                "Scatter Plot: " + xColumn + " vs " + metricName,
                xColumn,
                metricName,
                dataset
        );

        XYPlot plot = (XYPlot) chart.getPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setDomainGridlinePaint(Color.GRAY);
        plot.setRangeGridlinePaint(Color.GRAY);

        XYItemRenderer renderer = plot.getRenderer();
        renderer.setSeriesPaint(0, new Color(255, 0, 0));
        renderer.setDefaultItemLabelFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 10));

        chart.getTitle().setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 16));

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ChartUtils.writeChartAsPNG(out, chart, 900, 500);

        Image image = Image.getInstance(out.toByteArray());
        image.scaleToFit(500, 300);
        image.setAlignment(Element.ALIGN_CENTER);
        document.add(image);

        System.out.println("Scatter plot generated for metric: " + metricName);
        return true;
    }



    private void addCsvTableSection(Document document) throws Exception {
        Paragraph title = new Paragraph("Full CSV Table", new Font(Font.FontFamily.HELVETICA, 16, Font.BOLD));
        title.setSpacingAfter(10);
        document.add(title);

        PdfPTable table = new PdfPTable(headers.size());
        table.setWidthPercentage(100);

        float[] columnWidths = new float[headers.size()];
        for (int i = 0; i < headers.size(); i++) {
            if (i == 0) columnWidths[i] = 3.0f;
            else columnWidths[i] = 1.5f;
        }
        table.setWidths(columnWidths);

        Font headerFont = new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD, BaseColor.BLACK);
        Font cellFont = new Font(Font.FontFamily.HELVETICA, 10);

        for (String header : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(header, headerFont));
            cell.setBackgroundColor(new BaseColor(211, 211, 211));
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            table.addCell(cell);
        }

        for (Map<String, String> row : csvData) {
            for (int i = 0; i < headers.size(); i++) {
                String header = headers.get(i);
                String cellValue = row.getOrDefault(header, "");
                if ((i == 0 || header.toLowerCase().contains("id")) && cellValue.length() > 10) {
                    cellValue = cellValue.substring(0, 10) + "...";
                }

                PdfPCell cell = new PdfPCell(new Phrase(cellValue, cellFont));
                cell.setHorizontalAlignment(Element.ALIGN_LEFT);
                table.addCell(cell);
            }
        }

        document.add(table);
    }

    private void addMenuSection(Document document) throws Exception {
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



    public byte[] generatePdfReportFromBytes(
            byte[] csvBytes,
            Long uploadId,
            String reportName,
            String reportType
    )  {
        try {
            parseCsvFromBytes(csvBytes);
            identifyColumns();
            calculateMetrics();

            String outputDir = "/generated_reports";
            File dir = new File(outputDir).getCanonicalFile();
            new File(outputDir).mkdirs();

            String timestamp = LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"));

//            File reportFile = new File(outputDir, "Report_"
//                    + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"))
//                    + ".pdf");
//
//            String outputPath = reportFile.getCanonicalPath();

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            Document document = new Document(PageSize.A4, 50, 50, 50, 50);
            PdfWriter writer = PdfWriter.getInstance(document, outputStream);
            writer.setPageEvent(new PageNumberEvent());
            document.open();

            addCoverPage(document);
            addMenuSection(document);
            document.newPage();

            addExecutiveSummary(document);
            document.newPage();

            Paragraph barSection = new Paragraph("Section 1: Bar Charts ",
                    new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 20,
                            com.itextpdf.text.Font.BOLD, BaseColor.BLACK));
            barSection.setSpacingAfter(15f);
            document.add(barSection);

            LinkedHashMap<String, Double> top10Cost = extractTop10(csvData, headers, "Cost");
            System.out.println(top10Cost);

            for (String metric : numericColumns) {
                LinkedHashMap<String, Double> top10 = extractTop10(csvData, headers, metric);

                if (!top10.isEmpty()) {
                    addBarChartForMetric(document, metric, top10);
                } else {
                    System.out.println(metric + " No valid value");
                }
            }


            Paragraph boxSection = new Paragraph("Section 2: Box Charts (Distribution by Metric)",
                    new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 20,
                            com.itextpdf.text.Font.BOLD, BaseColor.BLACK));
            boxSection.setSpacingAfter(15f);
            document.add(boxSection);

            for (String metric : numericColumns) {
                boolean drawn = addBoxChartForMetric(document, metric);
                if (drawn) {

                    document.newPage();
                } else {
                    System.out.println("Skipped " + metric + " (not plotted)");
                }
            }



            Paragraph scatterSection = new Paragraph("Section 3: Scatter Plots (Metric Correlations)",
                    new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 20,
                            com.itextpdf.text.Font.BOLD, BaseColor.BLACK));
            scatterSection.setSpacingAfter(15f);
            document.add(scatterSection);

            for (String metric : numericColumns) {
                boolean drawn = addScatterPlotForMetric(document, metric);
                if (drawn) {
                    document.newPage();
                } else {
                    System.out.println("Skipped scatter for " + metric);
                }
            }


            document.newPage();
            addCsvTableSection(document);

            System.out.println("All grouped chart sections generated successfully.");

            document.close();

            System.out.println("PDF generated successfully in memory, size: " + outputStream.size() + " bytes");

            return outputStream.toByteArray();

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }



    private static class PageNumberEvent extends PdfPageEventHelper {

        private final Font footerFont = new Font(Font.FontFamily.HELVETICA, 9, Font.ITALIC, BaseColor.GRAY);

        @Override
        public void onEndPage(PdfWriter writer, Document document) {
            PdfContentByte cb = writer.getDirectContent();
            Phrase footer = new Phrase(String.format("Page %d", writer.getPageNumber()), footerFont);

            ColumnText.showTextAligned(
                    cb,
                    Element.ALIGN_RIGHT,
                    footer,
                    document.right() - 10,
                    document.bottom() - 10,
                    0
            );
        }
    }

}