package com.adsummarybeast.adsummarybeast.service.ai;

import com.adsummarybeast.adsummarybeast.model.AIConversationLog;
import com.adsummarybeast.adsummarybeast.model.AIConversationStatus;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Helper class to populate {@link AIConversationLog} from adapter results.
 */
public final class AiConversationLogBuilder {

    private AiConversationLogBuilder() {
    }

    public static AIConversationLog buildBase(AiEnhancementRequest request) {
        AIConversationLog log = new AIConversationLog();
        log.setOrganizationId(request.getOrganizationId());
        log.setUserId(request.getOwnerUserId());
        log.setUploadId(request.getUploadId());
        log.setMode(request.getMode());
        log.setTone(request.getTone());
        log.setGranularity(request.getGranularity());
        log.setIndustry(request.getIndustry());
        log.setDescription(sanitize(request.getDescription()));

        LocalDate start = request.getStartDate();
        LocalDate end = request.getEndDate();
        if (start == null || end == null) {
            LocalDate today = LocalDate.now();
            log.setStartDate(start != null ? start : today);
            log.setEndDate(end != null ? end : today);
        } else {
            log.setStartDate(start);
            log.setEndDate(end);
        }

        log.setAiEnhancement(true);
        log.setStatus(AIConversationStatus.fallback);
        log.setDurationMs(0);
        log.setConversationId(request.getConversationId() != null ? request.getConversationId() : "");

        return log;
    }

    public static void applyResult(AIConversationLog log,
                                   AiEnhancementResult result,
                                   Map<String, Object> requestPayload,
                                   Map<String, Object> responsePayload,
                                   List<Map<String, Object>> rawEvents) {
        log.setConversationId(result.getConversationId() != null ? result.getConversationId() : log.getConversationId());

        if (requestPayload != null) {
            log.setRequestPayload(JsonUtils.toJson(requestPayload));
        }
        if (responsePayload != null) {
            log.setResponsePayload(JsonUtils.toJson(responsePayload));
        }
        if (rawEvents != null) {
            log.setRawEvents(JsonUtils.toJson(rawEvents));
        }

        switch (result.getStatus()) {
            case SUCCESS:
                log.setStatus(AIConversationStatus.success);
                break;
            case ERROR:
                log.setStatus(AIConversationStatus.error);
                log.setErrorMessage(String.join(" | ", result.getErrors()));
                break;
            default:
                log.setStatus(AIConversationStatus.fallback);
                if (!result.getWarnings().isEmpty()) {
                    log.setErrorMessage(String.join(" | ", result.getWarnings()));
                }
        }

        if (log.getConversationId() == null || log.getConversationId().isEmpty()) {
            log.setConversationId("unknown");
        }
    }

    private static String sanitize(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim().toLowerCase();
        return trimmed.length() > 512 ? trimmed.substring(0, 512) + "…" : trimmed;
    }
}
