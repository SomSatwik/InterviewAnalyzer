package com.interviewcoach.model;

import jakarta.persistence.*;
import lombok.*;

/**
 * VerbalMetrics Entity - Stores audio/speech analysis metrics
 */
@Entity
@Table(name = "verbal_metrics")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VerbalMetrics {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "session_id", nullable = false)
    private Long sessionId;

    @Column(name = "transcription", columnDefinition = "LONGTEXT")
    private String transcription;

    @Column(name = "speech_clarity_score")
    private Double speechClarityScore; // 0-100

    @Column(name = "filler_words_count")
    private Integer fillerWordsCount;

    @Column(name = "speaking_speed_wpm")
    private Double speakingSpeedWPM; // Words per minute

    @Column(name = "confidence_score")
    private Double confidenceScore; // 0-100

    @Column(name = "average_volume")
    private Double averageVolume; // 0-100

    @Column(name = "pause_count")
    private Integer pauseCount;

    @Column(name = "verbal_score")
    private Double verbalScore; // Final weighted score
}
