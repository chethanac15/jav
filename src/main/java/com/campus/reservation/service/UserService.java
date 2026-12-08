package com.campus.reservation.service;

import com.campus.reservation.dto.RegisterRequest;
import com.campus.reservation.entity.*;
import com.campus.reservation.repository.UserRepository;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private final UserRepository users;
    private final PasswordEncoder encoder;

    public UserService(UserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    public void register(RegisterRequest request) {
        if (request.getRole() != Role.STUDENT && request.getRole() != Role.FACULTY) {
            throw new IllegalArgumentException("Choose Student or Faculty.");
        }
        if (request.getPassword().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("Use a password of at most 72 UTF-8 bytes.");
        }
        User user = new User();
        user.setEmail(normalizeEmail(request.getEmail()));
        if (users.existsByEmail(user.getEmail())) {
            throw new IllegalArgumentException("An account already uses this email.");
        }
        user.setFullName(request.getFullName().strip());
        user.setPassword(encoder.encode(request.getPassword()));
        user.setRole(request.getRole());
        user.setDepartment(request.getDepartment().strip());
        user.setIdentifier(request.getIdentifier().strip());
        users.save(user);
    }

    public User require(String email) {
        return users.findByEmail(normalizeEmail(email)).orElseThrow();
    }

    static String normalizeEmail(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }
}
