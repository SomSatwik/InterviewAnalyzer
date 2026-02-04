package com.interviewcoach.model;

import jakarta.persistence.*;
import lombok.*;

/**
 * NonVerbalMetrics Entity - Stores video/vision analysis metrics
 */
@Entity
@Table(name = "nonverbal_metrics")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NonVerbalMetrics {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "session_id", nullable = false)
    private Long sessionId;

    @Column(name = "face_detected_percentage")
    private Double faceDetectedPercentage; // % of frames with face

    @Column(name = "eye_contact_score")
    private Double eyeContactScore; // 0-100

    @Column(name = "posture_score")
    private Double postureScore; // 0-100

    @Column(name = "body_language_score")
    private Double bodyLanguageScore; // 0-100

    @Column(name = "head_tilt_average_degrees")
    private Double headTiltAverageDegrees;

    @Column(name = "excessive_movement_count")
    private Integer excessiveMovementCount;

    @Column(name = "smiling_detected_percentage")
    private Double smilingDetectedPercentage;

    @Column(name = "gesture_count")
    private Integer gestureCount;

    @Column(name = "nonverbal_score")
    private Double nonverbalScore; // Final weighted score
}
