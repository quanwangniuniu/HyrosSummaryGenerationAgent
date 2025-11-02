package com.adsummarybeast.adsummarybeast.repository;

import com.adsummarybeast.adsummarybeast.model.SummaryTemplate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SummaryTemplateRepository extends JpaRepository<SummaryTemplate, Long> {

    List<SummaryTemplate> findByName(String name);

    List<SummaryTemplate> findByOrganizationId(Long organizationId);

    List<SummaryTemplate> findByOwnerUserId(Long ownerUserId);

    List<SummaryTemplate> findByShared(Boolean shared);

}

