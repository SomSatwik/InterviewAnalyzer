package com.interviewcoach.analyzer;

/**
 * ScoringEngine - independent utility to compute a final interview readiness
 * score from verbal, non-verbal and clarity scores and classify the result.
 *
 * Design goals:
 * - Simple, reusable and independent (no framework annotations).
 * - Configurable weights with sensible defaults (verbal=0.4, nonverbal=0.3, clarity=0.3).
 */
public class ScoringEngine {

    private final double verbalWeight;
    private final double nonVerbalWeight;
    private final double clarityWeight;

    /**
     * Default constructor using recommended weights.
     */
    public ScoringEngine() {
        this(0.4, 0.3, 0.3);
    }

    /**
     * Construct with custom weights. Weights should sum to 1.0 (approximately).
     */
    public ScoringEngine(double verbalWeight, double nonVerbalWeight, double clarityWeight) {
        double sum = verbalWeight + nonVerbalWeight + clarityWeight;
        if (sum <= 0) {
            throw new IllegalArgumentException("Weights must sum to a positive value");
        }
        // Normalize weights so callers need not worry about exact sum
        this.verbalWeight = verbalWeight / sum;
        this.nonVerbalWeight = nonVerbalWeight / sum;
        this.clarityWeight = clarityWeight / sum;
    }

    /**
     * Calculate final readiness score (0-100) using a weighted average.
     * Inputs are expected in the 0-100 range; values will be clamped.
     *
     * @param verbalScore    verbal score (0-100)
     * @param nonVerbalScore non-verbal score (0-100)
     * @param clarityScore   clarity score (0-100)
     * @return final score (0-100)
     */
    public double calculateScore(double verbalScore, double nonVerbalScore, double clarityScore) {
        double v = clamp(verbalScore);
        double n = clamp(nonVerbalScore);
        double c = clamp(clarityScore);

        double weighted = (v * verbalWeight) + (n * nonVerbalWeight) + (c * clarityWeight);
        return clamp(weighted);
    }

    /**
     * Classify a numeric score into a readiness category.
     * - 90-100 => "Ready"
     * - 70-89  => "Average"
     * - 0-69   => "Needs Improvement"
     *
     * @param score score (0-100)
     * @return readiness label
     */
    public String classify(double score) {
        double s = clamp(score);
        if (s >= 90.0) return "Ready";
        if (s >= 70.0) return "Average";
        return "Needs Improvement";
    }

    private double clamp(double value) {
        if (Double.isNaN(value) || value <= 0) return 0.0;
        if (value >= 100.0) return 100.0;
        return value;
    }
}
