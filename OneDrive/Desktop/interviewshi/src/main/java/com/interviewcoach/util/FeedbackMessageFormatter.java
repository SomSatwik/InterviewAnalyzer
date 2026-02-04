package com.interviewcoach.util;

/**
 * FeedbackMessageFormatter - Utility class for formatting feedback messages
 */
public class FeedbackMessageFormatter {

    /**
     * Formats a score with a visual bar representation.
     *
     * @param score The score (0-100)
     * @param label The label for the score
     * @return Formatted string with score and visual bar
     */
    public static String formatScoreWithBar(double score, String label) {
        int barLength = (int) (score / 10);
        StringBuilder bar = new StringBuilder();
        
        for (int i = 0; i < 10; i++) {
            if (i < barLength) {
                bar.append("█");
            } else {
                bar.append("░");
            }
        }
        
        return String.format("%s: %.1f%% [%s]", label, score, bar.toString());
    }

    /**
     * Creates a readiness summary message.
     *
     * @param readinessLevel The readiness level
     * @param score The overall score
     * @return A formatted summary message
     */
    public static String createReadinessSummary(String readinessLevel, double score) {
        return switch (readinessLevel) {
            case "INTERVIEW_READY" -> 
                String.format("🎯 INTERVIEW READY! Score: %.1f%% - You're well-prepared for your interview.", score);
            case "AVERAGE" -> 
                String.format("⚠ AVERAGE READINESS - Score: %.1f%% - There's room for improvement before your interview.", score);
            case "NEEDS_IMPROVEMENT" -> 
                String.format("❌ NEEDS IMPROVEMENT - Score: %.1f%% - Focus on the coaching tips to prepare better.", score);
            default -> String.format("Score: %.1f%%", score);
        };
    }

    /**
     * Formats confidence-based messaging.
     *
     * @param score The confidence score
     * @return Appropriate confidence message
     */
    public static String getConfidenceMessage(double score) {
        return switch ((int) (score / 20)) {
            case 5 -> "Excellent confidence! You speak with authority and conviction.";
            case 4 -> "Good confidence level. Your delivery is professional.";
            case 3 -> "Moderate confidence. Work on speaking more assertively.";
            case 2 -> "Low confidence detected. Practice will help build your presence.";
            default -> "Very low confidence. Consider more preparation and practice.";
        };
    }

    /**
     * Formats eye contact messaging.
     *
     * @param score The eye contact score
     * @return Appropriate eye contact message
     */
    public static String getEyeContactMessage(double score) {
        if (score >= 80) {
            return "Excellent eye contact - You maintain strong focus with the camera.";
        } else if (score >= 60) {
            return "Good eye contact - Generally focused on the camera.";
        } else if (score >= 40) {
            return "Fair eye contact - Some wandering attention detected.";
        } else {
            return "Poor eye contact - Look directly at the camera more frequently.";
        }
    }
}
