package com.adsummarybeast.adsummarybeast.repository;

import com.adsummarybeast.adsummarybeast.model.AIConversationLog;
import com.adsummarybeast.adsummarybeast.model.AIConversationStatus;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.containers.PostgreSQLContainer;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(SpringExtension.class)
@DataJpaTest
@Testcontainers
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class AIConversationLogRepositoryTests {

    @Container
    static final PostgreSQLContainer<?> POSTGRES =
            new PostgreSQLContainer<>("postgres:15-alpine")
                    .withDatabaseName("ai_conversation_log_test")
                    .withUsername("test")
                    .withPassword("test");

    @DynamicPropertySource
    static void overrideProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        registry.add("spring.jpa.properties.hibernate.dialect", () -> "org.hibernate.dialect.PostgreSQL95Dialect");
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "none");
        registry.add("spring.flyway.enabled", () -> "true");
    }

    @Autowired
    private AIConversationLogRepository repository;

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private Flyway flyway;

    @BeforeEach
    void migrateDatabase() {
        flyway.clean();
        flyway.migrate();
    }

    @Test
    @DisplayName("Should persist and retrieve AI conversation log with JSON payloads")
    void shouldPersistAndRetrieveLog() {
        AIConversationLog log = buildValidLog("conv-lookup");

        AIConversationLog saved = repository.saveAndFlush(log);
        assertNotNull(saved.getId());
        assertNotNull(saved.getCreatedAt());
        assertNotNull(saved.getUpdatedAt());

        AIConversationLog retrieved = repository.findFirstByConversationIdOrderByCreatedAtDesc("conv-lookup").get();
        assertEquals(saved.getId(), retrieved.getId());
        assertEquals("{\"inputs\":{}}", retrieved.getRequestPayload());
        assertEquals("{\"events\":[]}", retrieved.getRawEvents());
    }

    @Test
    @DisplayName("Should enforce description length constraint at database level")
    void shouldEnforceDescriptionLengthConstraint() {
        AIConversationLog log = buildValidLog("conv-length");
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < 2001; i++) {
            builder.append('a');
        }
        log.setDescription(builder.toString());

        assertThrows(DataIntegrityViolationException.class, () -> repository.saveAndFlush(log));
    }

    @Test
    @DisplayName("Should reject invalid status values via check constraint")
    void shouldRejectInvalidStatusValue() {
        assertThrows(javax.persistence.PersistenceException.class, () -> entityManager.getEntityManager()
                .createNativeQuery("INSERT INTO ai_conversation_log " +
                        "(mode, tone, granularity, industry, start_date, end_date, ai_enhancement, conversation_id, " +
                        "request_payload, status, duration_ms, total_tokens, total_price_usd, total_price_aud, created_at, updated_at) " +
                        "VALUES ('Default Summary', 'professional', 'detailed', 'Technology', '2024-01-01', '2024-01-31', true, 'conv-invalid', " +
                        "'{}'::jsonb, 'invalid', 0, 0, 0, 0, now(), now())")
                .executeUpdate());
    }

    @Test
    @DisplayName("Should prevent negative pricing values")
    void shouldPreventNegativePricing() {
        AIConversationLog log = buildValidLog("conv-price");
        log.setTotalPriceUsd(new BigDecimal("-0.000001"));
        log.setTotalPriceAud(new BigDecimal("-0.000001"));

        assertThrows(DataIntegrityViolationException.class, () -> repository.saveAndFlush(log));
    }

    private AIConversationLog buildValidLog(String conversationId) {
        AIConversationLog log = new AIConversationLog();
        log.setMode("Default Summary");
        log.setTone("professional");
        log.setGranularity("detailed");
        log.setIndustry("Technology");
        log.setStartDate(LocalDate.of(2024, 1, 1));
        log.setEndDate(LocalDate.of(2024, 1, 31));
        log.setDescription("Valid description");
        log.setAiEnhancement(true);
        log.setConversationId(conversationId);
        log.setRequestPayload("{\"inputs\":{}}");
        log.setResponsePayload("{\"outputs\":[]}");
        log.setRawEvents("{\"events\":[]}");
        log.setStatus(AIConversationStatus.success);
        log.setDurationMs(1200);
        log.setTotalTokens(new BigDecimal("0"));
        log.setTotalPriceUsd(new BigDecimal("0"));
        log.setTotalPriceAud(new BigDecimal("0"));
        OffsetDateTime now = OffsetDateTime.now();
        log.setCreatedAt(now);
        log.setUpdatedAt(now);
        return log;
    }
}
