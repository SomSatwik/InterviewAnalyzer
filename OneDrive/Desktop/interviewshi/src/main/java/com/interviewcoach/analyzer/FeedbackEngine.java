package com.interviewcoach.analyzer;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * FeedbackEngine - Generates actionable coaching tips and feedback
 * based on verbal and non-verbal analysis using rule-based logic.
 */
@Slf4j
@Component
public class FeedbackEngine {

    /**
     * Generates comprehensive feedback based on analysis results.
     *
     * @param verbalResult Verbal analysis results
     * @param nonverbalResult Non-verbal analysis results
     * @return FeedbackResult containing strengths, improvements, and coaching tips
     */
    public FeedbackResult generateFeedback(VerbalAnalyzer.VerbalAnalysisResult verbalResult,
                                          NonVerbalAnalyzer.NonVerbalAnalysisResult nonverbalResult) {
        FeedbackResult feedback = new FeedbackResult();

        // Extract scores
        double verbalScore = verbalResult.getVerbalScore();
        double nonverbalScore = nonverbalResult.getNonverbalScore();
        double clarityScore = verbalResult.getSpeechClarityScore();

        // Calculate overall readiness score
        double overallScore = (verbalScore * 0.4) + (nonverbalScore * 0.3) + (clarityScore * 0.3);
        feedback.setOverallScore(Math.min(100, Math.max(0, overallScore)));
        feedback.setVerbalScore(verbalScore);
        feedback.setNonverbalScore(nonverbalScore);
        feedback.setClarityScore(clarityScore);

        // Determine readiness level
        String readinessLevel = determineReadinessLevel(overallScore);
        feedback.setReadinessLevel(readinessLevel);

        // Generate coaching tips
        List<String> coachingTips = generateCoachingTips(verbalResult, nonverbalResult);
        feedback.setCoachingTips(coachingTips);

        // Identify strengths
        List<String> strengths = identifyStrengths(verbalResult, nonverbalResult);
        feedback.setStrengths(strengths);

        // Identify areas for improvement
        List<String> areasForImprovement = identifyAreasForImprovement(verbalResult, nonverbalResult);
        feedback.setAreasForImprovement(areasForImprovement);

        log.info("Feedback generated - Overall Score: {}, Readiness: {}", 
                String.format("%.2f", overallScore), readinessLevel);

        return feedback;
    }

    /**
     * Determines readiness level based on overall score.
     */
    private String determineReadinessLevel(double overallScore) {
        // Using switch-case as per requirements.
        // Map score buckets to user-friendly readiness labels:
        // 90-100 => Ready, 70-89 => Average, below 70 => Needs Improvement
        return switch ((int) (overallScore / 10)) {
            case 9, 10 -> "Ready"; // 90-100
            case 7, 8 -> "Average"; // 70-89
            case 6, 5, 4, 3, 2, 1, 0 -> "Needs Improvement"; // Below 70
            default -> "Needs Improvement";
        };
    }

    /**
     * Generates actionable coaching tips based on analysis results.
     */
    private List<String> generateCoachingTips(VerbalAnalyzer.VerbalAnalysisResult verbalResult,
                                             NonVerbalAnalyzer.NonVerbalAnalysisResult nonverbalResult) {
        List<String> tips = new ArrayList<>();

        // Verbal coaching tips using switch-case for filler words
        switch (verbalResult.getFillerWordsCount()) {
            case 0:
                tips.add("✓ EXCELLENT: No filler words detected. Maintain this clarity!");
                break;
            case 1, 2, 3:
                tips.add("GOOD: Minimal filler words detected. Continue this practice.");
                break;
            case 4, 5, 6, 7:
                tips.add("⚠ ACTION ITEM: Moderate filler words detected. Practice pausing for 1-2 seconds before speaking to gather your thoughts.");
                tips.add("TIP: When you feel an 'um' or 'uh' coming, pause instead. The silence is less noticeable than filler words.");
                break;
            default:
                tips.add("⚠ CRITICAL: High number of filler words detected. This indicates nervousness or lack of preparation.");
                tips.add("TIP: Practice answering common interview questions slowly and deliberately. Record yourself and listen for patterns.");
                tips.add("TECHNIQUE: Use the 'pause method' - when uncertain, pause for 2 seconds rather than filling with sounds.");
        }

        // Speaking speed coaching
        double wpm = verbalResult.getSpeakingSpeedWPM();
        if (wpm < 100) {
            tips.add("⚠ OBSERVATION: Speaking speed is slower than ideal (" + String.format("%.0f", wpm) + " WPM). " +
                    "Professional pace is 120-150 WPM.");
            tips.add("TIP: Practice speaking at a brisk, confident pace. This conveys competence and confidence.");
        } else if (wpm > 160) {
            tips.add("⚠ OBSERVATION: Speaking speed is faster than ideal (" + String.format("%.0f", wpm) + " WPM). " +
                    "This may indicate nervousness.");
            tips.add("TIP: Slow down deliberately. Take brief pauses between sentences to let your message sink in.");
        }

        // Confidence coaching
        double confidenceScore = verbalResult.getConfidenceScore();
        if (confidenceScore < 50) {
            tips.add("⚠ CRITICAL: Low confidence detected. Work on these areas:");
            tips.add("   • Practice your answers until they become natural");
            tips.add("   • Maintain steady voice tone and volume");
            tips.add("   • Minimize hesitations and filler words");
        } else if (confidenceScore < 75) {
            tips.add("⚠ ACTION ITEM: Moderate confidence level. Continue building on:");
            tips.add("   • More consistent speaking pace");
            tips.add("   • Fewer filler words");
            tips.add("   • Stronger conviction in your responses");
        }

        // Non-verbal coaching tips
        if (nonverbalResult.getEyeContactScore() < 60) {
            tips.add("⚠ ACTION ITEM: Low eye contact detected. Focus on looking directly at the camera lens.");
            tips.add("TIP: Place a small photo of a friendly face next to your camera as a focal point.");
        } else if (nonverbalResult.getEyeContactScore() < 80) {
            tips.add("GOOD: Eye contact is present. Keep maintaining focus on the camera.");
        }

        if (nonverbalResult.getPostureScore() < 60) {
            tips.add("⚠ ACTION ITEM: Posture needs improvement. Sit up straight with shoulders back.");
            tips.add("TIP: Ensure the camera is at eye level to maintain proper posture naturally.");
        } else if (nonverbalResult.getPostureScore() < 80) {
            tips.add("GOOD: Posture is acceptable. Maintain this professional bearing.");
        }

        if (nonverbalResult.getBodyLanguageScore() < 50) {
            tips.add("⚠ ACTION ITEM: Body language is stiff. Practice natural hand gestures while speaking.");
            tips.add("TIP: Use hand gestures to emphasize key points. This conveys enthusiasm and engagement.");
        } else if (nonverbalResult.getBodyLanguageScore() < 75) {
            tips.add("GOOD: Body language is generally positive. Continue using natural gestures.");
        }

        if (nonverbalResult.getExcessiveMovementCount() > 10) {
            tips.add("⚠ ACTION ITEM: Excessive movement detected. Try to keep movements purposeful and controlled.");
            tips.add("TIP: Avoid fidgeting or swaying. Sit still while maintaining natural gestures when appropriate.");
        }

        return tips;
    }

    /**
     * Identifies key strengths in the candidate's communication.
     */
    private List<String> identifyStrengths(VerbalAnalyzer.VerbalAnalysisResult verbalResult,
                                          NonVerbalAnalyzer.NonVerbalAnalysisResult nonverbalResult) {
        List<String> strengths = new ArrayList<>();

        // Verbal strengths
        if (verbalResult.getFillerWordsCount() <= 3) {
            strengths.add("Strong verbal clarity with minimal filler words");
        }

        if (verbalResult.getSpeakingSpeedWPM() >= 120 && verbalResult.getSpeakingSpeedWPM() <= 150) {
            strengths.add("Excellent speaking pace that demonstrates confidence");
        }

        if (verbalResult.getConfidenceScore() >= 80) {
            strengths.add("High confidence demonstrated throughout the response");
        }

        if (verbalResult.getWordCount() >= 100) {
            strengths.add("Comprehensive and detailed response showing thorough thinking");
        }

        // Non-verbal strengths
        if (nonverbalResult.getEyeContactScore() >= 80) {
            strengths.add("Strong eye contact maintained with the camera");
        }

        if (nonverbalResult.getPostureScore() >= 80) {
            strengths.add("Professional posture and body positioning");
        }

        if (nonverbalResult.getBodyLanguageScore() >= 80) {
            strengths.add("Effective use of body language and gestures");
        }

        if (nonverbalResult.getSmilingDetectedPercentage() >= 30) {
            strengths.add("Warm and approachable facial expressions");
        }

        if (strengths.isEmpty()) {
            strengths.add("You demonstrated effort in preparing for the interview");
        }

        return strengths;
    }

    /**
     * Identifies key areas for improvement.
     */
    private List<String> identifyAreasForImprovement(VerbalAnalyzer.VerbalAnalysisResult verbalResult,
                                                    NonVerbalAnalyzer.NonVerbalAnalysisResult nonverbalResult) {
        List<String> improvements = new ArrayList<>();

        // Verbal improvements
        if (verbalResult.getFillerWordsCount() > 7) {
            improvements.add("Reduce filler words (um, uh, like) through deliberate practice");
        }

        if (verbalResult.getSpeakingSpeedWPM() < 100) {
            improvements.add("Increase speaking pace to convey more confidence");
        }

        if (verbalResult.getSpeakingSpeedWPM() > 160) {
            improvements.add("Slow down speaking pace and add deliberate pauses");
        }

        if (verbalResult.getConfidenceScore() < 75) {
            improvements.add("Build confidence through more practice and preparation");
        }

        if (verbalResult.getWordCount() < 50) {
            improvements.add("Provide more detailed and comprehensive responses");
        }

        // Non-verbal improvements
        if (nonverbalResult.getEyeContactScore() < 70) {
            improvements.add("Improve eye contact by focusing on the camera lens");
        }

        if (nonverbalResult.getPostureScore() < 70) {
            improvements.add("Improve posture - sit up straight and position camera at eye level");
        }

        if (nonverbalResult.getBodyLanguageScore() < 70) {
            improvements.add("Use more natural and purposeful hand gestures");
        }

        if (nonverbalResult.getExcessiveMovementCount() > 10) {
            improvements.add("Reduce fidgeting and unnecessary movement");
        }

        if (improvements.isEmpty()) {
            improvements.add("Continue refining your overall presentation");
        }

        return improvements;
    }

    /**
     * Inner class to hold feedback results
     */
    public static class FeedbackResult {
        private double overallScore;
        private String readinessLevel;
        private double verbalScore;
        private double nonverbalScore;
        private double clarityScore;
        private List<String> strengths;
        private List<String> areasForImprovement;
        private List<String> coachingTips;

        // Getters and Setters
        public double getOverallScore() {
            return overallScore;
        }

        public void setOverallScore(double overallScore) {
            this.overallScore = overallScore;
        }

        public String getReadinessLevel() {
            return readinessLevel;
        }

        public void setReadinessLevel(String readinessLevel) {
            this.readinessLevel = readinessLevel;
        }

        public double getVerbalScore() {
            return verbalScore;
        }

        public void setVerbalScore(double verbalScore) {
            this.verbalScore = verbalScore;
        }

        public double getNonverbalScore() {
            return nonverbalScore;
        }

        public void setNonverbalScore(double nonverbalScore) {
            this.nonverbalScore = nonverbalScore;
        }

        public double getClarityScore() {
            return clarityScore;
        }

        public void setClarityScore(double clarityScore) {
            this.clarityScore = clarityScore;
        }

        public List<String> getStrengths() {
            return strengths;
        }

        public void setStrengths(List<String> strengths) {
            this.strengths = strengths;
        }

        public List<String> getAreasForImprovement() {
            return areasForImprovement;
        }

        public void setAreasForImprovement(List<String> areasForImprovement) {
            this.areasForImprovement = areasForImprovement;
        }

        public List<String> getCoachingTips() {
            return coachingTips;
        }

        public void setCoachingTips(List<String> coachingTips) {
            this.coachingTips = coachingTips;
        }
    }
}
