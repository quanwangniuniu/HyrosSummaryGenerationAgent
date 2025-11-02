package com.adsummarybeast.adsummarybeast.service.ai;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AiEnhancementRequestBuilderTest {

    @Test
    void defaultFieldsAppliedWhenValuesAreBlank() {
        AiEnhancementRequest request = AiEnhancementRequest.builder()
                .mode("  ")
                .tone(" ")
                .granularity(" ")
                .query(" ")
                .userIdentifier(" ")
                .description(" example description ")
                .startDate(null)
                .endDate(null)
                .build();

        assertEquals("Default Summary", request.getMode());
        assertEquals("professional", request.getTone());
        assertEquals("detailed", request.getGranularity());
        assertEquals("Generate AI-enhanced marketing insights.", request.getQuery());
        assertEquals("unknown", request.getUserIdentifier());
        // description is sanitized by builder
        assertEquals("example description", request.getDescription());
    }

    @Test
    void trimsAndPreservesProvidedValues() {
        AiEnhancementRequest request = AiEnhancementRequest.builder()
                .mode(" Comparative Analysis ")
                .tone("executive")
                .granularity("summary")
                .query("Run full analysis")
                .userIdentifier("org5-user9")
                .startDate(LocalDate.of(2024, 1, 1))
                .endDate(LocalDate.of(2024, 1, 31))
                .summaryName("Q1 Summary")
                .build();

        assertEquals("Comparative Analysis", request.getMode());
        assertEquals("executive", request.getTone());
        assertEquals("summary", request.getGranularity());
        assertEquals("Run full analysis", request.getQuery());
        assertEquals("org5-user9", request.getUserIdentifier());
        assertEquals(LocalDate.of(2024, 1, 1), request.getStartDate());
        assertEquals(LocalDate.of(2024, 1, 31), request.getEndDate());
        assertEquals("Q1 Summary", request.getSummaryName());
    }
}
