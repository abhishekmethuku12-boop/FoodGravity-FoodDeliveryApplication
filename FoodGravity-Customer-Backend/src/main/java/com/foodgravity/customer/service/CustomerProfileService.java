package com.foodgravity.customer.service;

import com.foodgravity.customer.dto.request.UpdateProfileRequest;
import com.foodgravity.customer.dto.response.CustomerProfileResponse;

public interface CustomerProfileService {

    // Retrieve logged-in customer's profile
    CustomerProfileResponse getMyProfile(String email);

    // Update logged-in customer's profile
    CustomerProfileResponse updateMyProfile(
            String email,
            UpdateProfileRequest request
    );
}