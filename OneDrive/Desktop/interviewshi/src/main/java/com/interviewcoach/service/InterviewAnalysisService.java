package com.interviewcoach.service;

import com.interviewcoach.analyzer.*;
import com.interviewcoach.dao.*;
import com.interviewcoach.model.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import com.interviewcoach.analyzer.ScoringEngine;

/**
 * InterviewAnalysisService - Orchestrates the complete interview analysis workflow.
 * Coordinates verbal analysis, non-verbal analysis, and feedback generation.
 */
@Slf4j
@Service
@Transactional
public class InterviewAnalysisService {

    @Autowired
    private VerbalAnalyzer verbalAnalyzer;

    @Autowired
    private NonVerbalAnalyzer nonVerbalAnalyzer;

    @Autowired
    private FeedbackEngine feedbackEngine;

    @Autowired
    private InterviewSessionRepository sessionRepository;

    @Autowired
    private VerbalMetricsRepository verbalMetricsRepository;

    @Autowired
    private NonVerbalMetricsRepository nonverbalMetricsRepository;

    @Autowired
    private FeedbackReportRepository feedbackReportRepository;

    /**
     * Analyzes a complete interview response and generates comprehensive feedback.
     *
     * @param sessionId The interview session ID
     * @param transcription The transcribed audio response
     * @param videoData Mock video analysis data
     * @return AnalysisResult containing all metrics and feedback
     */
    @Transactional
    public AnalysisResult analyzeInterviewResponse(Long sessionId, String transcription, 
                                                   NonVerbalAnalyzer.VideoAnalysisData videoData) {
        log.info("Starting analysis for session: {}", sessionId);

        // Fetch session to get duration
        Optional<InterviewSession> sessionOptional = sessionRepository.findById(sessionId);
        if (sessionOptional.isEmpty()) {
            log.error("Session not found: {}", sessionId);
            throw new IllegalArgumentException("Interview session not found with ID: " + sessionId);
        }

        InterviewSession session = sessionOptional.get();
        int durationSeconds = session.getResponseDurationSeconds() != null ? 
                            session.getResponseDurationSeconds() : 60;

        // Step 1: Analyze verbal communication
        log.debug("Analyzing verbal communication for session: {}", sessionId);
        VerbalAnalyzer.VerbalAnalysisResult verbalResult = verbalAnalyzer.analyzeTranscription(
                transcription, durationSeconds);

        // Step 2: Analyze non-verbal communication
        log.debug("Analyzing non-verbal communication for session: {}", sessionId);
        NonVerbalAnalyzer.NonVerbalAnalysisResult nonverbalResult = nonVerbalAnalyzer.analyzeVideo(
                videoData, durationSeconds);

        // Step 3: Generate feedback
        log.debug("Generating feedback for session: {}", sessionId);
        FeedbackEngine.FeedbackResult feedbackResult = feedbackEngine.generateFeedback(
                verbalResult, nonverbalResult);

        // Step 4: Save metrics to database
        saveVerbalMetrics(sessionId, verbalResult, transcription);
        saveNonverbalMetrics(sessionId, nonverbalResult);
        saveFeedbackReport(sessionId, session.getUserId(), feedbackResult);

        // Step 5: Update session status
        session.setStatus("COMPLETED");
        session.setEndedAt(LocalDateTime.now());
        sessionRepository.save(session);

        log.info("Analysis completed for session: {} - Overall Score: {}, Readiness: {}",
                sessionId, String.format("%.2f", feedbackResult.getOverallScore()), 
                feedbackResult.getReadinessLevel());

        // Build response
        return new AnalysisResult(verbalResult, nonverbalResult, feedbackResult, sessionId);
    }

        /**
         * Prototype: Generate mock verbal and non-verbal metrics, produce feedback,
         * score via ScoringEngine, persist and return a FeedbackReport.
         * This is intended for quick prototyping when real inputs are not available.
         */
        @Transactional
        public FeedbackReport generateMockFeedbackReport(Long sessionId) {
        log.info("Generating mock feedback report for session: {}", sessionId);

        // Basic validation and session lookup
        InterviewSession session = sessionRepository.findById(sessionId)
            .orElseThrow(() -> new IllegalArgumentException("Interview session not found: " + sessionId));

        // Create mocked verbal analysis result
        VerbalAnalyzer.VerbalAnalysisResult verbalResult = new VerbalAnalyzer.VerbalAnalysisResult();
        verbalResult.setWordCount(120);
        verbalResult.setSpeakingSpeedWPM(130.0);
        verbalResult.setFillerWordsCount(3);
        verbalResult.setSpeechClarityScore(90.0);
        verbalResult.setConfidenceScore(82.0);
        verbalResult.setVerbalScore( (90.0 * 0.3) + (82.0 * 0.4) + (85.0 * 0.3) ); // simple composition

        // Create mocked non-verbal analysis result
        NonVerbalAnalyzer.NonVerbalAnalysisResult nonverbalResult = new NonVerbalAnalyzer.NonVerbalAnalysisResult();
        nonverbalResult.setEyeContactScore(85.0);
        nonverbalResult.setPostureScore(80.0);
        nonverbalResult.setBodyLanguageScore(78.0);
        nonverbalResult.setFaceDetectedPercentage(95.0);
        nonverbalResult.setHeadTiltAverageDegrees(5.0);
        nonverbalResult.setExcessiveMovementCount(2);
        nonverbalResult.setSmilingDetectedPercentage(35.0);
        nonverbalResult.setGestureCount(8);
        nonverbalResult.setNonverbalScore((85.0 * 0.4) + (80.0 * 0.3) + (78.0 * 0.3));

        // Generate feedback using existing engine
        FeedbackEngine.FeedbackResult feedbackResult = feedbackEngine.generateFeedback(verbalResult, nonverbalResult);

        // Use ScoringEngine to compute a final normalized score and label
        ScoringEngine scoring = new ScoringEngine(); // default weights
        double finalScore = scoring.calculateScore(feedbackResult.getVerbalScore(),
            feedbackResult.getNonverbalScore(), feedbackResult.getClarityScore());
        String label = scoring.classify(finalScore);

        // Update feedback result with scoring engine output
        feedbackResult.setOverallScore(finalScore);
        feedbackResult.setReadinessLevel(label);

        // Persist metrics and report (reuse existing private helpers)
        saveVerbalMetrics(sessionId, verbalResult, "(mocked transcription)");
        saveNonverbalMetrics(sessionId, nonverbalResult);
        saveFeedbackReport(sessionId, session.getUserId(), feedbackResult);

        // Retrieve and return the saved report
        FeedbackReport report = feedbackReportRepository.findBySessionId(sessionId)
            .orElseThrow(() -> new IllegalStateException("Saved feedback report not found for session: " + sessionId));

        log.info("Mock feedback report generated for session: {} - Score: {}, Label: {}",
            sessionId, String.format("%.2f", finalScore), label);

        return report;
        }

    /**
     * Saves verbal metrics to the database.
     */
    private void saveVerbalMetrics(Long sessionId, VerbalAnalyzer.VerbalAnalysisResult verbalResult, 
                                  String transcription) {
        VerbalMetrics metrics = VerbalMetrics.builder()
                .sessionId(sessionId)
                .transcription(transcription)
                .speechClarityScore(verbalResult.getSpeechClarityScore())
                .fillerWordsCount(verbalResult.getFillerWordsCount())
                .speakingSpeedWPM(verbalResult.getSpeakingSpeedWPM())
                .confidenceScore(verbalResult.getConfidenceScore())
                .verbalScore(verbalResult.getVerbalScore())
                .build();

        verbalMetricsRepository.save(metrics);
        log.debug("Verbal metrics saved for session: {}", sessionId);
    }

    /**
     * Saves non-verbal metrics to the database.
     */
    private void saveNonverbalMetrics(Long sessionId, NonVerbalAnalyzer.NonVerbalAnalysisResult nonverbalResult) {
        NonVerbalMetrics metrics = NonVerbalMetrics.builder()
                .sessionId(sessionId)
                .eyeContactScore(nonverbalResult.getEyeContactScore())
                .postureScore(nonverbalResult.getPostureScore())
                .bodyLanguageScore(nonverbalResult.getBodyLanguageScore())
                .faceDetectedPercentage(nonverbalResult.getFaceDetectedPercentage())
                .headTiltAverageDegrees(nonverbalResult.getHeadTiltAverageDegrees())
                .excessiveMovementCount(nonverbalResult.getExcessiveMovementCount())
                .smilingDetectedPercentage(nonverbalResult.getSmilingDetectedPercentage())
                .gestureCount(nonverbalResult.getGestureCount())
                .nonverbalScore(nonverbalResult.getNonverbalScore())
                .build();

        nonverbalMetricsRepository.save(metrics);
        log.debug("Non-verbal metrics saved for session: {}", sessionId);
    }

    /**
     * Saves feedback report to the database.
     */
    private void saveFeedbackReport(Long sessionId, Long userId, FeedbackEngine.FeedbackResult feedbackResult) {
        FeedbackReport report = FeedbackReport.builder()
                .sessionId(sessionId)
                .userId(userId)
                .overallScore(feedbackResult.getOverallScore())
                .readinessLevel(feedbackResult.getReadinessLevel())
                .verbalScore(feedbackResult.getVerbalScore())
                .nonverbalScore(feedbackResult.getNonverbalScore())
                .clarityScore(feedbackResult.getClarityScore())
                .strengths(String.join("\n• ", feedbackResult.getStrengths()))
                .areasForImprovement(String.join("\n• ", feedbackResult.getAreasForImprovement()))
                .coachingTips(String.join("\n", feedbackResult.getCoachingTips()))
                .build();

        feedbackReportRepository.save(report);
        log.debug("Feedback report saved for session: {}", sessionId);
    }

    /**
     * Retrieves a previously generated feedback report for a session.
     */
    public FeedbackReport getFeedbackReport(Long sessionId) {
        return feedbackReportRepository.findBySessionId(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Feedback report not found for session: " + sessionId));
    }

    /**
     * Retrieves verbal metrics for a session.
     */
    public VerbalMetrics getVerbalMetrics(Long sessionId) {
        return verbalMetricsRepository.findBySessionId(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Verbal metrics not found for session: " + sessionId));
    }

    /**
     * Retrieves non-verbal metrics for a session.
     */
    public NonVerbalMetrics getNonverbalMetrics(Long sessionId) {
        return nonverbalMetricsRepository.findBySessionId(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Non-verbal metrics not found for session: " + sessionId));
    }

    /**
     * Inner class to hold complete analysis results
     */
    public static class AnalysisResult {
        private final VerbalAnalyzer.VerbalAnalysisResult verbalResult;
        private final NonVerbalAnalyzer.NonVerbalAnalysisResult nonverbalResult;
        private final FeedbackEngine.FeedbackResult feedbackResult;
        private final Long sessionId;

        public AnalysisResult(VerbalAnalyzer.VerbalAnalysisResult verbalResult,
                            NonVerbalAnalyzer.NonVerbalAnalysisResult nonverbalResult,
                            FeedbackEngine.FeedbackResult feedbackResult,
                            Long sessionId) {
            this.verbalResult = verbalResult;
            this.nonverbalResult = nonverbalResult;
            this.feedbackResult = feedbackResult;
            this.sessionId = sessionId;
        }

        public VerbalAnalyzer.VerbalAnalysisResult getVerbalResult() {
            return verbalResult;
        }

        public NonVerbalAnalyzer.NonVerbalAnalysisResult getNonverbalResult() {
            return nonverbalResult;
        }

        public FeedbackEngine.FeedbackResult getFeedbackResult() {
            return feedbackResult;
        }

        public Long getSessionId() {
            return sessionId;
        }
    }
}
