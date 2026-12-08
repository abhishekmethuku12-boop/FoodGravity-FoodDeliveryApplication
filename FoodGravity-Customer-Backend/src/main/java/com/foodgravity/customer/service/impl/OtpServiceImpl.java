package com.foodgravity.customer.service.impl;

import java.security.SecureRandom;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.foodgravity.customer.service.OtpService;

@Service
public class OtpServiceImpl implements OtpService {

    private final PasswordEncoder passwordEncoder;

    private final SecureRandom secureRandom = new SecureRandom();

    public OtpServiceImpl(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public String generateOtp() {

        int otp = 100000 + secureRandom.nextInt(900000);

        return String.valueOf(otp);
    }

    @Override
    public String hashOtp(String otp) {

        return passwordEncoder.encode(otp);
    }

    @Override
    public boolean verifyOtp(String otp, String otpHash) {

        return passwordEncoder.matches(otp, otpHash);
    }
}