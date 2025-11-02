package com.adsummarybeast.adsummarybeast.service;

import com.adsummarybeast.adsummarybeast.model.AppUser;
import com.adsummarybeast.adsummarybeast.model.Organization;
import com.adsummarybeast.adsummarybeast.model.ReportUpload;
import com.adsummarybeast.adsummarybeast.repository.OrganizationRepository;
import com.adsummarybeast.adsummarybeast.repository.ReportUploadRepository;
import com.adsummarybeast.adsummarybeast.repository.UserRepository;
import com.adsummarybeast.adsummarybeast.service.OrganizationService;
import com.adsummarybeast.adsummarybeast.service.ReportUploadService;
import com.adsummarybeast.adsummarybeast.service.UserService;
import com.adsummarybeast.adsummarybeast.service.SummaryGenerationService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.boot.test.mock.mockito.MockBean;

import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.ArgumentCaptor;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ReportUploadTest {
    @Mock
    private ReportUploadRepository reportUploadRepository;

    @Mock
    MultipartFile mockFile;

    

    @InjectMocks
    private ReportUploadService reportUploadService;

    private ReportUpload reportUpload;

    @BeforeEach
    void setup(){
        reportUpload = new ReportUpload();


    }

    @Test
    void testMainUpload() throws Exception {

        // Arrange
        byte[] fileBytes = {0x01, 0x02, 0x03};
        when(mockFile.getOriginalFilename()).thenReturn("report.csv");
        when(mockFile.getContentType()).thenReturn("text/csv");
        when(mockFile.getBytes()).thenReturn(fileBytes);
        when(mockFile.getSize()).thenReturn((long) fileBytes.length);

        // Act
        reportUploadService.uploadReport(
                1L,                  // orgId
                2L,                  // ownerUserId
                mockFile,            // file
                "Test Report",       // reportName
                "Healthcare",        // industry
                "Test description",  // description
                "2025-10-01",        // startDate
                "2025-10-02",        // endDate
                true,                // isPublic
                false                // autoProcess
        );
        
        // Assert
        ArgumentCaptor<ReportUpload> captor = ArgumentCaptor.forClass(ReportUpload.class);
        verify(reportUploadRepository).save(captor.capture());

        ReportUpload savedUpload = captor.getValue();

        assertEquals(1L, savedUpload.getOrganizationId());
        assertEquals(2L, savedUpload.getOwnerUserId());
        assertEquals("Healthcare", savedUpload.getIndustry());
        assertEquals("Test description", savedUpload.getDescription());
        assertEquals("report.csv", savedUpload.getFileName());
        assertEquals("text/csv", savedUpload.getMimeType());
        assertArrayEquals(fileBytes, savedUpload.getFileData());
        assertEquals(fileBytes.length, savedUpload.getFileSizeBytes());
        assertEquals("pending", savedUpload.getStatus());
        assertEquals(true, savedUpload.isPublic());
        assertEquals(false, savedUpload.isAutoProcess());
        assertEquals(LocalDate.parse("2025-10-01"), savedUpload.getReportingStart());
        assertEquals(LocalDate.parse("2025-10-02"), savedUpload.getReportingEnd());





    }

    @Test
    void testFailedUpload() throws Exception{

        // Arrange
        when(mockFile.getOriginalFilename()).thenReturn("report.csv");
        when(mockFile.getContentType()).thenReturn("text/csv");
        // Simulate an IOException when trying to read bytes
        when(mockFile.getBytes()).thenThrow(new IOException("I/O failure"));

        
        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, 
        () -> reportUploadService.uploadReport(
                        1L,
                        2L,
                        mockFile,
                        "Test Report",
                        "Healthcare",
                        "Test description",
                        "2025-10-01",
                        "2025-10-02",
                        true,
                        false
                )
        );

        // Check the exception message
        assertEquals("Failed to read file bytes", exception.getMessage());
        // Optional: verify the cause is IOException
        assertTrue(exception.getCause() instanceof IOException);



    }
    
}
