package com.interviewcoach.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * InterviewSession Entity - Represents a mock interview session
 */
@Entity
@Table(name = "interview_sessions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InterviewSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "session_title")
    private String sessionTitle;

    @Column(name = "question")
    private String interviewQuestion;

    @Column(name = "response_duration_seconds")
    private Integer responseDurationSeconds;

    @Column(name = "started_at", nullable = false)
    private LocalDateTime startedAt;

    @Column(name = "ended_at")
    private LocalDateTime endedAt;

    @Column(name = "status")
    private String status; // ACTIVE, COMPLETED, INCOMPLETE

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        if (this.startedAt == null) {
            this.startedAt = LocalDateTime.now();
        }
        if (this.status == null) {
            this.status = "ACTIVE";
        }
    }
}
