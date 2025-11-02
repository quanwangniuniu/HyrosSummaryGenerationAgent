package com.adsummarybeast.adsummarybeast.repository;

import com.adsummarybeast.adsummarybeast.model.SummaryReportLink;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SummaryReportLinkRepository extends JpaRepository<SummaryReportLink, Long> {

    List<SummaryReportLink> findBySummaryId(Long summaryId);

    List<SummaryReportLink> findByUploadId(Long uploadId);

    Optional<SummaryReportLink> findBySummaryIdAndUploadId(Long summaryId, Long uploadId);
}
