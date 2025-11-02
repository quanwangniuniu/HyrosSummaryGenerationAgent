package com.adsummarybeast.adsummarybeast.model;

import org.junit.jupiter.api.Test;

import com.adsummarybeast.adsummarybeast.model.AppUser;
import com.adsummarybeast.adsummarybeast.model.Organization;

import org.junit.jupiter.api.BeforeEach;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class OrganizationTest {
    private Organization org = new Organization("Company A", "Corporate", 200, "UTC", "5-10 staff");

    @BeforeEach

    void setup(){
        org = new Organization();

        org.setId(2L);

        org.setName("Company B");

        org.setDefaultIndustry("Retail");

        org.setRetentionDays(150);

        org.setTimezone("AEST");

        org.setStaffSize("15-20 staff");

        org.setCreatedAt(LocalDateTime.now());

    }

    @Test
    void testGetters(){
        assertEquals(2L, org.getId());
        assertEquals("Company B", org.getName());
        assertEquals("Retail", org.getDefaultIndustry());
        assertEquals(150, org.getRetentionDays());
        assertEquals(org.getTimezone(), "AEST");
        assertEquals("15-20 staff", org.getStaffSize());


        LocalDateTime createdAt = org.getCreatedAt();
        LocalDateTime before = LocalDateTime.now().minusSeconds(1);
        LocalDateTime now = LocalDateTime.now();


        assertTrue(!createdAt.isBefore(before) && !createdAt.isAfter(now), 
        "createdAt should be within the last second");
    }    
}
