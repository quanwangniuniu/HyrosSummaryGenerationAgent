package com.adsummarybeast.adsummarybeast.model;

import java.time.LocalDate;
import java.time.LocalDateTime;


import javax.persistence.*;
import org.hibernate.annotations.Type;



@Entity
@Table (name="report_upload")
public class ReportUpload {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long uploadId;

    private Long organizationId;

    private Long ownerUserId;

    private String industry;

    private String description;

    private String fileName;

    private String mimeType;

    @Column(name="file_size_bytes")
    private Long fileSizeBytes;

    @Lob
    @Type(type = "org.hibernate.type.BinaryType")
    @Column(name = "file_data")
    private byte[] fileData;     // stores the raw file bytes
    
    private String storagePointer;

    private LocalDate reportingStart;

    private LocalDate reportingEnd;

    private Integer rowsCount;

    private String status;


    
    private String validationErrors;

    @Column(name = "created_at", updatable = false,columnDefinition = "TIMESTAMPTZ DEFAULT NOW()")
    private LocalDateTime createdAt;

    private LocalDateTime ingestedAt;

    @Column(name = "is_public")
    private boolean isPublic;

    @Column(name="auto_process")
    private boolean autoProcess;


    public ReportUpload(){};

    public ReportUpload(Long uploadId, Long organizationId,Long ownerUserId,String industry, String description, String fileName,String mimeType,Long fileSizeBytes,
        byte[] fileData,String storagePointer,LocalDate reportingStart,LocalDate reportingEnd,Integer rowsCount,String status,String validationErrors,
        LocalDateTime createdAt,LocalDateTime ingestedAt, boolean isPublic, boolean autoProcess)
        {

        this.uploadId = uploadId;
        this.organizationId = organizationId;
        this.ownerUserId = ownerUserId;
        this.description = description;
        this.industry = industry;
        this.fileName = fileName;
        this.mimeType = mimeType;
        this.fileSizeBytes = fileSizeBytes;
        this.fileData = fileData;
        this.storagePointer = storagePointer;
        this.reportingStart = reportingStart;
        this.reportingEnd = reportingEnd;
        this.rowsCount = rowsCount;
        this.status = status;
        this.validationErrors = validationErrors;
        this.createdAt = createdAt;
        this.ingestedAt = ingestedAt;
        this.isPublic = isPublic;
        this.autoProcess = autoProcess;


    
    };



    public Long getUploadId() {
        return uploadId;
    }

    public void setUploadId(Long uploadId) {
        this.uploadId = uploadId;
    }

    public Long getOrganizationId() {
        return organizationId;
    }

    public void setOrganizationId(Long organizationId) {
        this.organizationId = organizationId;
    }

    public Long getOwnerUserId() {
        return ownerUserId;
    }

    public void setOwnerUserId(Long ownerUserId) {
        this.ownerUserId = ownerUserId;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getMimeType() {
        return mimeType;
    }

    public void setMimeType(String mimeType) {
        this.mimeType = mimeType;
    }

    public Long getFileSizeBytes() {
        return fileSizeBytes;
    }

    public void setFileSizeBytes(Long fileSizeBytes) {
        this.fileSizeBytes = fileSizeBytes;
    }

    public byte[] getFileData() {
        return fileData;
    }

    public void setFileData(byte[] fileData) {
        this.fileData = fileData;
    }

    public String getStoragePointer() {
        return storagePointer;
    }

    public void setStoragePointer(String storagePointer) {
        this.storagePointer = storagePointer;
    }

    public LocalDate getReportingStart() {
        return reportingStart;
    }

    public void setReportingStart(LocalDate reportingStart) {
        this.reportingStart = reportingStart;
    }

    public LocalDate getReportingEnd() {
        return reportingEnd;
    }

    public void setReportingEnd(LocalDate reportingEnd) {
        this.reportingEnd = reportingEnd;
    }

    public Integer getRowsCount() {
        return rowsCount;
    }

    public void setRowsCount(Integer rowsCount) {
        this.rowsCount = rowsCount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getValidationErros() {
        return validationErrors;
    }

    public void setValidationErros(String validationErrors) {
        this.validationErrors = validationErrors;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getIngestedAt() {
        return ingestedAt;
    }

    public void setIngestedAt(LocalDateTime ingestedAt) {
        this.ingestedAt = ingestedAt;
    }

    public boolean isPublic() {
        return isPublic;
    }

    public void setPublic(boolean isPublic) {
        this.isPublic = isPublic;
    }

    public boolean isAutoProcess() {
        return autoProcess;
    }

    public void setAutoProcess(boolean autoProcess) {
        this.autoProcess = autoProcess;
    }

    public String getIndustry() {
        return industry;
    }

    public void setIndustry(String industry) {
        this.industry = industry;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }











}
