package com.adsummarybeast.adsummarybeast.repository;

import com.adsummarybeast.adsummarybeast.model.AuditEvent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AuditEventRepository extends JpaRepository<AuditEvent, Long> {

    Page<AuditEvent> findByOrganizationIdOrderByCreatedAtDesc(Long organizationId, Pageable pageable);

    Page<AuditEvent> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    List<AuditEvent> findByUserIdAndCreatedAtBetween(Long userId, LocalDateTime start, LocalDateTime end);

    List<AuditEvent> findByActionAndCreatedAtAfter(String action, LocalDateTime after);

    @Query("SELECT ae FROM AuditEvent ae WHERE ae.organizationId = :orgId AND ae.action IN :actions")
    List<AuditEvent> findByOrganizationAndActions(@Param("orgId") Long orgId, @Param("actions") List<String> actions);

    @Query(value = "SELECT * FROM audit_event WHERE details @> CAST(:jsonFilter AS jsonb)", nativeQuery = true)
    List<AuditEvent> findByDetailsContaining(@Param("jsonFilter") String jsonFilter);
}