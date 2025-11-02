package com.adsummarybeast.adsummarybeast;

import com.adsummarybeast.adsummarybeast.service.SummaryGenerationService;
import com.adsummarybeast.adsummarybeast.service.DifyService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.io.File;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class ReportSummaryServiceTest {

    // @Test
    // public void testGenerateReportFromCsv() {
    //     SummaryGenerationService service = new SummaryGenerationService();

    //     String csvPath = "src/test/resources/test.csv";
    //     String pdfPath = service.generateReportFromCSV(csvPath);

    //     System.out.println("CSV file used: " + csvPath);
    //     System.out.println("PDF generated at: " + pdfPath);

    //     assertTrue(pdfPath != null && !pdfPath.isEmpty(), "PDF path returned null or empty");
    //     File file = new File(pdfPath);
    //     assertTrue(file.exists() && file.length() > 0,
    //             "PDF file not generated or is empty at: " + file.getAbsolutePath());
    // }

}
