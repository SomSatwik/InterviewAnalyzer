package com.interviewcoach.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * FeedbackReport Entity - Stores comprehensive feedback and coaching tips
 */
@Entity
@Table(name = "feedback_reports")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FeedbackReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "session_id", nullable = false)
    private Long sessionId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "overall_score")
    private Double overallScore; // 0-100

    @Column(name = "readiness_level")
    private String readinessLevel; // NEEDS_IMPROVEMENT, AVERAGE, INTERVIEW_READY

    @Column(name = "verbal_score")
    private Double verbalScore; // 0-100 (40% weight)

    @Column(name = "nonverbal_score")
    private Double nonverbalScore; // 0-100 (30% weight)

    @Column(name = "clarity_score")
    private Double clarityScore; // 0-100 (30% weight)

    @Column(name = "strengths", columnDefinition = "LONGTEXT")
    private String strengths; // Key strengths identified

    @Column(name = "areas_for_improvement", columnDefinition = "LONGTEXT")
    private String areasForImprovement; // Areas needing work

    @Column(name = "coaching_tips", columnDefinition = "LONGTEXT")
    private String coachingTips; // Actionable recommendations

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}
