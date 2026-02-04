package com.interviewcoach.analyzer;

/**
 * Simple POJO representing key verbal metrics.
 */
public class VerbalMetrics {

    private int fillerWordCount;
    private double speakingRate;    // words per minute (WPM)
    private double confidenceScore;  // 0-100

    public VerbalMetrics() {
    }

    public VerbalMetrics(int fillerWordCount, double speakingRate, double confidenceScore) {
        this.fillerWordCount = fillerWordCount;
        this.speakingRate = speakingRate;
        this.confidenceScore = confidenceScore;
    }

    public int getFillerWordCount() {
        return fillerWordCount;
    }

    public void setFillerWordCount(int fillerWordCount) {
        this.fillerWordCount = fillerWordCount;
    }

    public double getSpeakingRate() {
        return speakingRate;
    }

    public void setSpeakingRate(double speakingRate) {
        this.speakingRate = speakingRate;
    }

    public double getConfidenceScore() {
        return confidenceScore;
    }

    public void setConfidenceScore(double confidenceScore) {
        this.confidenceScore = confidenceScore;
    }

    @Override
    public String toString() {
        return "VerbalMetrics{" +
                "fillerWordCount=" + fillerWordCount +
                ", speakingRate=" + speakingRate +
                ", confidenceScore=" + confidenceScore +
                '}';
    }
}
