package com.foodgravity.customer.service;

public interface OtpService {

    // Generate a secure 6-digit OTP
    String generateOtp();

    // Convert the OTP into a secure hash
    String hashOtp(String otp);

    // Verify the entered OTP against the stored hash
    boolean verifyOtp(String otp, String otpHash);
}