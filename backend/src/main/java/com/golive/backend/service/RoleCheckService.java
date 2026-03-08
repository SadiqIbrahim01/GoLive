package com.golive.backend.service;

import com.golive.backend.domain.user.User;
import com.golive.backend.domain.user.UserRole;
import com.golive.backend.exception.InsufficientPermissionsException;
import com.golive.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RoleCheckService {

    private final UserRepository userRepository;

    public boolean canStream(Long userId) {
        System.out.println("🔍 DEBUG: RoleCheckService.canStream called with userId: " + userId);

        Optional<User> userOpt = userRepository.findById(userId);
        System.out.println("🔍 DEBUG: User found in DB: " + userOpt.isPresent());

        if (userOpt.isPresent()) {
            User user = userOpt.get();
            System.out.println("🔍 DEBUG: User ID: " + user.getId());
            System.out.println("🔍 DEBUG: Username: " + user.getUsername());
            System.out.println("🔍 DEBUG: Role: " + user.getRole());
        } else {
            System.out.println("❌ DEBUG: User NOT FOUND for userId: " + userId);
        }

        return userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"))
                .getRole() == UserRole.STREAMER;
    }

    public void requireStreamerRole(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        System.out.println("🔍 DEBUG: requireStreamerRole - userId: " + user.getId() + ", username: " + user.getUsername() + ", role: " + user.getRole());

        if (!canStream(user.getId())) {
            throw new RuntimeException("User does not have streamer role");
        }
    }
}