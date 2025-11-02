package com.adsummarybeast.adsummarybeast.service;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.adsummarybeast.adsummarybeast.model.ReportUpload;
import com.adsummarybeast.adsummarybeast.repository.ReportUploadRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.time.LocalDateTime;

@Service
public class ReportUploadService {
    private final ReportUploadRepository reportUploadRepository;

    public ReportUploadService(ReportUploadRepository reportUploadRepository){
        this.reportUploadRepository = reportUploadRepository;
    }

    public ReportUpload saveUpload(MultipartFile file) throws IOException {
        ReportUpload upload = new ReportUpload();
        upload.setFileName(file.getOriginalFilename());
        upload.setFileData(file.getBytes());
        upload.setCreatedAt(LocalDateTime.now());
        return reportUploadRepository.save(upload);
    }

    @Transactional
    public ReportUpload uploadReport(
        Long orgId, 
        Long ownerUserId, 
        MultipartFile file,
        String reportName,
        String industry,
        String description,
        String startDate,
        String endDate,
        boolean isPublic,
        boolean autoProcess
        
        ){
        try {

            ReportUpload upload = new ReportUpload();

            upload.setOrganizationId(orgId);
            upload.setOwnerUserId(ownerUserId);
            
            upload.setIndustry(industry);
            upload.setDescription(description);
            
            upload.setFileName(file.getOriginalFilename());
            upload.setMimeType(file.getContentType());  // "text/csv", "application/vnd.ms-excel", ...

            System.out.println("REACHING");
            // System.out.println(file.getSize().getClass());
            System.out.println();
            // System.out.println(byte[] (file.getBytes()));
            System.out.println(file.getBytes().getClass().getSimpleName());

            upload.setFileSizeBytes(file.getSize());

            upload.setFileData( file.getBytes());  

            upload.setStoragePointer("TEST POINTER");
            upload.setReportingStart(LocalDate.parse(startDate));
            upload.setReportingEnd(LocalDate.parse(endDate));
            upload.setRowsCount(0);
            upload.setStatus("pending");
            upload.setValidationErros("NO ERRORS");
            upload.setCreatedAt(LocalDateTime.now());
            upload.setIngestedAt(LocalDateTime.now());
            upload.setPublic(isPublic);
            upload.setAutoProcess(autoProcess);
             
            
            // <-- BYTEA/BLOB data


            return reportUploadRepository.save(upload);
            
        } catch (Exception e) {
            // TODO: handle exception
            throw new RuntimeException("Failed to read file bytes", e);
        }
    }
    
}
