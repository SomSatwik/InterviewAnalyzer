package com.interviewcoach.analyzer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for VerbalAnalyzer
 */
class VerbalAnalyzerTest {

    private VerbalAnalyzer verbalAnalyzer;

    @BeforeEach
    void setUp() {
        verbalAnalyzer = new VerbalAnalyzer();
    }

    @Test
    void testAnalyzeTranscriptionWithGoodQuality() {
        String transcription = "I worked on a complex microservices project. We used Spring Boot to create " +
                "independent services. The main challenge was managing data consistency. I led the architecture " +
                "design and helped the team implement the solution. Through this project, I learned a lot about " +
                "system design and team collaboration. It was a great learning experience.";

        VerbalAnalyzer.VerbalAnalysisResult result = verbalAnalyzer.analyzeTranscription(transcription, 60);

        assertNotNull(result);
        assertEquals(62, result.getWordCount());
        assertTrue(result.getFillerWordsCount() <= 2);
        assertTrue(result.getSpeakingSpeedWPM() > 50);
        assertTrue(result.getVerbalScore() >= 0 && result.getVerbalScore() <= 100);
    }

    @Test
    void testAnalyzeTranscriptionWithFillerWords() {
        String transcription = "Um, I think, like, you know, we had to implement, uh, a system that was, " +
                "um, really complex. Like, we used Spring Boot, you know, and it was, uh, really good.";

        VerbalAnalyzer.VerbalAnalysisResult result = verbalAnalyzer.analyzeTranscription(transcription, 30);

        assertNotNull(result);
        assertTrue(result.getFillerWordsCount() >= 6);
        assertTrue(result.getConfidenceScore() < 70);
    }

    @Test
    void testAnalyzeTranscriptionWithEmptyText() {
        VerbalAnalyzer.VerbalAnalysisResult result = verbalAnalyzer.analyzeTranscription("", 60);

        assertNotNull(result);
        assertEquals(0, result.getWordCount());
    }

    @Test
    void testAnalyzeTranscriptionWithShortDuration() {
        String transcription = "I worked on projects.";
        VerbalAnalyzer.VerbalAnalysisResult result = verbalAnalyzer.analyzeTranscription(transcription, 5);

        assertNotNull(result);
        assertTrue(result.getSpeakingSpeedWPM() > 100);
    }
}
