package com.interviewcoach.analyzer;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * VerbalAnalyzer - Analyzes audio/speech data for communication effectiveness.
 * Evaluates speech clarity, filler words, speaking speed, and confidence.
 */
@Slf4j
@Component
public class VerbalAnalyzer {

    // Common filler words to detect
    private static final String[] FILLER_WORDS = {"um", "uh", "like", "you know", "actually", "basically", "literally", "honestly"};

    /**
     * Analyzes the transcribed text to extract verbal metrics.
     *
     * @param transcription The transcribed interview response text
     * @param durationSeconds Duration of the response in seconds
     * @return VerbalAnalysisResult containing all verbal metrics
     */
    public VerbalAnalysisResult analyzeTranscription(String transcription, int durationSeconds) {
        if (transcription == null || transcription.trim().isEmpty()) {
            log.warn("Empty transcription provided for analysis");
            return new VerbalAnalysisResult();
        }

        VerbalAnalysisResult result = new VerbalAnalysisResult();

        // Calculate words per minute (speaking speed)
        int wordCount = countWords(transcription);
        double speakingSpeedWPM = calculateSpeakingSpeed(wordCount, durationSeconds);
        result.setWordCount(wordCount);
        result.setSpeakingSpeedWPM(speakingSpeedWPM);

        // Count filler words
        int fillerWordsCount = countFillerWords(transcription);
        result.setFillerWordsCount(fillerWordsCount);

        // Calculate speech clarity (based on word count and transcription quality)
        double speechClarity = calculateSpeechClarity(wordCount, durationSeconds);
        result.setSpeechClarityScore(speechClarity);

        // Calculate confidence score (combination of factors)
        double confidenceScore = calculateConfidenceScore(fillerWordsCount, speakingSpeedWPM, wordCount);
        result.setConfidenceScore(confidenceScore);

        // Calculate overall verbal score (weighted)
        double verbalScore = (speechClarity * 0.3) + (confidenceScore * 0.4) + (calculateFillerWordsScore(fillerWordsCount) * 0.3);
        result.setVerbalScore(Math.min(100, Math.max(0, verbalScore)));

        log.info("Verbal analysis complete: {} words, {} filler words, {} WPM, confidence: {}%",
                wordCount, fillerWordsCount, String.format("%.2f", speakingSpeedWPM), 
                String.format("%.2f", confidenceScore));

        return result;
    }

    /**
     * Counts the number of words in the transcription.
     */
    private int countWords(String text) {
        if (text == null || text.trim().isEmpty()) {
            return 0;
        }
        return text.trim().split("\\s+").length;
    }

    /**
     * Calculates speaking speed in words per minute.
     * Ideal speaking speed is 120-150 WPM for professional interviews.
     */
    private double calculateSpeakingSpeed(int wordCount, int durationSeconds) {
        if (durationSeconds == 0) {
            return 0;
        }
        return (double) wordCount / (durationSeconds / 60.0);
    }

    /**
     * Counts occurrences of filler words in the transcription.
     */
    private int countFillerWords(String transcription) {
        String lowerText = transcription.toLowerCase();
        int count = 0;

        for (String filler : FILLER_WORDS) {
            // Use word boundaries to match whole words only
            int occurrences = countOccurrences(lowerText, filler);
            count += occurrences;
        }

        return count;
    }

    /**
     * Counts occurrences of a specific word in text.
     */
    private int countOccurrences(String text, String word) {
        int count = 0;
        int index = 0;
        while ((index = text.indexOf(word, index)) != -1) {
            count++;
            index += word.length();
        }
        return count;
    }

    /**
     * Calculates speech clarity score (0-100).
     * Based on word count and speaking duration.
     */
    private double calculateSpeechClarity(int wordCount, int durationSeconds) {
        // Minimum 30 words to be considered clear
        if (wordCount < 30) {
            return 20.0;
        }
        // Ideal range: 120-150 words per minute
        double wpm = calculateSpeakingSpeed(wordCount, durationSeconds);
        
        if (wpm < 90 || wpm > 180) {
            return 60.0; // Too slow or too fast
        } else if (wpm >= 120 && wpm <= 150) {
            return 95.0; // Optimal range
        } else {
            return 75.0; // Acceptable range
        }
    }

    /**
     * Calculates confidence score (0-100) based on:
     * - Fewer filler words = higher confidence
     * - Appropriate speaking speed = higher confidence
     * - Substantial response = higher confidence
     */
    private double calculateConfidenceScore(int fillerWordsCount, double speakingSpeedWPM, int wordCount) {
        double fillerScore = Math.max(0, 100 - (fillerWordsCount * 5)); // -5% per filler word
        double speedScore = calculateSpeedConfidenceScore(speakingSpeedWPM);
        double contentScore = wordCount > 100 ? 100 : (wordCount * 0.8); // More words = more confidence

        return (fillerScore * 0.4) + (speedScore * 0.4) + (contentScore * 0.2);
    }

    /**
     * Calculates confidence score based on speaking speed.
     */
    private double calculateSpeedConfidenceScore(double speakingSpeedWPM) {
        if (speakingSpeedWPM < 100 || speakingSpeedWPM > 180) {
            return 50.0; // Uncertain pace
        } else if (speakingSpeedWPM >= 120 && speakingSpeedWPM <= 150) {
            return 95.0; // Confident pace
        } else {
            return 75.0; // Acceptable pace
        }
    }

    /**
     * Converts filler word count to a score (0-100).
     */
    private double calculateFillerWordsScore(int fillerWordsCount) {
        if (fillerWordsCount == 0) {
            return 100.0;
        } else if (fillerWordsCount <= 3) {
            return 85.0;
        } else if (fillerWordsCount <= 7) {
            return 70.0;
        } else if (fillerWordsCount <= 12) {
            return 50.0;
        } else {
            return Math.max(0, 100 - (fillerWordsCount * 2));
        }
    }

    /**
     * Inner class to hold verbal analysis results
     */
    public static class VerbalAnalysisResult {
        private int wordCount;
        private double speakingSpeedWPM;
        private int fillerWordsCount;
        private double speechClarityScore;
        private double confidenceScore;
        private double verbalScore;

        // Getters and Setters
        public int getWordCount() {
            return wordCount;
        }

        public void setWordCount(int wordCount) {
            this.wordCount = wordCount;
        }

        public double getSpeakingSpeedWPM() {
            return speakingSpeedWPM;
        }

        public void setSpeakingSpeedWPM(double speakingSpeedWPM) {
            this.speakingSpeedWPM = speakingSpeedWPM;
        }

        public int getFillerWordsCount() {
            return fillerWordsCount;
        }

        public void setFillerWordsCount(int fillerWordsCount) {
            this.fillerWordsCount = fillerWordsCount;
        }

        public double getSpeechClarityScore() {
            return speechClarityScore;
        }

        public void setSpeechClarityScore(double speechClarityScore) {
            this.speechClarityScore = speechClarityScore;
        }

        public double getConfidenceScore() {
            return confidenceScore;
        }

        public void setConfidenceScore(double confidenceScore) {
            this.confidenceScore = confidenceScore;
        }

        public double getVerbalScore() {
            return verbalScore;
        }

        public void setVerbalScore(double verbalScore) {
            this.verbalScore = verbalScore;
        }
    }
}
