package com.interviewcoach.analyzer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for FeedbackEngine
 */
class FeedbackEngineTest {

    private FeedbackEngine feedbackEngine;

    @BeforeEach
    void setUp() {
        feedbackEngine = new FeedbackEngine();
    }

    @Test
    void testGenerateFeedbackInterviewReady() {
        // Create high-quality results
        VerbalAnalyzer.VerbalAnalysisResult verbalResult = new VerbalAnalyzer.VerbalAnalysisResult();
        verbalResult.setVerbalScore(85.0);
        verbalResult.setSpeechClarityScore(90.0);
        verbalResult.setConfidenceScore(88.0);
        verbalResult.setFillerWordsCount(1);
        verbalResult.setSpeakingSpeedWPM(135.0);

        NonVerbalAnalyzer.NonVerbalAnalysisResult nonverbalResult = new NonVerbalAnalyzer.NonVerbalAnalysisResult();
        nonverbalResult.setNonverbalScore(82.0);
        nonverbalResult.setEyeContactScore(85.0);
        nonverbalResult.setPostureScore(80.0);
        nonverbalResult.setBodyLanguageScore(85.0);

        FeedbackEngine.FeedbackResult feedback = feedbackEngine.generateFeedback(verbalResult, nonverbalResult);

        assertNotNull(feedback);
        assertEquals("INTERVIEW_READY", feedback.getReadinessLevel());
        assertTrue(feedback.getOverallScore() >= 80);
        assertFalse(feedback.getCoachingTips().isEmpty());
        assertFalse(feedback.getStrengths().isEmpty());
    }

    @Test
    void testGenerateFeedbackNeedsImprovement() {
        // Create low-quality results
        VerbalAnalyzer.VerbalAnalysisResult verbalResult = new VerbalAnalyzer.VerbalAnalysisResult();
        verbalResult.setVerbalScore(45.0);
        verbalResult.setSpeechClarityScore(40.0);
        verbalResult.setConfidenceScore(50.0);
        verbalResult.setFillerWordsCount(15);
        verbalResult.setSpeakingSpeedWPM(95.0);

        NonVerbalAnalyzer.NonVerbalAnalysisResult nonverbalResult = new NonVerbalAnalyzer.NonVerbalAnalysisResult();
        nonverbalResult.setNonverbalScore(35.0);
        nonverbalResult.setEyeContactScore(40.0);
        nonverbalResult.setPostureScore(30.0);
        nonverbalResult.setBodyLanguageScore(35.0);

        FeedbackEngine.FeedbackResult feedback = feedbackEngine.generateFeedback(verbalResult, nonverbalResult);

        assertNotNull(feedback);
        assertEquals("NEEDS_IMPROVEMENT", feedback.getReadinessLevel());
        assertTrue(feedback.getOverallScore() < 60);
    }

    @Test
    void testGenerateFeedbackAverage() {
        // Create average results
        VerbalAnalyzer.VerbalAnalysisResult verbalResult = new VerbalAnalyzer.VerbalAnalysisResult();
        verbalResult.setVerbalScore(72.0);
        verbalResult.setSpeechClarityScore(70.0);
        verbalResult.setConfidenceScore(72.0);
        verbalResult.setFillerWordsCount(5);
        verbalResult.setSpeakingSpeedWPM(125.0);

        NonVerbalAnalyzer.NonVerbalAnalysisResult nonverbalResult = new NonVerbalAnalyzer.NonVerbalAnalysisResult();
        nonverbalResult.setNonverbalScore(68.0);
        nonverbalResult.setEyeContactScore(70.0);
        nonverbalResult.setPostureScore(65.0);
        nonverbalResult.setBodyLanguageScore(68.0);

        FeedbackEngine.FeedbackResult feedback = feedbackEngine.generateFeedback(verbalResult, nonverbalResult);

        assertNotNull(feedback);
        assertEquals("AVERAGE", feedback.getReadinessLevel());
        assertTrue(feedback.getOverallScore() >= 60 && feedback.getOverallScore() < 80);
    }
}
