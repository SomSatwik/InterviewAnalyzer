package com.interviewcoach.dao;

import com.interviewcoach.model.InterviewSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * InterviewSessionRepository - JPA Repository for InterviewSession entity operations
 */
@Repository
public interface InterviewSessionRepository extends JpaRepository<InterviewSession, Long> {
    List<InterviewSession> findByUserId(Long userId);
    
    @Query("SELECT s FROM InterviewSession s WHERE s.userId = :userId ORDER BY s.startedAt DESC")
    List<InterviewSession> findUserSessionsByMostRecent(@Param("userId") Long userId);
    
    List<InterviewSession> findByUserIdAndStatus(Long userId, String status);
}
