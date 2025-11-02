package com.adsummarybeast.adsummarybeast.service;

import com.adsummarybeast.adsummarybeast.model.AIConversationLog;
import com.adsummarybeast.adsummarybeast.model.AIConversationStatus;
import com.adsummarybeast.adsummarybeast.repository.AIConversationLogRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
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
class AIConversationLogServiceIntegrationTest {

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

    private AIConversationLogService service;

    @BeforeEach
    void setUp() {
        service = new AIConversationLogService(repository, "1.53");
        repository.deleteAll();
    }

    @Test
    void backfillSummaryIdUpdatesLatestConversationOnly() {
        OffsetDateTime baseline = OffsetDateTime.now(ZoneOffset.UTC);

        AIConversationLog older = buildLog(baseline.minusMinutes(5), "conv-int");
        older.setSummaryId(null);
        repository.save(older);

        AIConversationLog latest = buildLog(baseline, "conv-int");
        latest.setSummaryId(null);
        repository.save(latest);

        service.backfillSummaryId("conv-int", 777L);

        AIConversationLog refreshedLatest = repository.findById(latest.getId())
                .orElseThrow(() -> new IllegalStateException("latest log not found"));
        AIConversationLog refreshedOlder = repository.findById(older.getId())
                .orElseThrow(() -> new IllegalStateException("older log not found"));

        assertThat(refreshedLatest.getSummaryId()).isEqualTo(777L);
        assertThat(refreshedOlder.getSummaryId()).isNull();
    }

    private AIConversationLog buildLog(OffsetDateTime createdAt, String conversationId) {
        AIConversationLog log = new AIConversationLog();
        log.setId(UUID.randomUUID());
        log.setOrganizationId(42L);
        log.setUserId(7L);
        log.setUploadId(101L);
        log.setSummaryId(null);
        log.setMode("Default Summary");
        log.setTone("professional");
        log.setGranularity("detailed");
        log.setIndustry("Software");
        log.setStartDate(LocalDate.now().minusDays(7));
        log.setEndDate(LocalDate.now());
        log.setDescription("integration test");
        log.setAiEnhancement(true);
        log.setConversationId(conversationId);
        log.setRequestPayload(JSON_PLACEHOLDER);
        log.setResponsePayload(JSON_PLACEHOLDER);
        log.setRawEvents(JSON_PLACEHOLDER);
        log.setStatus(AIConversationStatus.success);
        log.setDurationMs(2500);
        log.setTotalTokens(BigDecimal.valueOf(123));
        log.setTotalPriceUsd(BigDecimal.valueOf(1.23));
        log.setTotalPriceAud(BigDecimal.valueOf(1.23));
        log.setCreatedAt(createdAt);
        log.setUpdatedAt(createdAt.plusMinutes(1));
        return log;
    }
}
