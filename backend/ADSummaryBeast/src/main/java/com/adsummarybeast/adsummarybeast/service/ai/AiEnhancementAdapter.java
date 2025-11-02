package com.adsummarybeast.adsummarybeast.service.ai;

import com.adsummarybeast.adsummarybeast.service.DifyService;
import com.adsummarybeast.adsummarybeast.service.ai.streaming.DifyChatResponse;
import org.springframework.stereotype.Service;

import java.util.Collections;

/**
 * Adapter responsible for orchestrating AI enhancements with minimal impact on existing services.
 */
@Service
public class AiEnhancementAdapter {

    private final DifyService difyService;

    public AiEnhancementAdapter(DifyService difyService) {
        this.difyService = difyService;
    }

    public AiEnhancementResult enhance(AiEnhancementRequest request) {
        if (request == null) {
            return AiEnhancementResult.builder()
                    .status(AiEnhancementStatus.FALLBACK)
                    .warnings(Collections.singletonList("AI enhancement request was empty."))
                    .build();
        }

        try {
            DifyChatResponse response = difyService.streamChat(request);

            if (response.getPayload().isEmpty()) {
                return AiEnhancementResult.builder()
                        .status(AiEnhancementStatus.FALLBACK)
                        .warnings(response.getWarnings().isEmpty()
                                ? Collections.singletonList("Dify returned no insights.")
                                : response.getWarnings())
                        .conversationId(response.getConversationId())
                        .build();
            }

            return AiEnhancementResult.builder()
                    .status(AiEnhancementStatus.SUCCESS)
                    .conversationId(response.getConversationId())
                    .payload(response.getPayload())
                    .rawEvents(response.getRawEvents())
                    .usage(AiEnhancementUsage.builder()
                            .totalTokens(response.getTotalTokens())
                            .totalPriceUsd(response.getTotalPriceUsd())
                            .durationMs(response.getDurationMs())
                            .build())
                    .warnings(response.getWarnings())
                    .errors(response.getErrors())
                    .build();

        } catch (RuntimeException ex) {
            return AiEnhancementResult.builder()
                    .status(AiEnhancementStatus.ERROR)
                    .errors(Collections.singletonList(ex.getMessage()))
                    .build();
        }
    }
}
