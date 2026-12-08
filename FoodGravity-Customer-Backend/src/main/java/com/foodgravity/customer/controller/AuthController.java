package com.foodgravity.customer.controller;
import com.foodgravity.customer.dto.request.GoogleLoginRequest;

import java.time.LocalDateTime;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.foodgravity.customer.dto.request.*;
import com.foodgravity.customer.dto.response.*;
import com.foodgravity.customer.service.AuthService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // 1. Customer Registration
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<RegisterResponse>> register(
            @Valid @RequestBody RegisterRequest request) {

        RegisterResponse response = authService.register(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(new ApiResponse<>(
                        true,
                        "Registration successful. Please verify your email.",
                        response,
                        java.time.LocalDateTime.now()
                ));
    }

    // 2. Email Verification
    @PostMapping("/verify-email")
    public ResponseEntity<ApiResponse<Void>> verifyEmail(
            @Valid @RequestBody VerifyEmailRequest request) {

        authService.verifyEmail(request);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Email verified successfully.",
                        null,
                        java.time.LocalDateTime.now()
                )
        );
    }
    @PostMapping("/resend-otp")
    public ResponseEntity<ApiResponse<Void>> resendOtp(
            @Valid @RequestBody ResendOtpRequest request) {

        authService.resendOtp(request);

        ApiResponse<Void> response = new ApiResponse<>(
                true,
                "A new OTP has been sent to your email.",
                null,
                LocalDateTime.now()
        );

        return ResponseEntity.ok(response);
    }

    // 3. Customer Login
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(
            @Valid @RequestBody LoginRequest request) {

        LoginResponse loginResponse = authService.login(request);

        ApiResponse<LoginResponse> response = new ApiResponse<>(
                true,
                "Login successful.",
                loginResponse,
                LocalDateTime.now()
        );

        return ResponseEntity.ok(response);
    }

    // 4. Forgot Password
    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse<Void>> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request) {

        authService.forgotPassword(request);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "If the account exists, password reset instructions will be sent.",
                        null,
                        java.time.LocalDateTime.now()
                )
        );
    }

    // 5. Reset Password
    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse<Void>> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request) {

        authService.resetPassword(request);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Password reset successfully.",
                        null,
                        java.time.LocalDateTime.now()
                )
        );
    }
    
    @PostMapping("/google")
    public ResponseEntity<ApiResponse<LoginResponse>> googleLogin(
            @Valid @RequestBody GoogleLoginRequest request) {

        LoginResponse response = authService.googleLogin(request);

        ApiResponse<LoginResponse> apiResponse =
                new ApiResponse<>(
                        true,
                        "Google login successful.",
                        response,
                        LocalDateTime.now()
                );

        return ResponseEntity.ok(apiResponse);
    }}