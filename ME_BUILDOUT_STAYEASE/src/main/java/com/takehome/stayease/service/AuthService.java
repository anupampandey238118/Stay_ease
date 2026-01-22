package com.takehome.stayease.service;

import com.takehome.stayease.dto.*;
import com.takehome.stayease.entity.*;
import com.takehome.stayease.repository.UserRepository;
import com.takehome.stayease.config.JwtUtil;
import com.takehome.stayease.exception.BadRequestException;
import com.takehome.stayease.exception.ResourceNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        if (userRepository.existsByEmail(req.getEmail())) throw new BadRequestException("User already exists");

        validatePassword(req.getPassword());
        Role role = req.getRole() != null ? Role.valueOf(req.getRole().toUpperCase()) : Role.CUSTOMER;

        User user = User.builder()
                .email(req.getEmail())
                .password(passwordEncoder.encode(req.getPassword()))
                .firstName(req.getFirstName())
                .lastName(req.getLastName())
                .role(role)
                .build();

        userRepository.save(user);
        return new AuthResponse(jwtUtil.generateToken(user.getEmail(), role.name()));
    }

    public AuthResponse login(LoginRequest req) {
        User user = userRepository.findByEmail(req.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("Invalid credentials"));

        if (!passwordEncoder.matches(req.getPassword(), user.getPassword()))
            throw new ResourceNotFoundException("Invalid credentials");

        return new AuthResponse(jwtUtil.generateToken(user.getEmail(), user.getRole().name()));
    }

    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private void validatePassword(String password) {
        if (password == null || !password.matches("^(?=.*[0-9])(?=.*[A-Z])(?=.*[^a-zA-Z0-9]).{8,}$"))
            throw new BadRequestException("Password must be at least 8 chars, contain uppercase, number and special char");
    }
}
