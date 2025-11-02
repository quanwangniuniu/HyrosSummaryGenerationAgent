package com.adsummarybeast.adsummarybeast.service.ai;

import com.adsummarybeast.adsummarybeast.service.DifyService;
import com.adsummarybeast.adsummarybeast.service.ai.streaming.DifyChatResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doThrow;

@ExtendWith(MockitoExtension.class)
class AiEnhancementAdapterTest {

    @Mock
    private DifyService difyService;

    @InjectMocks
    private AiEnhancementAdapter adapter;

    private AiEnhancementRequest request;

    @BeforeEach
    void setUp() {
        request = AiEnhancementRequest.builder()
                .metrics(Collections.singletonMap("totalRevenue", 4200))
                .campaignData(Collections.singletonMap("topCampaign", "Campaign A"))
                .metricsText("ROAS: 3.5; CTR: 4.2%")
                .campaignDataText("Campaign A - spend: 1200, revenue: 4200")
                .mode("Default Summary")
                .tone("professional")
                .granularity("detailed")
                .industry("Software")
                .description("Q3 snapshot")
                .startDate(LocalDate.of(2024, 7, 1))
                .endDate(LocalDate.of(2024, 7, 31))
                .userIdentifier("org1-user2")
                .summaryName("Executive Wrap-Up")
                .build();
    }

    @Test
    void enhanceReturnsSuccessWhenStreamingPayloadAvailable() {
        Map<String, Object> payload = Collections.singletonMap("answer", (Object) "Great performance");
        Map<String, Object> rawEvents = new HashMap<>();
        rawEvents.put("events", Collections.singletonList(Collections.singletonMap("event", "workflow_finished")));

        DifyChatResponse response = DifyChatResponse.builder()
                .conversationId("conv-123")
                .payload(payload)
                .rawEvents(rawEvents)
                .totalTokens(BigDecimal.valueOf(150))
                .totalPriceUsd(BigDecimal.valueOf(0.0125))
                .durationMs(3200)
                .build();

        when(difyService.streamChat(any(AiEnhancementRequest.class))).thenReturn(response);

        AiEnhancementResult result = adapter.enhance(request);

        assertEquals(AiEnhancementStatus.SUCCESS, result.getStatus());
        assertEquals("conv-123", result.getConversationId());
        assertEquals(payload, result.getPayload());
        assertEquals(0, result.getWarnings().size());
        assertEquals(0, result.getErrors().size());
        assertNotNull(result.getUsage());
        assertEquals(BigDecimal.valueOf(150), result.getUsage().getTotalTokens());
    }

   @Test
    void enhanceReturnsFallbackWhenPayloadEmpty() {
        DifyChatResponse response = DifyChatResponse.builder()
                .conversationId("conv-456")
                .payload(Collections.emptyMap())
                .warnings(Collections.singletonList("No outputs"))
                .build();

        when(difyService.streamChat(any(AiEnhancementRequest.class))).thenReturn(response);

        AiEnhancementResult result = adapter.enhance(request);

        assertEquals(AiEnhancementStatus.FALLBACK, result.getStatus());
        assertTrue(result.getWarnings().stream().anyMatch(msg -> msg.contains("No outputs")));
        assertEquals("conv-456", result.getConversationId());
    }

    @Test
    void enhanceReturnsErrorWhenStreamingThrows() {
        doThrow(new RuntimeException("network"))
                .when(difyService)
                .streamChat(any(AiEnhancementRequest.class));

        AiEnhancementResult result = adapter.enhance(request);

        assertEquals(AiEnhancementStatus.ERROR, result.getStatus());
        assertTrue(result.getErrors().get(0).contains("network"));
    }

    @Test
    void enhanceHandlesNullRequest() {
        AiEnhancementResult result = adapter.enhance(null);

        assertEquals(AiEnhancementStatus.FALLBACK, result.getStatus());
        assertTrue(result.getWarnings().get(0).contains("request was empty"));
    }

    @Test
    void enhanceFallbackUsesDefaultMessageWhenWarningsMissing() {
        DifyChatResponse response = DifyChatResponse.builder()
                .conversationId("conv-789")
                .payload(Collections.emptyMap())
                .warnings(Collections.emptyList())
                .build();

        when(difyService.streamChat(any(AiEnhancementRequest.class))).thenReturn(response);

        AiEnhancementResult result = adapter.enhance(request);

        assertEquals(AiEnhancementStatus.FALLBACK, result.getStatus());
        assertTrue(result.getWarnings().stream().anyMatch(msg -> msg.contains("no insights")));
    }
}
