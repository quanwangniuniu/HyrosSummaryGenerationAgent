package com.adsummarybeast.adsummarybeast.service;

import com.adsummarybeast.adsummarybeast.model.AIConversationLog;
import com.adsummarybeast.adsummarybeast.model.AIConversationStatus;
import com.adsummarybeast.adsummarybeast.repository.AIConversationLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Service responsible for persisting AI conversation metadata and aggregating usage statistics.
 */
@Service
public class AIConversationLogService {

    private static final int CURRENCY_SCALE = 6;

    private final AIConversationLogRepository repository;
    private final BigDecimal defaultUsdToAudRate;

    @org.springframework.beans.factory.annotation.Autowired
    public AIConversationLogService(AIConversationLogRepository repository,
                                    @org.springframework.beans.factory.annotation.Value("${ai.logging.usd-to-aud-rate:1.53}") String defaultRate) {
        this.repository = repository;
        BigDecimal rate;
        try {
            rate = new BigDecimal(defaultRate);
        } catch (NumberFormatException ex) {
            rate = new BigDecimal("1.53");
        }
        this.defaultUsdToAudRate = rate;
    }

    /**
     * Persist a conversation log with aggregated price and usage information.
     *
     * @param log                 the entity to persist
     * @param eventPayloads       structured events used to accumulate usage details
     * @param usdToAudRate        optional conversion rate override (USD -> AUD); falls back to default when null
     */
    @Transactional
    public AIConversationLog recordConversation(AIConversationLog log,
                                                List<Map<String, Object>> eventPayloads,
                                                BigDecimal usdToAudRate) {
        Objects.requireNonNull(log, "log must not be null");
        Objects.requireNonNull(eventPayloads, "eventPayloads must not be null");
        validateRequiredFields(log);

        UsageTotals totals = accumulateUsage(eventPayloads);
        log.setTotalTokens(totals.totalTokens);
        log.setTotalPriceUsd(totals.totalPriceUsd);

        BigDecimal conversionRate = Optional.ofNullable(usdToAudRate)
                .filter(rate -> rate.compareTo(BigDecimal.ZERO) > 0)
                .orElse(defaultUsdToAudRate);

        log.setTotalPriceAud(convertUsdToAud(totals.totalPriceUsd, conversionRate));

        return repository.save(log);
    }

    @Transactional
    public void backfillSummaryId(String conversationId, Long summaryId) {
        if (conversationId == null || conversationId.trim().isEmpty()) {
            return;
        }
        if (summaryId == null) {
            return;
        }

        repository.findFirstByConversationIdOrderByCreatedAtDesc(conversationId)
                .filter(log -> log.getSummaryId() == null || !summaryId.equals(log.getSummaryId()))
                .ifPresent(log -> {
                    log.setSummaryId(summaryId);
                    repository.save(log);
                });
    }

    @Transactional
    public void backfillSummaryId(UUID logId, Long summaryId) {
        if (logId == null || summaryId == null) {
            return;
        }

        repository.findById(logId)
                .filter(log -> log.getSummaryId() == null || !summaryId.equals(log.getSummaryId()))
                .ifPresent(log -> {
                    log.setSummaryId(summaryId);
                    repository.save(log);
                });
    }

    private UsageTotals accumulateUsage(List<Map<String, Object>> eventPayloads) {
        BigDecimal priceUsd = BigDecimal.ZERO;
        BigDecimal tokenCount = BigDecimal.ZERO;

        for (Map<String, Object> payload : eventPayloads) {
            if (payload == null) {
                continue;
            }
            priceUsd = priceUsd.add(extractCurrency(payload));
            tokenCount = tokenCount.add(extractTokens(payload));
        }

        return new UsageTotals(priceUsd.setScale(CURRENCY_SCALE, RoundingMode.HALF_UP),
                tokenCount.setScale(0, RoundingMode.DOWN));
    }

    private BigDecimal extractCurrency(Map<String, Object> payload) {
        Object metadata = payload.get("metadata");
        BigDecimal total = BigDecimal.ZERO;
        if (!(metadata instanceof Map<?, ?>)) {
            metadata = null;
        }

        if (metadata instanceof Map<?, ?>) {
            Object usage = ((Map<?, ?>) metadata).get("usage");
            if (usage instanceof Map<?, ?>) {
                Object price = ((Map<?, ?>) usage).get("total_price");
                total = total.add(parseDecimal(price));
            }
        }

        Object executionMetadata = payload.get("execution_metadata");
        if (executionMetadata instanceof Map<?, ?>) {
            Object price = ((Map<?, ?>) executionMetadata).get("total_price");
            total = total.add(parseDecimal(price));
        }

        return total;
    }

    private BigDecimal extractTokens(Map<String, Object> payload) {
        Object metadata = payload.get("metadata");
        BigDecimal total = BigDecimal.ZERO;
        if (metadata instanceof Map<?, ?>) {
            Object usage = ((Map<?, ?>) metadata).get("usage");
            if (usage instanceof Map<?, ?>) {
                Object tokens = ((Map<?, ?>) usage).get("total_tokens");
                total = total.add(parseDecimal(tokens));
            }
        }

        Object executionMetadata = payload.get("execution_metadata");
        if (executionMetadata instanceof Map<?, ?>) {
            Object tokens = ((Map<?, ?>) executionMetadata).get("total_tokens");
            total = total.add(parseDecimal(tokens));
        }

        return total;
    }

    private BigDecimal parseDecimal(Object value) {
        if (value instanceof Number) {
            return new BigDecimal(value.toString());
        }
        if (value instanceof String) {
            try {
                return new BigDecimal((String) value);
            } catch (NumberFormatException ignored) {
                return BigDecimal.ZERO;
            }
        }
        return BigDecimal.ZERO;
    }

    private BigDecimal convertUsdToAud(BigDecimal usdAmount, BigDecimal conversionRate) {
        return usdAmount.multiply(conversionRate)
                .setScale(CURRENCY_SCALE, RoundingMode.HALF_UP);
    }

    private void validateRequiredFields(AIConversationLog log) {
        if (log.getMode() == null || log.getTone() == null || log.getGranularity() == null) {
            throw new IllegalArgumentException("mode, tone, and granularity must not be null");
        }
        if (log.getIndustry() == null || log.getIndustry().isEmpty()) {
            throw new IllegalArgumentException("industry must not be empty");
        }
        if (log.getStartDate() == null || log.getEndDate() == null) {
            throw new IllegalArgumentException("startDate and endDate must be provided");
        }
        if (log.getStartDate().isAfter(log.getEndDate())) {
            throw new IllegalArgumentException("startDate must be on or before endDate");
        }
        if (log.getConversationId() == null || log.getConversationId().isEmpty()) {
            throw new IllegalArgumentException("conversationId must not be empty");
        }
        if (log.getStatus() == null) {
            throw new IllegalArgumentException("status must not be null");
        }
        if (log.getDurationMs() < 0) {
            throw new IllegalArgumentException("duration must not be negative");
        }
        if (log.getDescription() != null && log.getDescription().length() > 2000) {
            throw new IllegalArgumentException("description exceeds allowed length");
        }
        if (log.getUpdatedAt() == null) {
            log.setUpdatedAt(java.time.OffsetDateTime.now());
        }
        if (log.getCreatedAt() == null) {
            log.setCreatedAt(log.getUpdatedAt());
        }
        if (log.getTotalTokens() == null) {
            log.setTotalTokens(BigDecimal.ZERO);
        }
        if (log.getTotalPriceUsd() == null) {
            log.setTotalPriceUsd(BigDecimal.ZERO);
        }
        if (log.getTotalPriceAud() == null) {
            log.setTotalPriceAud(BigDecimal.ZERO);
        }
        if (log.getStartDate().isAfter(LocalDate.now().plusYears(10))) {
            throw new IllegalArgumentException("startDate is unexpectedly far in the future");
        }
        if (log.getStatus() == AIConversationStatus.error
                && (log.getErrorMessage() == null || log.getErrorMessage().trim().isEmpty())) {
            throw new IllegalArgumentException("error status requires errorMessage");
        }
    }

    private static final class UsageTotals {
        private final BigDecimal totalPriceUsd;
        private final BigDecimal totalTokens;

        private UsageTotals(BigDecimal totalPriceUsd, BigDecimal totalTokens) {
            this.totalPriceUsd = totalPriceUsd;
            this.totalTokens = totalTokens;
        }
    }
}
