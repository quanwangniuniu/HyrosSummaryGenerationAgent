package com.adsummarybeast.adsummarybeast.model;

import javax.persistence.*;
import com.vladmihalcea.hibernate.type.json.JsonBinaryType;
import org.hibernate.annotations.Type;
import java.time.LocalDateTime;

@Entity
@Table(name = "insight")
public class Insight {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long insightId;

    private Long organizationId;
    private Long uploadId;
    private Long summaryId;

    private String severity;

    @Column(columnDefinition = "text")
    private String message;

    @Column(columnDefinition = "text")
    private String suggestedActions;

    @Type(type = "jsonb")
    @Column(columnDefinition = "jsonb")
    private String supportingRows;

    private LocalDateTime detectedAt = LocalDateTime.now();

    // ===== Getters & Setters =====
    public Long getInsightId() { return insightId; }
    public void setInsightId(Long insightId) { this.insightId = insightId; }

    public Long getOrganizationId() { return organizationId; }
    public void setOrganizationId(Long organizationId) { this.organizationId = organizationId; }

    public Long getUploadId() { return uploadId; }
    public void setUploadId(Long uploadId) { this.uploadId = uploadId; }

    public Long getSummaryId() { return summaryId; }
    public void setSummaryId(Long summaryId) { this.summaryId = summaryId; }

    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getSuggestedActions() { return suggestedActions; }
    public void setSuggestedActions(String suggestedActions) { this.suggestedActions = suggestedActions; }

    public String getSupportingRows() { return supportingRows; }
    public void setSupportingRows(String supportingRows) { this.supportingRows = supportingRows; }

    public LocalDateTime getDetectedAt() { return detectedAt; }
    public void setDetectedAt(LocalDateTime detectedAt) { this.detectedAt = detectedAt; }
}
