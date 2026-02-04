package com.interviewcoach.dao;

import com.interviewcoach.model.NonVerbalMetrics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * NonVerbalMetricsRepository - JPA Repository for NonVerbalMetrics entity operations
 */
@Repository
public interface NonVerbalMetricsRepository extends JpaRepository<NonVerbalMetrics, Long> {
    Optional<NonVerbalMetrics> findBySessionId(Long sessionId);
}
