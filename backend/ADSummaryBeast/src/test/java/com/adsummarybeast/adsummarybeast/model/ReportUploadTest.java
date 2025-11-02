package com.adsummarybeast.adsummarybeast.model;

import org.junit.jupiter.api.Test;

import com.adsummarybeast.adsummarybeast.model.AppUser;
import com.adsummarybeast.adsummarybeast.model.Organization;
import com.adsummarybeast.adsummarybeast.model.ReportUpload;

import org.junit.jupiter.api.BeforeEach;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class ReportUploadTest {
    private ReportUpload reportUpload = new ReportUpload(

    1L, 2L, 3L,  "Initial description", "Retail", "reportTest.csv","pdf",
    50L, new byte[30], "initial/pointer", LocalDate.now(), LocalDate.now().plusDays(2L), 
    35, "unreviewed", "no errors", LocalDateTime.now(), LocalDateTime.now().plusSeconds(5L), 
    false, false

    );

    @BeforeEach
    void setup(){
        reportUpload = new ReportUpload();

        reportUpload.setUploadId(3L);
        
        reportUpload.setOrganizationId(4L);

        reportUpload.setOwnerUserId(5L);

        reportUpload.setIndustry("Hospitality");

        reportUpload.setDescription("This is a test description");

        reportUpload.setFileName("reportA.csv");

        reportUpload.setMimeType("text");

        byte[] fileData = {0x01, 0x02, 0x03};

        reportUpload.setFileData(fileData);

        reportUpload.setFileSizeBytes(100L);

        reportUpload.setStoragePointer("new/storage/pointer");

        reportUpload.setReportingStart(LocalDate.now());

        reportUpload.setReportingEnd(LocalDate.now().plusDays(1));

        reportUpload.setRowsCount(10);

        reportUpload.setStatus("Pending");

        reportUpload.setValidationErros("1 new error");

        reportUpload.setCreatedAt(LocalDateTime.now());

        reportUpload.setIngestedAt(LocalDateTime.now().plusSeconds(5L));

        reportUpload.setPublic(true);

        reportUpload.setAutoProcess(true);
    }

    @Test
    void testGetters(){
        assertEquals(3L, reportUpload.getUploadId());
        assertEquals(4L, reportUpload.getOrganizationId());
        assertEquals(5L, reportUpload.getOwnerUserId());
        assertEquals("Hospitality", reportUpload.getIndustry());
        assertEquals("This is a test description", reportUpload.getDescription());
        assertEquals("reportA.csv", reportUpload.getFileName());
        assertEquals("text", reportUpload.getMimeType());

        byte[] testArray = {0x01, 0x02, 0x03};

        assertArrayEquals(testArray, reportUpload.getFileData(), "Byte arrays must match");

        assertEquals(100L, reportUpload.getFileSizeBytes());

        assertEquals("new/storage/pointer", reportUpload.getStoragePointer());

        assertEquals(10, reportUpload.getRowsCount());

        assertEquals("Pending", reportUpload.getStatus());

        assertEquals("1 new error", reportUpload.getValidationErros());

        assertEquals(true, reportUpload.isPublic());

        assertEquals(true, reportUpload.isAutoProcess());
    }    

    @Test
    void testCreatedAt(){

        LocalDateTime createdAt = reportUpload.getCreatedAt();
        LocalDateTime before = LocalDateTime.now().minusSeconds(1);
        LocalDateTime now = LocalDateTime.now();

        assertTrue(!createdAt.isBefore(before) && !createdAt.isAfter(now), 
        "createdAt should be within the last second");


    }

    @Test
    void testIngestedAt(){

        LocalDateTime ingestedAt = reportUpload.getIngestedAt();
        LocalDateTime max = LocalDateTime.now().plusSeconds(10);
        LocalDateTime min = LocalDateTime.now().minusSeconds(1);

        LocalDateTime now = LocalDateTime.now();

        assertTrue(!ingestedAt.isBefore(min) && !ingestedAt.isAfter(max), 
        "ingestedAt should be within the acceptable time window");


    }

    @Test
    void testReportingStartEnd(){

        assertTrue(reportUpload.getReportingStart().isBefore(reportUpload.getReportingEnd()));

    }
}
