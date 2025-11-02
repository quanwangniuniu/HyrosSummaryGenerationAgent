package com.adsummarybeast.adsummarybeast.service.ai;

import com.adsummarybeast.adsummarybeast.model.AIConversationLog;
import com.adsummarybeast.adsummarybeast.model.AIConversationStatus;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AiConversationLogBuilderTest {

    @Test
    void buildBaseAppliesDefaultsWhenDatesMissing() {
        AiEnhancementRequest request = AiEnhancementRequest.builder()
                .mode("Default Summary")
                .tone("professional")
                .granularity("detailed")
                .description(" Example DESCRIPTION ")
                .industry("Software")
                .organizationId(3L)
                .ownerUserId(7L)
                .uploadId(11L)
                .build();

        AIConversationLog log = AiConversationLogBuilder.buildBase(request);

        assertEquals(AIConversationStatus.fallback, log.getStatus());
        assertEquals("example description", log.getDescription());
        assertEquals(3L, log.getOrganizationId());
        assertEquals(7L, log.getUserId());
        assertEquals(11L, log.getUploadId());
        assertNotNull(log.getStartDate());
        assertNotNull(log.getEndDate());
    }

    @Test
    void applyResultPopulatesSuccessPayload() {
        AiEnhancementRequest request = AiEnhancementRequest.builder()
                .mode("Default Summary")
                .tone("professional")
                .granularity("detailed")
                .description("Description")
                .industry("Software")
                .startDate(LocalDate.of(2024, 1, 1))
                .endDate(LocalDate.of(2024, 1, 31))
                .build();

        AIConversationLog log = AiConversationLogBuilder.buildBase(request);

        Map<String, Object> requestPayload = Collections.singletonMap("mode", (Object) "Default Summary");
        Map<String, Object> responsePayload = Collections.singletonMap("answer", (Object) "Great performance");
        Map<String, Object> eventEntry = new HashMap<>();
        eventEntry.put("event", "workflow_finished");
        AiEnhancementResult result = AiEnhancementResult.builder()
                .status(AiEnhancementStatus.SUCCESS)
                .conversationId("conv-123")
                .payload(responsePayload)
                .build();

        AiConversationLogBuilder.applyResult(log, result, requestPayload, responsePayload,
                Collections.singletonList(eventEntry));

        assertEquals(AIConversationStatus.success, log.getStatus());
        assertEquals("conv-123", log.getConversationId());
        assertTrue(log.getRequestPayload().contains("Default Summary"));
        assertTrue(log.getResponsePayload().contains("Great performance"));
        assertTrue(log.getRawEvents().contains("workflow_finished"));
    }

    @Test
    void applyResultPopulatesErrorMessage() {
        AiEnhancementRequest request = AiEnhancementRequest.builder()
                .mode("Default Summary")
                .tone("professional")
                .granularity("detailed")
                .description("Description")
                .industry("Software")
                .startDate(LocalDate.of(2024, 1, 1))
                .endDate(LocalDate.of(2024, 1, 31))
                .build();

        AIConversationLog log = AiConversationLogBuilder.buildBase(request);

        AiEnhancementResult result = AiEnhancementResult.builder()
                .status(AiEnhancementStatus.ERROR)
                .errors(Collections.singletonList("timeout"))
                .build();

        AiConversationLogBuilder.applyResult(log, result, null, null, Collections.emptyList());

        assertEquals(AIConversationStatus.error, log.getStatus());
        assertTrue(log.getErrorMessage().contains("timeout"));
    }

    @Test
    void sanitizeLowercasesAndTruncatesLongDescription() {
        StringBuilder longDescription = new StringBuilder();
        for (int i = 0; i < 600; i++) {
            longDescription.append('A');
        }

        AiEnhancementRequest request = AiEnhancementRequest.builder()
                .mode("Default Summary")
                .tone("professional")
                .granularity("detailed")
                .description(longDescription.toString())
                .industry("Software")
                .startDate(LocalDate.of(2024, 1, 1))
                .endDate(LocalDate.of(2024, 1, 31))
                .build();

        AIConversationLog log = AiConversationLogBuilder.buildBase(request);

        assertEquals(513, log.getDescription().length());
        assertEquals('a', log.getDescription().charAt(0));
        assertEquals('…', log.getDescription().charAt(log.getDescription().length() - 1));
    }

    @Test
    void applyResultDefaultsConversationIdWhenMissing() {
        AiEnhancementRequest request = AiEnhancementRequest.builder()
                .mode("Default Summary")
                .tone("professional")
                .granularity("detailed")
                .description("Description")
                .industry("Software")
                .startDate(LocalDate.of(2024, 1, 1))
                .endDate(LocalDate.of(2024, 1, 31))
                .build();

        AIConversationLog log = AiConversationLogBuilder.buildBase(request);

        AiEnhancementResult result = AiEnhancementResult.builder()
                .status(AiEnhancementStatus.FALLBACK)
                .build();

        AiConversationLogBuilder.applyResult(log, result, null, null, Collections.emptyList());

        assertEquals("unknown", log.getConversationId());
    }
}
