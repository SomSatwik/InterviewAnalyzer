package com.interviewcoach.controller;

import com.interviewcoach.analyzer.NonVerbalAnalyzer;
import com.interviewcoach.model.FeedbackReport;
import com.interviewcoach.model.InterviewSession;
import com.interviewcoach.service.InterviewAnalysisService;
import com.interviewcoach.service.InterviewSessionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * InterviewController - REST API endpoints for interview sessions and analysis
 */
@Slf4j
@RestController
@RequestMapping("/interviews")
public class InterviewController {

    @Autowired
    private InterviewSessionService sessionService;

    @Autowired
    private InterviewAnalysisService analysisService;

    /**
     * Create a new interview session.
     * POST /api/interviews/sessions
     */
    @PostMapping("/sessions")
    public ResponseEntity<?> createSession(@RequestBody CreateSessionRequest request) {
        try {
            InterviewSession session = sessionService.createSession(
                    request.getUserId(),
                    request.getInterviewQuestion(),
                    request.getSessionTitle()
            );
            return ResponseEntity.status(HttpStatus.CREATED).body(session);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Prototype endpoint to simulate an interview analysis and return feedback.
     * POST /interviews/analyzeInterview
     * Body: { "sessionId": 123 }
     */
    @PostMapping("/analyzeInterview")
    public ResponseEntity<?> analyzeInterviewMock(@RequestBody Map<String, Object> body) {
        try {
            if (body == null || !body.containsKey("sessionId")) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("error", "Missing required field: sessionId"));
            }

            Number sid = (Number) body.get("sessionId");
            Long sessionId = sid.longValue();

            FeedbackReport report = analysisService.generateMockFeedbackReport(sessionId);

            return ResponseEntity.ok(Map.of(
                    "feedbackReport", report,
                    "readinessLevel", report.getReadinessLevel(),
                    "overallScore", report.getOverallScore()
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            log.error("Error in mock analysis", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Internal server error"));
        }
    }

    /**
     * Get a specific interview session.
     * GET /api/interviews/sessions/{sessionId}
     */
    @GetMapping("/sessions/{sessionId}")
    public ResponseEntity<?> getSession(@PathVariable Long sessionId) {
        try {
            InterviewSession session = sessionService.getSession(sessionId);
            return ResponseEntity.ok(session);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Get all sessions for a user.
     * GET /api/interviews/users/{userId}/sessions
     */
    @GetMapping("/users/{userId}/sessions")
    public ResponseEntity<?> getUserSessions(@PathVariable Long userId) {
        try {
            List<InterviewSession> sessions = sessionService.getUserSessions(userId);
            return ResponseEntity.ok(sessions);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Analyze an interview response.
     * POST /api/interviews/{sessionId}/analyze
     *
     * This endpoint receives:
     * - transcription: Transcribed audio response
     * - responseDurationSeconds: Duration of the response
     * - videoData: Mock video analysis data (face detection, eye contact, etc.)
     */
    @PostMapping("/{sessionId}/analyze")
    public ResponseEntity<?> analyzeInterview(@PathVariable Long sessionId,
                                             @RequestBody AnalyzeInterviewRequest request) {
        try {
            // Update session with response duration
            sessionService.completeSession(sessionId, request.getResponseDurationSeconds());

            // Convert request data to VideoAnalysisData
            NonVerbalAnalyzer.VideoAnalysisData videoData = new NonVerbalAnalyzer.VideoAnalysisData(
                    request.getTotalFrames(),
                    request.getFaceDetectionFrames(),
                    request.getAverageFaceDirection(),
                    request.getAverageHeadTilt(),
                    request.getExcessiveMovementCount(),
                    request.getGestureCount(),
                    request.getSmileFrames()
            );

            // Perform analysis
            InterviewAnalysisService.AnalysisResult result = analysisService.analyzeInterviewResponse(
                    sessionId,
                    request.getTranscription(),
                    videoData
            );

            return ResponseEntity.ok(result);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Get feedback report for a completed session.
     * GET /api/interviews/{sessionId}/feedback
     */
    @GetMapping("/{sessionId}/feedback")
    public ResponseEntity<?> getFeedback(@PathVariable Long sessionId) {
        try {
            FeedbackReport report = analysisService.getFeedbackReport(sessionId);
            return ResponseEntity.ok(report);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Request DTOs
     */
    public static class CreateSessionRequest {
        private Long userId;
        private String interviewQuestion;
        private String sessionTitle;

        // Getters and Setters
        public Long getUserId() {
            return userId;
        }

        public void setUserId(Long userId) {
            this.userId = userId;
        }

        public String getInterviewQuestion() {
            return interviewQuestion;
        }

        public void setInterviewQuestion(String interviewQuestion) {
            this.interviewQuestion = interviewQuestion;
        }

        public String getSessionTitle() {
            return sessionTitle;
        }

        public void setSessionTitle(String sessionTitle) {
            this.sessionTitle = sessionTitle;
        }
    }

    public static class AnalyzeInterviewRequest {
        private String transcription;
        private Integer responseDurationSeconds;
        private int totalFrames;
        private int faceDetectionFrames;
        private double averageFaceDirection;
        private double averageHeadTilt;
        private int excessiveMovementCount;
        private int gestureCount;
        private int smileFrames;

        // Getters and Setters
        public String getTranscription() {
            return transcription;
        }

        public void setTranscription(String transcription) {
            this.transcription = transcription;
        }

        public Integer getResponseDurationSeconds() {
            return responseDurationSeconds;
        }

        public void setResponseDurationSeconds(Integer responseDurationSeconds) {
            this.responseDurationSeconds = responseDurationSeconds;
        }

        public int getTotalFrames() {
            return totalFrames;
        }

        public void setTotalFrames(int totalFrames) {
            this.totalFrames = totalFrames;
        }

        public int getFaceDetectionFrames() {
            return faceDetectionFrames;
        }

        public void setFaceDetectionFrames(int faceDetectionFrames) {
            this.faceDetectionFrames = faceDetectionFrames;
        }

        public double getAverageFaceDirection() {
            return averageFaceDirection;
        }

        public void setAverageFaceDirection(double averageFaceDirection) {
            this.averageFaceDirection = averageFaceDirection;
        }

        public double getAverageHeadTilt() {
            return averageHeadTilt;
        }

        public void setAverageHeadTilt(double averageHeadTilt) {
            this.averageHeadTilt = averageHeadTilt;
        }

        public int getExcessiveMovementCount() {
            return excessiveMovementCount;
        }

        public void setExcessiveMovementCount(int excessiveMovementCount) {
            this.excessiveMovementCount = excessiveMovementCount;
        }

        public int getGestureCount() {
            return gestureCount;
        }

        public void setGestureCount(int gestureCount) {
            this.gestureCount = gestureCount;
        }

        public int getSmileFrames() {
            return smileFrames;
        }

        public void setSmileFrames(int smileFrames) {
            this.smileFrames = smileFrames;
        }
    }
}
