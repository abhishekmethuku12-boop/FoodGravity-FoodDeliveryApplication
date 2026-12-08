package com.foodgravity.customer.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.foodgravity.customer.dto.response.AdminCustomerResponse;
import com.foodgravity.customer.service.AdminCustomerService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/admin/customers")
@RequiredArgsConstructor
public class AdminCustomerController {

    private final AdminCustomerService adminCustomerService;

    // Get all customers
    @GetMapping
    public ResponseEntity<List<AdminCustomerResponse>> getAllCustomers() {

        return ResponseEntity.ok(
                adminCustomerService.getAllCustomers()
        );
    }

    // Get customer by ID
    @GetMapping("/{customerId}")
    public ResponseEntity<AdminCustomerResponse> getCustomerById(
            @PathVariable Long customerId) {

        return ResponseEntity.ok(
                adminCustomerService.getCustomerById(customerId)
        );
    }

    // Search customers
    @GetMapping("/search")
    public ResponseEntity<List<AdminCustomerResponse>> searchCustomers(
            @RequestParam String keyword) {

        return ResponseEntity.ok(
                adminCustomerService.searchCustomers(keyword)
        );
    }
}