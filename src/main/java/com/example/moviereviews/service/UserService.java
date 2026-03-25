package com.example.moviereviews.service;

import com.example.moviereviews.domain.User;
import com.example.moviereviews.dto.requests.ChangeUserPasswordRequest;
import com.example.moviereviews.dto.requests.RegisterUserRequest;
import com.example.moviereviews.exception.ForbiddenException;
import com.example.moviereviews.exception.NotFoundException;
import com.example.moviereviews.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class UserService {

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository users, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User register(RegisterUserRequest req) {
        if (req.getUsername() == null || req.getUsername().isBlank())
            throw new IllegalArgumentException("username is required");
        if (req.getPassword() == null || req.getPassword().isBlank())
            throw new IllegalArgumentException("password is required");
        if (req.getDisplayName() == null || req.getDisplayName().isBlank())
            throw new IllegalArgumentException("displayName is required");

        User u = new User();
        u.setId(UUID.randomUUID());
        // NOTE: not hashing here; replace with encoder once Security is added
        u.setUsername(req.getUsername().trim());
        u.setPassword(passwordEncoder.encode(req.getPassword()));
        u.setDisplayName(req.getDisplayName().trim());
        u.setRole(req.getRole());
        return users.save(u);
    }

    @Transactional
    public void changePass(UUID userId, ChangeUserPasswordRequest req) {
        User u = users.findById(userId).orElseThrow(() -> new NotFoundException("User not found"));

        if (!passwordEncoder.matches(req.getCurrentPassword(), u.getPassword())) {
            throw new ForbiddenException("Current password is incorrect");
        }

        String newPassword = passwordEncoder.encode(req.getNewPassword());
        u.setPassword(newPassword);
        users.save(u);
    }

    @Transactional(readOnly = true)
    public User getOrThrow(UUID id) {
        return users.findById(id).orElseThrow(() -> new NotFoundException("User not found: " + id));
    }
}
