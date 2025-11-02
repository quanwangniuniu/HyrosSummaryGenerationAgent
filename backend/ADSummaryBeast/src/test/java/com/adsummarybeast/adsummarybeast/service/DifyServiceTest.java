package com.adsummarybeast.adsummarybeast.service;

import com.adsummarybeast.adsummarybeast.service.ai.AiEnhancementRequest;
import com.adsummarybeast.adsummarybeast.service.ai.streaming.DifyChatResponse;
import com.adsummarybeast.adsummarybeast.service.ai.streaming.DifyStreamingClient;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doThrow;

@ExtendWith(MockitoExtension.class)
class DifyServiceTest {

    @Mock
    private DifyStreamingClient streamingClient;

    @InjectMocks
    private DifyService difyService;

    @Test
    void streamChatDelegatesToStreamingClientAndReturnsResponse() {
        AiEnhancementRequest request = AiEnhancementRequest.builder()
                .metrics(Collections.singletonMap("totalRevenue", 4200))
                .campaignData(Collections.singletonMap("topCampaign", "Campaign A"))
                .metricsText("ROAS: 3.5; CTR: 4.2%")
                .campaignDataText("Campaign A - spend: 1200, revenue: 4200")
                .mode("Default Summary")
                .tone("professional")
                .granularity("detailed")
                .industry("Software")
                .description("Q3 performance snapshot")
                .startDate(LocalDate.of(2024, 7, 1))
                .endDate(LocalDate.of(2024, 9, 30))
                .userIdentifier("org1-user5")
                .summaryName("Executive Wrap-Up")
                .build();

        Map<String, Object> payload = Collections.singletonMap("answer", (Object) "Great performance");
        Map<String, Object> eventEntry = Collections.singletonMap("event", (Object) "workflow_finished");
        Map<String, Object> rawEvents = new HashMap<>();
        rawEvents.put("events", Collections.singletonList(eventEntry));

        DifyChatResponse expectedResponse = DifyChatResponse.builder()
                .conversationId("conv-123")
                .payload(payload)
                .rawEvents(rawEvents)
                .totalTokens(new BigDecimal("150"))
                .totalPriceUsd(new BigDecimal("0.0125"))
                .durationMs(4500)
                .build();

        ArgumentCaptor<AiEnhancementRequest> requestCaptor = ArgumentCaptor.forClass(AiEnhancementRequest.class);
        when(streamingClient.stream(requestCaptor.capture())).thenReturn(expectedResponse);

        DifyChatResponse actualResponse = difyService.streamChat(request);

        assertSame(expectedResponse, actualResponse, "DifyService should return the streaming client's response");

        AiEnhancementRequest captured = requestCaptor.getValue();
        assertEquals("Default Summary", captured.getMode());
        assertEquals("professional", captured.getTone());
        assertEquals("detailed", captured.getGranularity());
        assertEquals("Software", captured.getIndustry());
        assertEquals("Q3 performance snapshot", captured.getDescription());
        assertEquals("org1-user5", captured.getUserIdentifier());

        verify(streamingClient).stream(captured);
    }

    @Test
    void testConnectionAndDiagnoseReturnsOkOnSuccess() {
        when(streamingClient.stream(org.mockito.ArgumentMatchers.any(AiEnhancementRequest.class)))
                .thenReturn(DifyChatResponse.builder().conversationId("conv-test").build());

        Map<String, Object> result = difyService.testConnectionAndDiagnose();

        assertEquals("ok", result.get("status"));
        verify(streamingClient).stream(org.mockito.ArgumentMatchers.any(AiEnhancementRequest.class));
    }

    @Test
    void testConnectionAndDiagnoseReturnsErrorWhenStreamingFails() {
        doThrow(new RuntimeException("network failure"))
                .when(streamingClient)
                .stream(org.mockito.ArgumentMatchers.any(AiEnhancementRequest.class));

        Map<String, Object> result = difyService.testConnectionAndDiagnose();

        assertEquals("error", result.get("status"));
        assertTrue(((String) result.get("error")).contains("network failure"));
    }
}
