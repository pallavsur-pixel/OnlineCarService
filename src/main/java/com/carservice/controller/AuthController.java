package com.carservice.controller;

import com.carservice.dto.request.LoginRequest;
import com.carservice.dto.request.RegisterRequest;
import com.carservice.dto.response.ApiResponse;
import com.carservice.dto.response.AuthResponse;
import com.carservice.dto.response.UserResponse;
import com.carservice.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /** POST /api/auth/register — creates a new CUSTOMER account */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserResponse>> register(
            @Valid @RequestBody RegisterRequest request) {

        UserResponse user = authService.register(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(201, "Registration successful", user));
    }

    /** POST /api/auth/login — returns a JWT on valid credentials */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Valid @RequestBody LoginRequest request) {

        AuthResponse auth = authService.login(request);
        return ResponseEntity.ok(ApiResponse.success(200, "Login successful", auth));
    }
}
