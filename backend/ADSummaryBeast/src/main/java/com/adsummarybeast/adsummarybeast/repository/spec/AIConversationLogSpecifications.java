package com.adsummarybeast.adsummarybeast.repository.spec;

import com.adsummarybeast.adsummarybeast.model.AIConversationLog;
import org.springframework.data.jpa.domain.Specification;

import javax.persistence.criteria.Path;
import java.time.OffsetDateTime;
import java.util.Objects;

/**
 * Specifications for querying {@link AIConversationLog} with dynamic filters.
 */
public final class AIConversationLogSpecifications {

    private AIConversationLogSpecifications() {
    }

    public static Specification<AIConversationLog> withFilters(AIConversationLogFilters filters) {
        Objects.requireNonNull(filters, "filters must not be null");
        Specification<AIConversationLog> spec = Specification.where(byOrganizationId(filters.getOrganizationId()));

        if (filters.getUserId() != null) {
            spec = spec.and(byUserId(filters.getUserId()));
        }
        if (filters.getSummaryId() != null) {
            spec = spec.and(bySummaryId(filters.getSummaryId()));
        }
        if (filters.getUploadId() != null) {
            spec = spec.and(byUploadId(filters.getUploadId()));
        }
        if (filters.getConversationId() != null) {
            spec = spec.and(byConversationId(filters.getConversationId()));
        }
        if (filters.getMode() != null) {
            spec = spec.and(byMode(filters.getMode()));
        }
        if (filters.getTone() != null) {
            spec = spec.and(byTone(filters.getTone()));
        }
        if (filters.getGranularity() != null) {
            spec = spec.and(byGranularity(filters.getGranularity()));
        }
        if (filters.getStatus() != null) {
            spec = spec.and(byStatus(filters.getStatus()));
        }
        if (filters.getCreatedFrom() != null) {
            spec = spec.and(createdAtGreaterThanOrEqualTo(filters.getCreatedFrom()));
        }
        if (filters.getCreatedTo() != null) {
            spec = spec.and(createdAtLessThanOrEqualTo(filters.getCreatedTo()));
        }

        return spec;
    }

    private static Specification<AIConversationLog> byOrganizationId(Long organizationId) {
        return (root, query, cb) -> cb.equal(root.get("organizationId"), organizationId);
    }

    private static Specification<AIConversationLog> byUserId(Long userId) {
        return (root, query, cb) -> cb.equal(root.get("userId"), userId);
    }

    private static Specification<AIConversationLog> bySummaryId(Long summaryId) {
        return (root, query, cb) -> cb.equal(root.get("summaryId"), summaryId);
    }

    private static Specification<AIConversationLog> byUploadId(Long uploadId) {
        return (root, query, cb) -> cb.equal(root.get("uploadId"), uploadId);
    }

    private static Specification<AIConversationLog> byConversationId(String conversationId) {
        return (root, query, cb) -> cb.equal(root.get("conversationId"), conversationId);
    }

    private static Specification<AIConversationLog> byMode(String mode) {
        return (root, query, cb) -> cb.equal(cb.lower(root.get("mode")), mode.toLowerCase());
    }

    private static Specification<AIConversationLog> byTone(String tone) {
        return (root, query, cb) -> cb.equal(cb.lower(root.get("tone")), tone.toLowerCase());
    }

    private static Specification<AIConversationLog> byGranularity(String granularity) {
        return (root, query, cb) -> cb.equal(cb.lower(root.get("granularity")), granularity.toLowerCase());
    }

    private static Specification<AIConversationLog> byStatus(Enum<?> status) {
        return (root, query, cb) -> cb.equal(root.get("status"), status);
    }

    private static Specification<AIConversationLog> createdAtGreaterThanOrEqualTo(OffsetDateTime createdFrom) {
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("createdAt"), createdFrom);
    }

    private static Specification<AIConversationLog> createdAtLessThanOrEqualTo(OffsetDateTime createdTo) {
        return (root, query, cb) -> cb.lessThanOrEqualTo(root.get("createdAt"), createdTo);
    }

    /**
     * Utility method to access the createdAt path when building composite expressions.
     */
    public static Path<OffsetDateTime> createdAtPath(javax.persistence.criteria.Root<AIConversationLog> root) {
        return root.get("createdAt");
    }
}
