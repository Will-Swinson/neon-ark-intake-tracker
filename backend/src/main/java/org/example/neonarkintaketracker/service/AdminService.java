package org.example.neonarkintaketracker.service;

import org.example.neonarkintaketracker.dto.UserResponse;
import org.example.neonarkintaketracker.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service for administrative queries that operate across all system users.
 * Does not perform mutations — admin read-only access to user data.
 */
@Service
public class AdminService {

    private final UserRepository userRepository;

    public AdminService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(u -> new UserResponse(u.getId(), u.getFullName(), u.getEmail(), u.getPhone(), u.getRole()))
                .toList();
    }
}
