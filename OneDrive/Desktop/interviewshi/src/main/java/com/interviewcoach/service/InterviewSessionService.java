package com.interviewcoach.service;

import com.interviewcoach.dao.InterviewSessionRepository;
import com.interviewcoach.dao.UserRepository;
import com.interviewcoach.model.InterviewSession;
import com.interviewcoach.model.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * InterviewSessionService - Manages interview session lifecycle
 */
@Slf4j
@Service
@Transactional
public class InterviewSessionService {

    @Autowired
    private InterviewSessionRepository sessionRepository;

    @Autowired
    private UserRepository userRepository;

    /**
     * Creates a new interview session for a user.
     *
     * @param userId The user ID
     * @param interviewQuestion The interview question to respond to
     * @param sessionTitle Title for the session
     * @return The created interview session
     */
    public InterviewSession createSession(Long userId, String interviewQuestion, String sessionTitle) {
        // Verify user exists
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));

        InterviewSession session = InterviewSession.builder()
                .userId(userId)
                .interviewQuestion(interviewQuestion)
                .sessionTitle(sessionTitle != null ? sessionTitle : "Interview Session - " + LocalDateTime.now())
                .status("ACTIVE")
                .startedAt(LocalDateTime.now())
                .build();

        InterviewSession savedSession = sessionRepository.save(session);
        log.info("Created new interview session: {} for user: {}", savedSession.getId(), userId);
        return savedSession;
    }

    /**
     * Completes an interview session.
     *
     * @param sessionId The session ID
     * @param responseDurationSeconds Duration of the response in seconds
     * @return The updated session
     */
    public InterviewSession completeSession(Long sessionId, Integer responseDurationSeconds) {
        InterviewSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Session not found with ID: " + sessionId));

        session.setStatus("COMPLETED");
        session.setEndedAt(LocalDateTime.now());
        if (responseDurationSeconds != null) {
            session.setResponseDurationSeconds(responseDurationSeconds);
        }

        InterviewSession updated = sessionRepository.save(session);
        log.info("Completed interview session: {}", sessionId);
        return updated;
    }

    /**
     * Retrieves a session by ID.
     *
     * @param sessionId The session ID
     * @return The interview session
     */
    public InterviewSession getSession(Long sessionId) {
        return sessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Session not found with ID: " + sessionId));
    }

    /**
     * Retrieves all sessions for a user.
     *
     * @param userId The user ID
     * @return List of interview sessions
     */
    public List<InterviewSession> getUserSessions(Long userId) {
        return sessionRepository.findUserSessionsByMostRecent(userId);
    }

    /**
     * Retrieves completed sessions for a user.
     *
     * @param userId The user ID
     * @return List of completed sessions
     */
    public List<InterviewSession> getCompletedSessions(Long userId) {
        return sessionRepository.findByUserIdAndStatus(userId, "COMPLETED");
    }
}
