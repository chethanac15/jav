package com.campus.reservation.service;

import com.campus.reservation.repository.UserRepository;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {
    private final UserRepository users;

    public CustomUserDetailsService(UserRepository users) { this.users = users; }

    @Override
    public UserDetails loadUserByUsername(String email) {
        var user = users.findByEmail(UserService.normalizeEmail(email))
                .orElseThrow(() -> new UsernameNotFoundException("Account unavailable"));
        return User.withUsername(user.getEmail()).password(user.getPassword())
                .roles(user.getRole().name()).disabled(!user.isEnabled()).build();
    }
}
