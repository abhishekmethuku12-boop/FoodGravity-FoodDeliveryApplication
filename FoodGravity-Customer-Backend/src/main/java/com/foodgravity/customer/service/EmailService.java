package com.foodgravity.customer.service;

public interface EmailService {
    void sendOtpEmail(String recipientEmail, String otp);
    void sendNotificationEmail(
            String recipientEmail,
            String subject,
            String message
    );

}
