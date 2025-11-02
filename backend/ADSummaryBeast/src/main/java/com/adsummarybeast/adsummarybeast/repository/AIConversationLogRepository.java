package com.adsummarybeast.adsummarybeast.repository;

import com.adsummarybeast.adsummarybeast.model.AIConversationLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;
import java.util.UUID;

public interface AIConversationLogRepository extends JpaRepository<AIConversationLog, UUID>,
        JpaSpecificationExecutor<AIConversationLog> {

    Optional<AIConversationLog> findFirstByConversationIdOrderByCreatedAtDesc(String conversationId);
}
