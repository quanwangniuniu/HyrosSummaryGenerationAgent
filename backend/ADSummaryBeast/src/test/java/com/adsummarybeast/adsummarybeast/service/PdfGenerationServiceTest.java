package com.adsummarybeast.adsummarybeast.service;

import com.itextpdf.text.Document;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayInputStream;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class PdfGenerationServiceTest {

    @InjectMocks
    private PdfGenerationService pdfService;

    private byte[] validCsvBytes;
    private byte[] invalidCsvBytes;

    @BeforeEach
    void setUp() {
        String csv = "Name,Cost,Revenue\nA,100,200\nB,50,150\nC,75,300";
        validCsvBytes = csv.getBytes(StandardCharsets.UTF_8);

        String badCsv = "Name|Cost|Revenue";
        invalidCsvBytes = badCsv.getBytes(StandardCharsets.UTF_8);
    }

    @Test
    void testGeneratePdfReportFromBytes_success() {
        byte[] result = pdfService.generatePdfReportFromBytes(validCsvBytes, 1L, "TestReport", "Performance");
        assertNotNull(result, "Pdf should not be null");
        assertTrue(result.length > 500, "PDF should be greater than 500");
    }

    @Test
    void testGeneratePdfReportFromBytes_emptyBytes() {
        byte[] result = pdfService.generatePdfReportFromBytes(new byte[0], 1L, "EmptyReport", "Performance");
        assertNull(result, "Empty csv should return null");
    }

    @Test
    void testGeneratePdfReportFromBytes_invalidCsv() {
        byte[] result = pdfService.generatePdfReportFromBytes(invalidCsvBytes, 1L, "InvalidCSV", "Performance");
        assertNotNull(result, "PDF should be generated even input is unvalid");
        assertTrue(result.length > 100, "PDF should be greater than 100");
    }
    @SuppressWarnings("unchecked")
    @Test
    void testParseCsvFromBytes_NormalCsv() throws Exception {
        String csv = "Name,Cost,Revenue\nA,100,200\nB,50,150\n";
        byte[] csvBytes = csv.getBytes(StandardCharsets.UTF_8);

        Method method = PdfGenerationService.class.getDeclaredMethod("parseCsvFromBytes", byte[].class);
        method.setAccessible(true);
        method.invoke(pdfService, (Object) csvBytes);

        Field headersField = PdfGenerationService.class.getDeclaredField("headers");
        headersField.setAccessible(true);
        List<String> headers = (List<String>) headersField.get(pdfService);

        Field dataField = PdfGenerationService.class.getDeclaredField("csvData");
        dataField.setAccessible(true);
        List<Map<String, String>> csvData = (List<Map<String, String>>) dataField.get(pdfService);

        assertEquals(Arrays.asList("Name", "Cost", "Revenue"), headers);
        assertEquals(2, csvData.size());
        assertEquals("A", csvData.get(0).get("Name"));
        assertEquals("200", csvData.get(0).get("Revenue"));
    }

    @Test
    void testParseCsvFromBytes_EmptyInput() throws Exception {
        byte[] emptyBytes = new byte[0];
        Method method = PdfGenerationService.class.getDeclaredMethod("parseCsvFromBytes", byte[].class);
        method.setAccessible(true);

        Exception e = assertThrows(Exception.class, () -> method.invoke(pdfService, (Object) emptyBytes));
        assertNotNull(e.getCause(), "Should throw an exception");
    }

    @SuppressWarnings("unchecked")
    @Test
    void testParseCsvFromBytes_MissingValues() throws Exception {
        String csv = "Name,Cost,Revenue\nA,100\nB,50,150\n";
        byte[] csvBytes = csv.getBytes(StandardCharsets.UTF_8);

        Method method = PdfGenerationService.class.getDeclaredMethod("parseCsvFromBytes", byte[].class);
        method.setAccessible(true);
        method.invoke(pdfService, (Object) csvBytes);

        Field dataField = PdfGenerationService.class.getDeclaredField("csvData");
        dataField.setAccessible(true);
        List<Map<String, String>> csvData = (List<Map<String, String>>) dataField.get(pdfService);

        assertEquals("", csvData.get(0).get("Revenue"), "Empty string should be used to fill");
        assertEquals("150", csvData.get(1).get("Revenue"), "Shuold be able to parse");
    }

    @SuppressWarnings("unchecked")
    @Test
    void testParseCsvFromBytes_WithEmptyLine() throws Exception {
        String csv = "Name,Cost,Revenue\nA,100,200\n\nB,50,150\n";
        byte[] csvBytes = csv.getBytes(StandardCharsets.UTF_8);

        Method method = PdfGenerationService.class.getDeclaredMethod("parseCsvFromBytes", byte[].class);
        method.setAccessible(true);
        method.invoke(pdfService, (Object) csvBytes);

        Field dataField = PdfGenerationService.class.getDeclaredField("csvData");
        dataField.setAccessible(true);
        List<Map<String, String>> csvData = (List<Map<String, String>>) dataField.get(pdfService);

        assertEquals(2, csvData.size(), "Should be ignored");
        assertEquals("B", csvData.get(1).get("Name"));
        assertEquals("150", csvData.get(1).get("Revenue"));
    }

    @Test
    void testAddBoxChartForMetric_NormalData() throws Exception {
        Method method = PdfGenerationService.class.getDeclaredMethod(
                "addBoxChartForMetric",
                com.itextpdf.text.Document.class,
                String.class);
        method.setAccessible(true);

        com.itextpdf.text.Document document = org.mockito.Mockito.mock(com.itextpdf.text.Document.class);

        Field csvField = PdfGenerationService.class.getDeclaredField("csvData");
        csvField.setAccessible(true);
        List<Map<String, String>> csvData = new ArrayList<>();
        for (int i = 1; i <= 6; i++) {
            Map<String, String> row = new HashMap<>();
            row.put("Name", "Row" + i);
            row.put("Revenue", String.valueOf(i * 10));
            csvData.add(row);
        }
        csvField.set(pdfService, csvData);

        Object result = method.invoke(pdfService, document, "Revenue");
        assertTrue((Boolean) result, "Should return true");
    }

    @Test
    void testAddBoxChartForMetric_TooFewSamples() throws Exception {
        Method method = PdfGenerationService.class.getDeclaredMethod(
                "addBoxChartForMetric",
                com.itextpdf.text.Document.class,
                String.class);
        method.setAccessible(true);

        com.itextpdf.text.Document document = org.mockito.Mockito.mock(com.itextpdf.text.Document.class);

        Field csvField = PdfGenerationService.class.getDeclaredField("csvData");
        csvField.setAccessible(true);
        List<Map<String, String>> csvData = new ArrayList<>();
        for (int i = 1; i <= 3; i++) {
            Map<String, String> row = new HashMap<>();
            row.put("Name", "Item" + i);
            row.put("Revenue", String.valueOf(i * 5));
            csvData.add(row);
        }
        csvField.set(pdfService, csvData);

        Object result = method.invoke(pdfService, document, "Revenue");
        assertFalse((Boolean) result, "Should return false");
    }

    @Test
    void testAddBoxChartForMetric_NoVariation() throws Exception {
        Method method = PdfGenerationService.class.getDeclaredMethod(
                "addBoxChartForMetric",
                com.itextpdf.text.Document.class,
                String.class);
        method.setAccessible(true);

        com.itextpdf.text.Document document = org.mockito.Mockito.mock(com.itextpdf.text.Document.class);

        Field csvField = PdfGenerationService.class.getDeclaredField("csvData");
        csvField.setAccessible(true);
        List<Map<String, String>> csvData = new ArrayList<>();
        for (int i = 0; i < 6; i++) {
            Map<String, String> row = new HashMap<>();
            row.put("Name", "Static");
            row.put("Revenue", "100");
            csvData.add(row);
        }
        csvField.set(pdfService, csvData);

        Object result = method.invoke(pdfService, document, "Revenue");
        assertFalse((Boolean) result, "Should return false");
    }

}
