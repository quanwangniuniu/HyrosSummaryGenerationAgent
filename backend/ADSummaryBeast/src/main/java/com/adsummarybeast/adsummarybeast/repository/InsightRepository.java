package com.adsummarybeast.adsummarybeast.repository;

import com.adsummarybeast.adsummarybeast.model.Insight;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface InsightRepository extends JpaRepository<Insight, Long> {

    List<Insight> findByOrganizationId(Long organizationId);

    List<Insight> findBySummaryId(Long summaryId);

    List<Insight> findBySeverity(String severity);

    List<Insight> findByDetectedAtBetween(LocalDateTime start, LocalDateTime end);
}
