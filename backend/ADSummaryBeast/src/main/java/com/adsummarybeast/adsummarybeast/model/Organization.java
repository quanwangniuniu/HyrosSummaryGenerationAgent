package com.adsummarybeast.adsummarybeast.model;

import javax.persistence.*;

import java.time.LocalDateTime;


@Entity
@Table(name="organization")
public class Organization {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="org_id")
    private Long id;

    private String name;

    private String defaultIndustry;

    private Integer retentionDays;

    private String timezone;

    private String staffSize; // new field

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public Organization(){}

    public Organization(String name, String defaultIndustry, Integer retentionDays, String timezone, String staffSize) {
    this.name = name;
    this.defaultIndustry = defaultIndustry;
    this.retentionDays = retentionDays;
    this.timezone = timezone;
    this.staffSize = staffSize;
    this.createdAt = LocalDateTime.now(); // optional, usually DB can handle
}

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getRetentionDays() {
        return retentionDays;
    }

    public void setRetentionDays(Integer retentionDays) {
        this.retentionDays = retentionDays;
    }

    public String getDefaultIndustry() {
        return defaultIndustry;
    }

    public void setDefaultIndustry(String defaultIndustry) {
        this.defaultIndustry = defaultIndustry;
    }

    public String getTimezone() {
        return timezone;
    }

    public void setTimezone(String timezone) {
        this.timezone = timezone;
    }

    public String getStaffSize() {
        return staffSize;
    }

    public void setStaffSize(String staffSize) {
        this.staffSize = staffSize;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

}

