package com.nutrova.backend.service;

import com.nutrova.backend.dto.*;
import com.nutrova.backend.model.User;
import com.nutrova.backend.repository.UserRepository;
import com.nutrova.backend.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    
    public AuthResponse signup(SignupRequest request) {
        // Check if username already exists
        if (userRepository.existsByUsername(request.getUsername())) {
            return new AuthResponse("Username is already taken!", false);
        }
        
        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            return new AuthResponse("Email is already registered!", false);
        }
        
        // Create new user with hashed password
        User user = new User(
            request.getUsername(),
            request.getEmail(),
            passwordEncoder.encode(request.getPassword())
        );
        
        User savedUser = userRepository.save(user);
        
        // Generate JWT token
        String token = jwtUtil.generateToken(
            savedUser.getId(),
            savedUser.getUsername(),
            savedUser.getEmail()
        );
        
        return new AuthResponse(
            "User registered successfully!",
            true,
            new UserResponse(savedUser),
            token
        );
    }
    
    public AuthResponse login(LoginRequest request) {
        // Find user by username or email
        Optional<User> userOptional = userRepository.findByUsernameOrEmail(
            request.getUsernameOrEmail(),
            request.getUsernameOrEmail()
        );
        
        if (userOptional.isEmpty()) {
            return new AuthResponse("Invalid username/email or password!", false);
        }
        
        User user = userOptional.get();
        
        // Check password with BCrypt
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            return new AuthResponse("Invalid username/email or password!", false);
        }
        
        // Update last login time
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);
        
        // Generate JWT token
        String token = jwtUtil.generateToken(
            user.getId(),
            user.getUsername(),
            user.getEmail()
        );
        
        return new AuthResponse(
            "Login successful!",
            true,
            new UserResponse(user),
            token
        );
    }
}
