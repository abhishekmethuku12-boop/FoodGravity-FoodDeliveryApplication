package com.foodgravity.customer.service.impl;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import com.foodgravity.customer.service.EmailService;

@Service
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    public EmailServiceImpl(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Override
    public void sendOtpEmail(String recipientEmail, String otp) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo(recipientEmail);
        message.setSubject("Food Gravity - Email Verification");

        message.setText(
                "Hello,\n\n"
                + "Thank you for registering with Food Gravity.\n\n"
                + "Your email verification OTP is: " + otp + "\n\n"
                + "This OTP is valid for 2 minutes.\n\n"
                + "Please do not share this OTP with anyone.\n\n"
                + "Regards,\n"
                + "Food Gravity Team"
        );

        mailSender.send(message);
    }

    @Override
    public void sendNotificationEmail(
            String recipientEmail,
            String subject,
            String message) {

        SimpleMailMessage mailMessage = new SimpleMailMessage();

        mailMessage.setTo(recipientEmail);
        mailMessage.setSubject(subject);

        mailMessage.setText(
                "Hello,\n\n"
                + message
                + "\n\nThank you for choosing Food Gravity."
                + "\n\nRegards,\n"
                + "Food Gravity Team"
        );

        mailSender.send(mailMessage);
    }
}