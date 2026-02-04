package com.interviewcoach.dao;

import com.interviewcoach.model.FeedbackReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * FeedbackReportRepository - JPA Repository for FeedbackReport entity operations
 */
@Repository
public interface FeedbackReportRepository extends JpaRepository<FeedbackReport, Long> {
    Optional<FeedbackReport> findBySessionId(Long sessionId);
    List<FeedbackReport> findByUserId(Long userId);
}
