package com.adsummarybeast.adsummarybeast.service.ai.streaming;

import com.adsummarybeast.adsummarybeast.service.ai.AiEnhancementRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class DifyStreamingClientImpl implements DifyStreamingClient {

    private final WebClient webClient;
    private final Duration timeout;

    public DifyStreamingClientImpl(@Value("${dify.api.base-url}") String baseUrl,
                                   @Value("${dify.api.api-key}") String apiKey,
                                   @Value("${dify.api.timeout:60000}") long timeoutMillis) {
        this.webClient = WebClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                .build();
        this.timeout = Duration.ofMillis(timeoutMillis);
    }

    @Override
    public DifyChatResponse stream(AiEnhancementRequest request) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("inputs", buildInputs(request));
        payload.put("query", request.getQuery());
        payload.put("response_mode", "streaming");
        payload.put("user", request.getUserIdentifier());
        if (request.getConversationId() != null) {
            payload.put("conversation_id", request.getConversationId());
        }

        Instant start = Instant.now();
        List<Map<String, Object>> events = new ArrayList<>();
        DifyEventAccumulator accumulator = new DifyEventAccumulator();

        Flux<ServerSentEvent<Map<String, Object>>> flux = webClient
                .post()
                .uri("/chat-messages")
                .contentType(MediaType.APPLICATION_JSON)
                .body(BodyInserters.fromValue(payload))
                .retrieve()
                .bodyToFlux(new org.springframework.core.ParameterizedTypeReference<ServerSentEvent<Map<String, Object>>>() {});

        flux.timeout(timeout)
                .doOnNext(event -> {
                    Map<String, Object> data = event.data();
                    if (data != null) {
                        events.add(data);
                        accumulator.accept(data);
                    }
                })
                .doOnError(ex -> accumulator.addError("Streaming call failed: " + ex.getMessage()))
                .onErrorResume(ex -> Flux.empty())
                .blockLast();

        Duration duration = Duration.between(start, Instant.now());
        if (accumulator.getConversationId() == null) {
            accumulator.addWarning("No conversation_id received from Dify.");
        }
        if (accumulator.buildPayload().isEmpty()) {
            accumulator.addWarning("No outputs found in Dify response.");
        }

        Map<String, Object> rawEventsMap = new HashMap<>();
        rawEventsMap.put("events", new ArrayList<>(events));

        return DifyChatResponse.builder()
                .conversationId(accumulator.getConversationId())
                .payload(accumulator.buildPayload())
                .rawEvents(rawEventsMap)
                .totalTokens(accumulator.getTotalTokens())
                .totalPriceUsd(accumulator.getTotalPriceUsd())
                .durationMs(duration.toMillis())
                .warnings(accumulator.getWarnings())
                .errors(accumulator.getErrors())
                .build();
    }

    private Map<String, Object> buildInputs(AiEnhancementRequest request) {
        Map<String, Object> inputs = new HashMap<>();
        inputs.put("mode", request.getMode());
        inputs.put("description", request.getDescription());
        inputs.put("industry", request.getIndustry());
        inputs.put("tone", request.getTone());
        inputs.put("granularity", request.getGranularity());
        inputs.put("metrics", request.getMetricsText());
        inputs.put("campaignData", request.getCampaignDataText());
        if (request.getStartDate() != null) {
            inputs.put("startDate", request.getStartDate().toString());
        }
        if (request.getEndDate() != null) {
            inputs.put("endDate", request.getEndDate().toString());
        }
        inputs.put("sys.user_id", request.getUserIdentifier());
        return inputs;
    }

    private static final class DifyEventAccumulator {
        private final List<String> warnings = new ArrayList<>();
        private final List<String> errors = new ArrayList<>();
        private final Map<String, Object> payload = new HashMap<>();
        private String conversationId;
        private BigDecimal totalTokens = BigDecimal.ZERO;
        private BigDecimal totalPriceUsd = BigDecimal.ZERO;

        void accept(Map<String, Object> event) {
            Object eventType = event.get("event");
            if (eventType == null) {
                return;
            }
            switch (eventType.toString()) {
                case "workflow_started":
                    conversationId = stringValue(event.get("conversation_id"));
                    break;
                case "workflow_finished":
                    Map<String, Object> data = mapValue(event.get("data"));
                    if (data != null) {
                        Object outputs = data.get("outputs");
                        if (outputs instanceof Map) {
                            payload.putAll((Map<String, Object>) outputs);
                        } else if (outputs instanceof String) {
                            payload.put("answer", outputs);
                        }
                    }
                    break;
                case "message_end":
                    Map<String, Object> metadata = mapValue(event.get("metadata"));
                    Map<String, Object> usage = metadata != null ? mapValue(metadata.get("usage")) : null;
                    if (usage != null) {
                        totalTokens = totalTokens.add(decimalValue(usage.get("total_tokens")));
                        totalPriceUsd = totalPriceUsd.add(decimalValue(usage.get("total_price")));
                    }
                    break;
                case "error":
                    errors.add(stringValue(event.get("message")));
                    break;
                default:
                    // other events ignored for now
                    break;
            }
        }

        String getConversationId() {
            return conversationId;
        }

        Map<String, Object> buildPayload() {
            return payload.isEmpty() ? Collections.emptyMap() : payload;
        }

        BigDecimal getTotalTokens() {
            return totalTokens;
        }

        BigDecimal getTotalPriceUsd() {
            return totalPriceUsd;
        }

        List<String> getWarnings() {
            return warnings;
        }

        List<String> getErrors() {
            return errors;
        }

        void addError(String message) {
            if (message != null && !message.trim().isEmpty()) {
                errors.add(message);
            }
        }

        void addWarning(String message) {
            if (message != null && !message.trim().isEmpty()) {
                warnings.add(message);
            }
        }

        private Map<String, Object> mapValue(Object value) {
            if (value instanceof Map) {
                return (Map<String, Object>) value;
            }
            return null;
        }

        private String stringValue(Object value) {
            return value != null ? value.toString() : null;
        }

        private BigDecimal decimalValue(Object value) {
            if (value instanceof BigDecimal) {
                return (BigDecimal) value;
            }
            if (value instanceof Number) {
                return new BigDecimal(value.toString());
            }
            if (value instanceof String && !((String) value).trim().isEmpty()) {
                try {
                    return new BigDecimal((String) value);
                } catch (NumberFormatException ignored) {
                    warnings.add("Invalid decimal value: " + value);
                }
            }
            return BigDecimal.ZERO;
        }
    }
}
