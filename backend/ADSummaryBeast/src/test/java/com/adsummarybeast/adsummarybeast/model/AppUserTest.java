package com.adsummarybeast.adsummarybeast.model;

import org.junit.jupiter.api.Test;

import com.adsummarybeast.adsummarybeast.model.AppUser;
import com.adsummarybeast.adsummarybeast.model.Organization;

import org.junit.jupiter.api.BeforeEach;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class AppUserTest {

    private AppUser user = new AppUser("1@gmail.com", "123", "Ben Wilson", "Employee", new Organization(), true, "UTC");

    private Organization org;

    @BeforeEach
    void setup(){

        org = new Organization();

        // user = new AppUser();

        user.setUserId(1L);

        user.setEmail("test@gmail.com");

        user.setPassword("password");

        user.setDisplayName("Alice Cooper");

        user.setRole("Executive");

        user.setOrganization(org);

        user.setMfaEnabled(false);

        user.setTimezone("AEST");

        user.setCreatedAt(LocalDateTime.now());

    
    }

    @Test
    void notNull(){
        AppUser newUser = new AppUser();
        assertNotNull(newUser, "AppUser instance should not be null");
    }

    @Test
    void testGetters(){
        assertEquals(1L, user.getUserId());
        assertEquals("test@gmail.com", user.getEmail());
        assertEquals("password", user.getPassword());
        assertEquals("Alice Cooper", user.getDisplayName());
        assertEquals("Executive", user.getRole());
        assertEquals(org, user.getOrganization());
        assertEquals(false, user.getMfaEnabled());
        assertEquals("AEST", user.getTimezone());

        LocalDateTime createdAt = user.getCreatedAt();
        LocalDateTime before = LocalDateTime.now().minusSeconds(1);
        LocalDateTime now = LocalDateTime.now();

        assertTrue(!createdAt.isBefore(before) && !createdAt.isAfter(now), 
        "createdAt should be within the last second");
        // assertEquals(LocalDateTime.now(), user.getCreatedAt());
    }

    @Test
    void testMFAEnabledEdgeCase(){
        user.setMfaEnabled(true);
        assertEquals(true, user.getMfaEnabled());
    }

    




    
}
