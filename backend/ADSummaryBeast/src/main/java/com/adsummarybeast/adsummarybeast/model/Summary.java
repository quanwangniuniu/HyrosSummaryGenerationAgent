package com.adsummarybeast.adsummarybeast.model;

import javax.persistence.*;
import com.vladmihalcea.hibernate.type.json.JsonBinaryType;
import org.hibernate.annotations.Type;
import java.time.LocalDateTime;

@Entity
@Table(name = "summary")
public class Summary {

    public static Object SummaryStatus;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long summaryId;

    private Long organizationId;
    private Long ownerUserId;
    private Long templateId;

    private String name;
    private String title;
    private String tone;
    private String granularity;
    private String status;

    private Integer tokenCost;

    private LocalDateTime createdAt;
    private LocalDateTime generatedAt;
    private LocalDateTime updatedAt;

    @Column(columnDefinition = "text")
    private String content;

    @Type(type = "jsonb")
    @Column(name = "metrics_selected", columnDefinition = "jsonb")
    private String metricsSelected;

    @Column(columnDefinition = "text")
    private String sliceConfig;


    @Type(type = "jsonb")
    @Column(name = "visuals", columnDefinition = "jsonb")
    private String visuals;

    // New fields for storing real CSV data and metrics
    @Type(type = "jsonb")
    @Column(name = "csv_metrics", columnDefinition = "jsonb")
    private String csvMetrics;

    @Type(type = "jsonb")
    @Column(name = "campaign_data", columnDefinition = "jsonb")
    private String campaignData;

    @Type(type = "jsonb")
    @Column(name = "insights", columnDefinition = "jsonb")
    private String insights;

    @Column(name = "upload_id")
    private Long uploadId;

    // Dify AI-generated insights
    @Type(type = "jsonb")
    @Column(name = "dify_insights", columnDefinition = "jsonb")
    private String difyInsights;

    // ===== Getters & Setters =====
    public Long getSummaryId() { return summaryId; }
    public void setSummaryId(Long summaryId) { this.summaryId = summaryId; }

    public Long getOrganizationId() { return organizationId; }
    public void setOrganizationId(Long organizationId) { this.organizationId = organizationId; }

    public Long getOwnerUserId() { return ownerUserId; }
    public void setOwnerUserId(Long ownerUserId) { this.ownerUserId = ownerUserId; }

    public Long getTemplateId() { return templateId; }
    public void setTemplateId(Long templateId) { this.templateId = templateId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getTone() { return tone; }
    public void setTone(String tone) { this.tone = tone; }

    public String getGranularity() { return granularity; }
    public void setGranularity(String granularity) { this.granularity = granularity; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Integer getTokenCost() { return tokenCost; }
    public void setTokenCost(Integer tokenCost) { this.tokenCost = tokenCost; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getGeneratedAt() { return generatedAt; }
    public void setGeneratedAt(LocalDateTime generatedAt) { this.generatedAt = generatedAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getMetricsSelected() { return metricsSelected; }
    public void setMetricsSelected(String metricsSelected) { this.metricsSelected = metricsSelected; }

    public String getSliceConfig() { return sliceConfig; }
    public void setSliceConfig(String sliceConfig) { this.sliceConfig = sliceConfig; }

    public String getVisuals() { return visuals; }
    public void setVisuals(String visuals) { this.visuals = visuals; }

    public String getCsvMetrics() { return csvMetrics; }
    public void setCsvMetrics(String csvMetrics) { this.csvMetrics = csvMetrics; }

    public String getCampaignData() { return campaignData; }
    public void setCampaignData(String campaignData) { this.campaignData = campaignData; }

    public String getInsights() { return insights; }
    public void setInsights(String insights) { this.insights = insights; }

    public Long getUploadId() { return uploadId; }
    public void setUploadId(Long uploadId) { this.uploadId = uploadId; }

    public String getDifyInsights() { return difyInsights; }
    public void setDifyInsights(String difyInsights) { this.difyInsights = difyInsights; }
}
