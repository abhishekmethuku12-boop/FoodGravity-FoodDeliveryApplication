package com.foodgravity.customer.service.impl;

import java.util.Locale;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.foodgravity.customer.dto.request.ChangePasswordRequest;
import com.foodgravity.customer.entity.User;
import com.foodgravity.customer.exception.ResourceNotFoundException;
import com.foodgravity.customer.repository.UserRepository;
import com.foodgravity.customer.service.CustomerAccountService;

@Service
public class CustomerAccountServiceImpl implements CustomerAccountService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public CustomerAccountServiceImpl(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void changePassword(
            String email,
            ChangePasswordRequest request) {

        // Normalize email
        email = email.trim().toLowerCase(Locale.ROOT);

        // Find the logged-in customer
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer not found."));

        // Verify current password
        if (!passwordEncoder.matches(
                request.getCurrentPassword(),
                user.getPassword())) {

            throw new IllegalArgumentException(
                    "Current password is incorrect.");
        }

        // Check whether new password and confirmation match
        if (!request.getNewPassword().equals(
                request.getConfirmNewPassword())) {

            throw new IllegalArgumentException(
                    "New password and confirmation do not match.");
        }

        // Prevent using the current password again
        if (passwordEncoder.matches(
                request.getNewPassword(),
                user.getPassword())) {

            throw new IllegalArgumentException(
                    "New password must be different from the current password.");
        }

        // Encrypt the new password
        String encodedPassword =
                passwordEncoder.encode(request.getNewPassword());

        // Update customer password
        user.setPassword(encodedPassword);

        // Save updated customer
        userRepository.save(user);
    }
}