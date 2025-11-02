package com.adsummarybeast.adsummarybeast.service.ai.streaming;

import com.adsummarybeast.adsummarybeast.service.ai.AiEnhancementRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DefaultDataBufferFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.ExchangeFunction;
import org.springframework.web.reactive.function.client.WebClient;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(SpringExtension.class)
class DifyStreamingClientImplTest {

    private AiEnhancementRequest baseRequest;

    @BeforeEach
    void setUp() {
        baseRequest = AiEnhancementRequest.builder()
                .metrics(new HashMap<>())
                .campaignData(new HashMap<>())
                .metricsText("ROAS: 3.5")
                .campaignDataText("Campaign A - revenue 4200")
                .description("diagnostic")
                .industry("software")
                .mode("Default Summary")
                .tone("professional")
                .granularity("detailed")
                .startDate(LocalDate.of(2024, 7, 1))
                .endDate(LocalDate.of(2024, 7, 31))
                .userIdentifier("diag-user")
                .summaryName("diag")
                .build();
    }

    @Test
    void streamAggregatesSuccessPayload() {
        Flux<ServerSentEvent<Map<String, Object>>> events = Flux.just(
                buildEvent("workflow_started", mapOf("conversation_id", "conv-abc")),
                buildEvent("message_end", mapOf("metadata", mapOf("usage", mapOf("total_tokens", "150", "total_price", "0.0125")))),
                buildEvent("workflow_finished", mapOf("data", mapOf("outputs", mapOf("answer", "Great performance"))))
        );

        DifyStreamingClientImpl client = clientWithEvents(events);

        DifyChatResponse response = client.stream(baseRequest);

        assertEquals("conv-abc", response.getConversationId());
        assertEquals("Great performance", response.getPayload().get("answer"));
        assertEquals(new BigDecimal("150"), response.getTotalTokens());
        assertEquals(new BigDecimal("0.0125"), response.getTotalPriceUsd());
        assertTrue(response.getWarnings().isEmpty());
        assertTrue(response.getErrors().isEmpty());
    }

    @Test
    void streamRecordsFallbackWhenNoOutputs() {
        Flux<ServerSentEvent<Map<String, Object>>> events = Flux.just(
                buildEvent("workflow_started", mapOf("conversation_id", "conv-empty")),
                buildEvent("message_end", mapOf("metadata", mapOf("usage", mapOf("total_tokens", "0", "total_price", "0"))))
        );

        DifyStreamingClientImpl client = clientWithEvents(events);

        DifyChatResponse response = client.stream(baseRequest);

        assertEquals("conv-empty", response.getConversationId());
        assertTrue(response.getPayload().isEmpty());
        assertTrue(response.getWarnings().stream().anyMatch(msg -> msg.contains("No outputs")));
    }

    @Test
    void streamCapturesErrorsWhenFluxFails() {
        Flux<ServerSentEvent<Map<String, Object>>> events = Flux.error(new RuntimeException("network failure"));

        DifyStreamingClientImpl client = clientWithEvents(events);

        DifyChatResponse response = client.stream(baseRequest);

        assertTrue(response.getErrors().stream().anyMatch(msg -> msg.contains("network failure")));
    }

    @Test
    void streamAddsWarningWhenConversationIdMissing() {
        Flux<ServerSentEvent<Map<String, Object>>> events = Flux.just(
                buildEvent("workflow_started", Collections.emptyMap()),
                buildEvent("workflow_finished", mapOf("data", mapOf("outputs", mapOf("answer", "Ok"))))
        );

        DifyStreamingClientImpl client = clientWithEvents(events);

        DifyChatResponse response = client.stream(baseRequest);

        assertTrue(response.getWarnings().stream().anyMatch(msg -> msg.contains("No conversation_id")));
        assertEquals("Ok", response.getPayload().get("answer"));
    }

    private DifyStreamingClientImpl clientWithEvents(Flux<ServerSentEvent<Map<String, Object>>> events) {
        // Use a custom ExchangeFunction so WebClient executes the full request/response chain
        // while we inject a deterministic SSE stream. Compared to mocking each chained call,
        // this approach stays closer to the real execution path and reduces maintenance overhead.
        ExchangeFunction exchangeFunction = request -> {
            Flux<DataBuffer> sseDataBuffers = encodeEventsToDataBuffers(events);
            return Mono.just(
                    ClientResponse.create(HttpStatus.OK)
                            .header(HttpHeaders.CONTENT_TYPE, MediaType.TEXT_EVENT_STREAM_VALUE)
                            .body(sseDataBuffers)
                            .build()
            );
        };

        WebClient webClient = WebClient.builder()
                .exchangeFunction(exchangeFunction)
                .build();

        DifyStreamingClientImpl client = new DifyStreamingClientImpl("https://dummy", "key", 60000);
        ReflectionTestUtils.setField(client, "webClient", webClient);
        return client;
    }

    private Flux<DataBuffer> encodeEventsToDataBuffers(Flux<ServerSentEvent<Map<String, Object>>> events) {
        ObjectMapper objectMapper = new ObjectMapper();
        DefaultDataBufferFactory bufferFactory = new DefaultDataBufferFactory();

        return events.map(event -> {
            try {
                Map<String, Object> data = event.data();
                String jsonData = objectMapper.writeValueAsString(data);
                String sseMessage = "data: " + jsonData + "\n\n";
                byte[] bytes = sseMessage.getBytes(java.nio.charset.StandardCharsets.UTF_8);
                return bufferFactory.wrap(bytes);
            } catch (JsonProcessingException e) {
                throw new RuntimeException("Failed to encode SSE event", e);
            }
        });
    }

    private ServerSentEvent<Map<String, Object>> buildEvent(String event, Map<String, Object> data) {
        Map<String, Object> eventData = new HashMap<>(data);
        eventData.put("event", event);
        return ServerSentEvent.<Map<String, Object>>builder(eventData).build();
    }

    private Map<String, Object> mapOf(Object... keyValuePairs) {
        Map<String, Object> map = new HashMap<>();
        for (int i = 0; i < keyValuePairs.length; i += 2) {
            if (i + 1 < keyValuePairs.length) {
                map.put(String.valueOf(keyValuePairs[i]), keyValuePairs[i + 1]);
            }
        }
        return map;
    }
}
