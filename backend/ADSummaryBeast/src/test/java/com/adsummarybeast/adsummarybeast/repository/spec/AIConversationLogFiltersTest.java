package com.adsummarybeast.adsummarybeast.repository.spec;

import com.adsummarybeast.adsummarybeast.model.AIConversationStatus;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class AIConversationLogFiltersTest {

    @Test
    void shouldRenderToStringWithOptionalFields() {
        OffsetDateTime now = OffsetDateTime.now();
        AIConversationLogFilters filters = AIConversationLogFilters.builder()
                .organizationId(42L)
                .userId(7L)
                .summaryId(99L)
                .uploadId(123L)
                .conversationId("conv-123")
                .mode("Default Summary")
                .tone("professional")
                .granularity("detailed")
                .status(AIConversationStatus.success)
                .createdFrom(now.minusDays(1))
                .createdTo(now)
                .build();

        String value = filters.toString();
        assertThat(value).contains("org=42");
        assertThat(value).contains("user=7");
        assertThat(value).contains("summary=99");
        assertThat(value).contains("upload=123");
        assertThat(value).contains("conversationId=conv-123");
        assertThat(value).contains("mode=Default Summary");
        assertThat(value).contains("tone=professional");
        assertThat(value).contains("status=success");
    }
}
