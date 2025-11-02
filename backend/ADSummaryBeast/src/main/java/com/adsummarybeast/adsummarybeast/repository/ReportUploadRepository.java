package com.adsummarybeast.adsummarybeast.repository;

import org.springframework.data.jpa.repository.JpaRepository;
// import com.adsummarybeast.adsummarybeast.model.Report;
import com.adsummarybeast.adsummarybeast.model.ReportUpload;

import org.springframework.stereotype.Repository;


import java.util.*;

@Repository
public interface ReportUploadRepository extends JpaRepository<ReportUpload, Long>{

    // Optional<ReportUpload> findByEmail(String email);

    List<ReportUpload> findAll();

    List<ReportUpload> findByOrganizationId(Long organizationId);

} 
