package com.interviewcoach.service;

import com.interviewcoach.dao.UserRepository;
import com.interviewcoach.model.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * UserService - Manages user accounts and profiles
 */
@Slf4j
@Service
@Transactional
public class UserService {

    @Autowired
    private UserRepository userRepository;

    /**
     * Creates a new user account.
     *
     * @param email The user's email address
     * @param firstName The user's first name
     * @param lastName The user's last name
     * @param jobTitle The job title they're interviewing for
     * @return The created user
     */
    public User createUser(String email, String firstName, String lastName, String jobTitle) {
        // Check if user already exists
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("User with email already exists: " + email);
        }

        User user = User.builder()
                .email(email)
                .firstName(firstName)
                .lastName(lastName)
                .jobTitle(jobTitle)
                .build();

        User savedUser = userRepository.save(user);
        log.info("Created new user: {}", savedUser.getId());
        return savedUser;
    }

    /**
     * Retrieves a user by ID.
     *
     * @param userId The user ID
     * @return The user
     */
    public User getUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));
    }

    /**
     * Retrieves a user by email.
     *
     * @param email The user's email
     * @return The user
     */
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found with email: " + email));
    }

    /**
     * Updates user profile information.
     *
     * @param userId The user ID
     * @param firstName Updated first name
     * @param lastName Updated last name
     * @param jobTitle Updated job title
     * @return The updated user
     */
    public User updateUser(Long userId, String firstName, String lastName, String jobTitle) {
        User user = getUser(userId);

        if (firstName != null) {
            user.setFirstName(firstName);
        }
        if (lastName != null) {
            user.setLastName(lastName);
        }
        if (jobTitle != null) {
            user.setJobTitle(jobTitle);
        }

        User updated = userRepository.save(user);
        log.info("Updated user: {}", userId);
        return updated;
    }

    /**
     * Retrieves all users (for admin purposes).
     *
     * @return List of all users
     */
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
}
