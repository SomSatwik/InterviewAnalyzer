package com.interviewcoach.config;

import com.interviewcoach.model.InterviewSession;
import com.interviewcoach.model.User;
import com.interviewcoach.dao.UserRepository;
import com.interviewcoach.dao.InterviewSessionRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * DataInitializer - Initializes the database with sample data on application startup
 */
@Slf4j
@Configuration
public class DataInitializer {

    /**
     * Creates sample users and sessions for testing.
     */
    @Bean
    public CommandLineRunner initializeData(UserRepository userRepository, 
                                           InterviewSessionRepository sessionRepository) {
        return args -> {
            // Check if data already exists
            if (userRepository.count() > 0) {
                log.info("Database already populated, skipping initialization");
                return;
            }

            log.info("Initializing database with sample data...");

            // Create sample users
            User user1 = User.builder()
                    .email("john.doe@example.com")
                    .firstName("John")
                    .lastName("Doe")
                    .jobTitle("Software Engineer")
                    .build();

            User user2 = User.builder()
                    .email("jane.smith@example.com")
                    .firstName("Jane")
                    .lastName("Smith")
                    .jobTitle("Product Manager")
                    .build();

            User user3 = User.builder()
                    .email("mike.johnson@example.com")
                    .firstName("Mike")
                    .lastName("Johnson")
                    .jobTitle("Data Scientist")
                    .build();

            User savedUser1 = userRepository.save(user1);
            User savedUser2 = userRepository.save(user2);
            User savedUser3 = userRepository.save(user3);

            log.info("Created 3 sample users");

            // Create sample interview sessions
            InterviewSession session1 = InterviewSession.builder()
                    .userId(savedUser1.getId())
                    .sessionTitle("Technical Interview Round 1")
                    .interviewQuestion("Tell me about your experience with Java Spring Boot")
                    .responseDurationSeconds(120)
                    .status("COMPLETED")
                    .build();

            InterviewSession session2 = InterviewSession.builder()
                    .userId(savedUser2.getId())
                    .sessionTitle("Behavioral Interview")
                    .interviewQuestion("Describe a situation where you had to make a difficult decision")
                    .responseDurationSeconds(90)
                    .status("COMPLETED")
                    .build();

            InterviewSession session3 = InterviewSession.builder()
                    .userId(savedUser3.getId())
                    .sessionTitle("Case Study Analysis")
                    .interviewQuestion("How would you approach analyzing a dataset with 10 million records?")
                    .responseDurationSeconds(180)
                    .status("COMPLETED")
                    .build();

            sessionRepository.save(session1);
            sessionRepository.save(session2);
            sessionRepository.save(session3);

            log.info("Created 3 sample interview sessions");
            log.info("Database initialization complete!");
        };
    }
}
