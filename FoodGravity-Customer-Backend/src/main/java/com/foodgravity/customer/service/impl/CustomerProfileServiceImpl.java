package com.foodgravity.customer.service.impl;

import java.util.Locale;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.foodgravity.customer.dto.request.UpdateProfileRequest;
import com.foodgravity.customer.dto.response.CustomerProfileResponse;
import com.foodgravity.customer.entity.User;
import com.foodgravity.customer.exception.DuplicateResourceException;
import com.foodgravity.customer.exception.ResourceNotFoundException;
import com.foodgravity.customer.repository.UserRepository;
import com.foodgravity.customer.service.CustomerProfileService;

@Service
public class CustomerProfileServiceImpl implements CustomerProfileService {

    private final UserRepository userRepository;

    public CustomerProfileServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Get logged-in customer's profile
    @Override
    @Transactional(readOnly = true)
    public CustomerProfileResponse getMyProfile(String email) {

        email = email.trim().toLowerCase(Locale.ROOT);

        Optional<User> optionalUser = userRepository.findByEmail(email);

        if (optionalUser.isEmpty()) {
            throw new ResourceNotFoundException("Customer not found.");
        }

        User user = optionalUser.get();

        return mapToProfileResponse(user);
    }

    // Update logged-in customer's profile
    @Override
    @Transactional
    public CustomerProfileResponse updateMyProfile(
            String email,
            UpdateProfileRequest request) {

        // Normalize input
        email = email.trim().toLowerCase(Locale.ROOT);

        String fullName = request.getFullName().trim();
        String mobileNumber = request.getMobileNumber().trim();

        // Find logged-in customer
        Optional<User> optionalUser = userRepository.findByEmail(email);

        if (optionalUser.isEmpty()) {
            throw new ResourceNotFoundException("Customer not found.");
        }

        User user = optionalUser.get();

        // Check whether mobile number belongs to another customer
        Optional<User> existingUser =
                userRepository.findByMobileNumber(mobileNumber);

        if (existingUser.isPresent()
                && !existingUser.get().getId().equals(user.getId())) {

            throw new DuplicateResourceException(
                    "This mobile number is already registered."
            );
        }

        // Update permitted fields
        user.setFullName(fullName);
        user.setMobileNumber(mobileNumber);

        // Save updated customer
        User updatedUser = userRepository.save(user);

        // Return updated profile
        return mapToProfileResponse(updatedUser);
    }

    // Convert User entity into CustomerProfileResponse
    private CustomerProfileResponse mapToProfileResponse(User user) {

        CustomerProfileResponse response =
                new CustomerProfileResponse();

        response.setUserId(user.getId());
        response.setFullName(user.getFullName());
        response.setEmail(user.getEmail());
        response.setMobileNumber(user.getMobileNumber());
        response.setEmailVerified(user.isEmailVerified());
        response.setCreatedAt(user.getCreatedAt());

        return response;
    }
}