package com.adsummarybeast.adsummarybeast.repository;

import com.adsummarybeast.adsummarybeast.model.Summary;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SummaryRepository extends JpaRepository<Summary, Long> {

    List<Summary> findByOrganizationId(Long organizationId);

    List<Summary> findByOwnerUserId(Long ownerUserId);

    List<Summary> findByStatus(String status);

    List<Summary> findByTemplateId(Long templateId);
}
