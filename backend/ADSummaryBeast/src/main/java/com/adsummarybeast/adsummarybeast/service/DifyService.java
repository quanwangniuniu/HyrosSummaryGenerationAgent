package com.adsummarybeast.adsummarybeast.service;

import com.adsummarybeast.adsummarybeast.service.ai.AiEnhancementRequest;
import com.adsummarybeast.adsummarybeast.service.ai.streaming.DifyChatResponse;
import com.adsummarybeast.adsummarybeast.service.ai.streaming.DifyStreamingClient;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Dify integration entry point. Delegates streaming calls to {@link DifyStreamingClient}.
 */
@Service
public class DifyService {

    private final DifyStreamingClient streamingClient;

    public DifyService(DifyStreamingClient streamingClient) {
        this.streamingClient = streamingClient;
    }

    public DifyChatResponse streamChat(AiEnhancementRequest request) {
        return streamingClient.stream(request);
    }

    public Map<String, Object> testConnectionAndDiagnose() {
        Map<String, Object> result = new HashMap<>();

        AiEnhancementRequest request = AiEnhancementRequest.builder()
                .metrics(Collections.emptyMap())
                .campaignData(Collections.emptyMap())
                .metricsText("diagnostic metrics placeholder")
                .campaignDataText("diagnostic campaign placeholder")
                .description("Diagnostic connectivity check")
                .industry("diagnostic")
                .mode("Default Summary")
                .tone("professional")
                .granularity("detailed")
                .startDate(LocalDate.now())
                .endDate(LocalDate.now())
                .userIdentifier("diagnostic-user")
                .query("Diagnostic ping")
                .summaryName("diagnostic")
                .build();

        try {
            streamingClient.stream(request);
            result.put("status", "ok");
        } catch (Exception ex) {
            result.put("status", "error");
            result.put("error", ex.getMessage());
        }

        return result;
    }
}
