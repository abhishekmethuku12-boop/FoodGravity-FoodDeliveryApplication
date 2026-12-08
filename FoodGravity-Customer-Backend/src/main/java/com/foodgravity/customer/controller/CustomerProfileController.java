package com.foodgravity.customer.controller;

import java.security.Principal;
import java.time.LocalDateTime;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import com.foodgravity.customer.dto.request.UpdateProfileRequest;
import com.foodgravity.customer.dto.response.ApiResponse;
import com.foodgravity.customer.dto.response.CustomerProfileResponse;
import com.foodgravity.customer.service.CustomerProfileService;

@RestController
@RequestMapping("/api/v1/customers")
public class CustomerProfileController {

    private final CustomerProfileService customerProfileService;

    public CustomerProfileController(
            CustomerProfileService customerProfileService) {

        this.customerProfileService = customerProfileService;
    }

    // Get logged-in customer's profile
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<CustomerProfileResponse>> getMyProfile(
            Principal principal) {

        String email = principal.getName();

        CustomerProfileResponse profile =
                customerProfileService.getMyProfile(email);

        ApiResponse<CustomerProfileResponse> response =
                new ApiResponse<>(
                        true,
                        "Customer profile retrieved successfully.",
                        profile,
                        LocalDateTime.now()
                );

        return ResponseEntity.ok(response);
    }

    // Update logged-in customer's profile
    @PutMapping("/me")
    public ResponseEntity<ApiResponse<CustomerProfileResponse>> updateMyProfile(
            Principal principal,
            @Valid @RequestBody UpdateProfileRequest request) {

        String email = principal.getName();

        CustomerProfileResponse updatedProfile =
                customerProfileService.updateMyProfile(email, request);

        ApiResponse<CustomerProfileResponse> response =
                new ApiResponse<>(
                        true,
                        "Customer profile updated successfully.",
                        updatedProfile,
                        LocalDateTime.now()
                );

        return ResponseEntity.ok(response);
    }
}