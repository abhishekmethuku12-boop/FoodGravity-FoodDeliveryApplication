package com.foodgravity.customer.controller;

import java.security.Principal;
import java.time.LocalDateTime;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import com.foodgravity.customer.dto.request.ChangePasswordRequest;
import com.foodgravity.customer.dto.response.ApiResponse;
import com.foodgravity.customer.service.CustomerAccountService;

@RestController
@RequestMapping("/api/v1/customers")
public class CustomerAccountController {

    private final CustomerAccountService customerAccountService;

    public CustomerAccountController(
            CustomerAccountService customerAccountService) {

        this.customerAccountService = customerAccountService;
    }

    // Change logged-in customer's password
    @PutMapping("/change-password")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            Principal principal,
            @Valid @RequestBody ChangePasswordRequest request) {

        String email = principal.getName();

        customerAccountService.changePassword(email, request);

        ApiResponse<Void> response =
                new ApiResponse<>(
                        true,
                        "Password changed successfully.",
                        null,
                        LocalDateTime.now()
                );

        return ResponseEntity.ok(response);
    }
}