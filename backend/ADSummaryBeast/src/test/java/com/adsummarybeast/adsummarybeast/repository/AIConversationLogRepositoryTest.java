package com.adsummarybeast.adsummarybeast.repository;

import com.adsummarybeast.adsummarybeast.model.AIConversationLog;
import com.adsummarybeast.adsummarybeast.model.AIConversationStatus;
import com.adsummarybeast.adsummarybeast.repository.spec.AIConversationLogFilters;
import com.adsummarybeast.adsummarybeast.repository.spec.AIConversationLogSpecifications;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ExtendWith(SpringExtension.class)
@Testcontainers
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class AIConversationLogRepositoryTest {

    private static final String JSON_PLACEHOLDER = "{}";

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:14.10");

    @DynamicPropertySource
    static void configureDataSource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create");
    }

    @Autowired
    private AIConversationLogRepository repository;

    @BeforeEach
    void cleanRepository() {
        repository.deleteAll();
    }

    @Test
    void shouldPaginateAndSortByCreatedAtDesc() {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        repository.save(buildLog(now.minusHours(2), "conv-1", 10));
        repository.save(buildLog(now.minusHours(1), "conv-2", 20));
        repository.save(buildLog(now, "conv-3", 30));

        AIConversationLogFilters filters = AIConversationLogFilters.builder()
                .organizationId(42L)
                .build();

        Page<AIConversationLog> page = repository.findAll(
                AIConversationLogSpecifications.withFilters(filters),
                PageRequest.of(0, 2, Sort.by(Sort.Order.desc("createdAt")))
        );

        assertThat(page.getTotalElements()).isEqualTo(3);
        assertThat(page.getTotalPages()).isEqualTo(2);
        assertThat(page.getContent()).hasSize(2);
        assertThat(page.getContent().get(0).getConversationId()).isEqualTo("conv-3");
        assertThat(page.getContent().get(1).getConversationId()).isEqualTo("conv-2");
    }

    @Test
    void shouldFilterByConversationIdWithoutUsingItAsKey() {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        repository.save(buildLog(now.minusHours(2), "dup-conv", 11));
        repository.save(buildLog(now.minusHours(1), "dup-conv", 12));
        repository.save(buildLog(now, "unique-conv", 13));

        AIConversationLogFilters filters = AIConversationLogFilters.builder()
                .organizationId(42L)
                .conversationId("dup-conv")
                .build();

        Page<AIConversationLog> page = repository.findAll(
                AIConversationLogSpecifications.withFilters(filters),
                PageRequest.of(0, 10, Sort.by(Sort.Order.asc("createdAt")))
        );

        assertThat(page.getTotalElements()).isEqualTo(2);
        assertThat(page.getContent())
                .extracting(AIConversationLog::getConversationId)
                .containsOnly("dup-conv");
    }

    @Test
    void shouldFilterByDateRangeAndStatus() {
        OffsetDateTime start = OffsetDateTime.now(ZoneOffset.UTC).minusDays(2);
        AIConversationLog successInsideRange = buildLog(start.plusHours(1), "inside-success", 21);
        successInsideRange.setStatus(AIConversationStatus.success);
        repository.save(successInsideRange);

        AIConversationLog successOutsideRange = buildLog(start.minusDays(1), "outside-success", 22);
        successOutsideRange.setStatus(AIConversationStatus.success);
        repository.save(successOutsideRange);

        AIConversationLog errorInsideRange = buildLog(start.plusHours(2), "inside-error", 23);
        errorInsideRange.setStatus(AIConversationStatus.error);
        repository.save(errorInsideRange);

        AIConversationLogFilters filters = AIConversationLogFilters.builder()
                .organizationId(42L)
                .status(AIConversationStatus.success)
                .createdFrom(start.minusMinutes(5))
                .createdTo(start.plusDays(1))
                .build();

        Page<AIConversationLog> page = repository.findAll(
                AIConversationLogSpecifications.withFilters(filters),
                PageRequest.of(0, 10, Sort.by(Sort.Order.asc("createdAt")))
        );

        assertThat(page.getTotalElements()).isEqualTo(1);
        assertThat(page.getContent().get(0).getConversationId()).isEqualTo("inside-success");
    }

    @Test
    void shouldFilterByUserModeToneGranularityAndSummary() {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        AIConversationLog target = buildLog(now.minusMinutes(10), "target", 30);
        target.setUserId(99L);
        target.setSummaryId(777L);
        target.setUploadId(888L);
        target.setMode("Metric-Specific");
        target.setTone("technical");
        target.setGranularity("comprehensive");
        repository.save(target);

        AIConversationLog noise = buildLog(now.minusMinutes(5), "noise", 40);
        noise.setUserId(100L);
        noise.setSummaryId(555L);
        noise.setUploadId(666L);
        noise.setMode("Default Summary");
        noise.setTone("casual");
        noise.setGranularity("summary");
        repository.save(noise);

        AIConversationLogFilters filters = AIConversationLogFilters.builder()
                .organizationId(42L)
                .userId(99L)
                .summaryId(777L)
                .uploadId(888L)
                .mode("metric-specific")
                .tone("technical")
                .granularity("comprehensive")
                .build();

        Page<AIConversationLog> page = repository.findAll(
                AIConversationLogSpecifications.withFilters(filters),
                PageRequest.of(0, 10, Sort.by(Sort.Order.asc("createdAt")))
        );

        assertThat(page.getTotalElements()).isEqualTo(1);
        assertThat(page.getContent().get(0).getConversationId()).isEqualTo("target");
    }

    private AIConversationLog buildLog(OffsetDateTime createdAt, String conversationId, int durationMs) {
        AIConversationLog log = new AIConversationLog();
        log.setId(UUID.randomUUID());
        log.setOrganizationId(42L);
        log.setUserId(7L);
        log.setUploadId(101L);
        log.setSummaryId(201L);
        log.setMode("Default Summary");
        log.setTone("professional");
        log.setGranularity("detailed");
        log.setIndustry("Software");
        log.setStartDate(LocalDate.now().minusDays(7));
        log.setEndDate(LocalDate.now());
        log.setDescription("sensitive description");
        log.setAiEnhancement(true);
        log.setConversationId(conversationId);
        log.setRequestPayload(JSON_PLACEHOLDER);
        log.setResponsePayload(JSON_PLACEHOLDER);
        log.setRawEvents(JSON_PLACEHOLDER);
        log.setStatus(AIConversationStatus.success);
        log.setDurationMs(durationMs);
        log.setTotalTokens(BigDecimal.valueOf(123));
        log.setTotalPriceUsd(BigDecimal.valueOf(1.23));
        log.setTotalPriceAud(BigDecimal.valueOf(1.23));
        log.setCreatedAt(createdAt);
        log.setUpdatedAt(createdAt.plusMinutes(1));
        return log;
    }
}
