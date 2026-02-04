package com.interviewcoach.util;

/**
 * ScoreCalculator - Utility class for computing interview readiness scores
 */
public class ScoreCalculator {

    /**
     * Calculates the final interview readiness score using the weighted formula:
     * Final Score = (Verbal Score * 0.4) + (Non-Verbal Score * 0.3) + (Clarity Score * 0.3)
     *
     * @param verbalScore The verbal communication score (0-100)
     * @param nonVerbalScore The non-verbal communication score (0-100)
     * @param clarityScore The speech clarity score (0-100)
     * @return The final readiness score (0-100)
     */
    public static double calculateReadinessScore(double verbalScore, double nonVerbalScore, double clarityScore) {
        double finalScore = (verbalScore * 0.4) + (nonVerbalScore * 0.3) + (clarityScore * 0.3);
        return Math.min(100, Math.max(0, finalScore));
    }

    /**
     * Determines readiness level based on score.
     *
     * @param score The readiness score (0-100)
     * @return The readiness level as a string
     */
    public static String getReadinessLevel(double score) {
        if (score >= 80) {
            return "INTERVIEW_READY";
        } else if (score >= 60) {
            return "AVERAGE";
        } else {
            return "NEEDS_IMPROVEMENT";
        }
    }

    /**
     * Calculates a percentage improvement from a previous score.
     *
     * @param previousScore The previous assessment score
     * @param currentScore The current assessment score
     * @return The percentage improvement
     */
    public static double calculateImprovement(double previousScore, double currentScore) {
        if (previousScore == 0) {
            return 0;
        }
        return ((currentScore - previousScore) / previousScore) * 100;
    }
}
