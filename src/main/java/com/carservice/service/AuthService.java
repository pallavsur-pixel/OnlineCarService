package com.carservice.service;

import com.carservice.config.JwtTokenProvider;
import com.carservice.dto.request.LoginRequest;
import com.carservice.dto.request.RegisterRequest;
import com.carservice.dto.response.AuthResponse;
import com.carservice.dto.response.UserResponse;
import com.carservice.enums.Role;
import com.carservice.exception.DuplicateResourceException;
import com.carservice.exception.ResourceNotFoundException;
import com.carservice.model.User;
import com.carservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    /** Registers a new customer. Throws DuplicateResourceException if email already in use. */
    @Transactional
    public UserResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email already registered: " + request.getEmail());
        }

        User user = User.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .phone(request.getPhone())
                .role(Role.CUSTOMER)
                .build();

        User saved = userRepository.save(user);
        return toUserResponse(saved);
    }

    /** Validates credentials and returns a signed JWT. Throws ResourceNotFoundException on bad credentials. */
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new ResourceNotFoundException("Invalid email or password");
        }

        String token = jwtTokenProvider.generateToken(user.getId(), user.getRole().name());
        return AuthResponse.builder()
                .token(token)
                .role(user.getRole())
                .build();
    }

    // ── helpers ───────────────────────────────────────────────────────────────

    private UserResponse toUserResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .role(user.getRole())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
