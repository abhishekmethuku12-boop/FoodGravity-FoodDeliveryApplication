package com.foodgravity.customer.service;

import com.foodgravity.customer.dto.request.RegisterRequest;
import com.foodgravity.customer.dto.request.ResendOtpRequest;
import com.foodgravity.customer.dto.request.VerifyEmailRequest;
import com.foodgravity.customer.dto.request.LoginRequest;
import com.foodgravity.customer.dto.request.ForgotPasswordRequest;
import com.foodgravity.customer.dto.request.GoogleLoginRequest;
import com.foodgravity.customer.dto.request.ResetPasswordRequest;

import com.foodgravity.customer.dto.response.RegisterResponse;
import com.foodgravity.customer.dto.response.LoginResponse;

public interface AuthService {

    // 1. Customer Registration
    RegisterResponse register(RegisterRequest request);

    // 2. Email Verification
    void verifyEmail(VerifyEmailRequest request);

    // 3. Customer Login
    LoginResponse login(LoginRequest request);

    // 4. Forgot Password
    void forgotPassword(ForgotPasswordRequest request);

    // 5. Reset Password
    void resetPassword(ResetPasswordRequest request);
    void resendOtp(ResendOtpRequest request);
    
    LoginResponse googleLogin(GoogleLoginRequest request);
}