package com.interviewcoach;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main Application Entry Point for Interview Coach AI Platform.
 * This application analyzes verbal and non-verbal communication
 * during mock interviews and provides actionable feedback.
 */
@SpringBootApplication
public class InterviewCoachApplication {

    public static void main(String[] args) {
        SpringApplication.run(InterviewCoachApplication.class, args);
    }
}
