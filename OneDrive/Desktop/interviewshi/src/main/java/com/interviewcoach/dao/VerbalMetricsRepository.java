package com.interviewcoach.dao;

import com.interviewcoach.model.VerbalMetrics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * VerbalMetricsRepository - JPA Repository for VerbalMetrics entity operations
 */
@Repository
public interface VerbalMetricsRepository extends JpaRepository<VerbalMetrics, Long> {
    Optional<VerbalMetrics> findBySessionId(Long sessionId);
}
