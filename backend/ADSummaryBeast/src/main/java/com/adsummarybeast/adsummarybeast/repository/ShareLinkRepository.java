package com.adsummarybeast.adsummarybeast.repository;

import com.adsummarybeast.adsummarybeast.model.ShareLink;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ShareLinkRepository extends JpaRepository<ShareLink, Long> {
    List<ShareLink> findBySummaryId(Long summaryId);

     // ✅ Find a link by its unique token (used when someone visits the share URL)
    Optional<ShareLink> findByToken(String token);
}
