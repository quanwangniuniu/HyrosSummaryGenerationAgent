package com.adsummarybeast.adsummarybeast.model;

import com.adsummarybeast.adsummarybeast.model.ShareLink;

import org.junit.jupiter.api.Test;

import org.junit.jupiter.api.BeforeEach;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class ShareLinkTest {

    private ShareLink shareLink = new ShareLink();

    Instant fixedNow = Instant.now();
    Instant expiresAt = fixedNow.plus(1, ChronoUnit.DAYS);


    @BeforeEach
    void setup(){
        shareLink.setShareId(0L);
        shareLink.setSummaryId(1L);
        shareLink.setToken("token");
        shareLink.setExpiresAt( expiresAt);
        shareLink.setRevoked(false);
        shareLink.setCreatedAt(fixedNow);
        
    }

    @Test
    void testGetters(){
        assertEquals(0, shareLink.getShareId());
        assertEquals(1L, shareLink.getSummaryId());
        assertEquals("token", shareLink.getToken());
        assertEquals(expiresAt, shareLink.getExpiresAt());
        assertEquals(fixedNow, shareLink.getCreatedAt());
        
    }
    
}
