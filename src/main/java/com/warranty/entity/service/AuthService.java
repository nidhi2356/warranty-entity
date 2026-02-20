package com.warranty.entity.service;

import com.warranty.entity.dto.AuthRequest;
import com.warranty.entity.dto.LoginResponse;
import com.warranty.entity.dto.UserRegistrationRequest;
import com.warranty.entity.model.User;
import com.warranty.entity.model.UserRole;
import com.warranty.entity.repository.UserRepository;
import com.warranty.entity.security.JwtUtil;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, 
                      JwtUtil jwtUtil, AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.authenticationManager = authenticationManager;
    }

    public LoginResponse registerUser(UserRegistrationRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("User with this email already exists");
        }

        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setGoogleId(request.getGoogleId());
        user.setUserRole(UserRole.NORMAL_USER); // Default to normal user
        user.setCreatedAt(LocalDateTime.now());

        User savedUser = userRepository.save(user);

        // Generate JWT token with role information
        String token = jwtUtil.generateToken(savedUser);

        return LoginResponse.fromUser(token, savedUser, "User registered successfully");
    }

    public LoginResponse authenticateUser(AuthRequest request) {
        // Authenticate user credentials
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        // Get the authenticated user from database to ensure we have the latest role information
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found after authentication"));

        // Generate JWT token with role information
        String token = jwtUtil.generateToken(user);

        // Update last login
        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user);

        return LoginResponse.fromUser(token, user, "Login successful");
    }

    public LoginResponse authenticateWithGoogle(String googleId, String email, String firstName, String lastName) {
        User user = userRepository.findByGoogleId(googleId)
                .orElseGet(() -> {
                    User newUser = new User();
                    newUser.setGoogleId(googleId);
                    newUser.setEmail(email);
                    newUser.setFirstName(firstName);
                    newUser.setLastName(lastName);
                    newUser.setUserRole(UserRole.NORMAL_USER); // Default to normal user
                    newUser.setCreatedAt(LocalDateTime.now());
                    return userRepository.save(newUser);
                });

        // Generate JWT token with role information
        String token = jwtUtil.generateToken(user);
        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user);

        return LoginResponse.fromUser(token, user, "Google authentication successful");
    }
}
