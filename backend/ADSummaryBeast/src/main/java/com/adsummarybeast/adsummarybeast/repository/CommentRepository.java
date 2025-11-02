package com.adsummarybeast.adsummarybeast.repository;

import com.adsummarybeast.adsummarybeast.model.Comment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    List<Comment> findBySummaryId(Long summaryId);

    List<Comment> findBySummaryIdAndResolvedFalse(Long summaryId);

    List<Comment> findByAuthorUserId(Long authorUserId);
}
