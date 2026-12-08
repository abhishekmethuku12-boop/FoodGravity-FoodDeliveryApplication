package com.foodgravity.customer.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import com.foodgravity.customer.dto.request.AddressRequest;
import com.foodgravity.customer.dto.response.AddressResponse;
import com.foodgravity.customer.dto.response.ApiResponse;
import com.foodgravity.customer.service.AddressService;

@RestController
@RequestMapping("/api/v1/customers/addresses")
public class AddressController {

    private final AddressService addressService;

    public AddressController(AddressService addressService) {
        this.addressService = addressService;
    }

    // Add a new address
    @PostMapping
    public ResponseEntity<ApiResponse<AddressResponse>> addAddress(
            @Valid @RequestBody AddressRequest request,
            Principal principal) {

        AddressResponse data = addressService.addAddress(
                principal.getName(), request);

        ApiResponse<AddressResponse> response = new ApiResponse<>(
                true,
                "Address added successfully.",
                data,
                java.time.LocalDateTime.now());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Get all saved addresses
    @GetMapping
    public ResponseEntity<ApiResponse<List<AddressResponse>>> getAllAddresses(
            Principal principal) {

        List<AddressResponse> data =
                addressService.getAllAddresses(principal.getName());

        ApiResponse<List<AddressResponse>> response = new ApiResponse<>(
                true,
                "Addresses retrieved successfully.",
                data,
                java.time.LocalDateTime.now());

        return ResponseEntity.ok(response);
    }

    // Get a particular address
    @GetMapping("/{addressId}")
    public ResponseEntity<ApiResponse<AddressResponse>> getAddressById(
            @PathVariable Long addressId,
            Principal principal) {

        AddressResponse data = addressService.getAddressById(
                principal.getName(), addressId);

        ApiResponse<AddressResponse> response = new ApiResponse<>(
                true,
                "Address retrieved successfully.",
                data,
                java.time.LocalDateTime.now());

        return ResponseEntity.ok(response);
    }

    // Update an address
    @PutMapping("/{addressId}")
    public ResponseEntity<ApiResponse<AddressResponse>> updateAddress(
            @PathVariable Long addressId,
            @Valid @RequestBody AddressRequest request,
            Principal principal) {

        AddressResponse data = addressService.updateAddress(
                principal.getName(), addressId, request);

        ApiResponse<AddressResponse> response = new ApiResponse<>(
                true,
                "Address updated successfully.",
                data,
                java.time.LocalDateTime.now());

        return ResponseEntity.ok(response);
    }

    // Delete an address
    @DeleteMapping("/{addressId}")
    public ResponseEntity<ApiResponse<Void>> deleteAddress(
            @PathVariable Long addressId,
            Principal principal) {

        addressService.deleteAddress(principal.getName(), addressId);

        ApiResponse<Void> response = new ApiResponse<>(
                true,
                "Address deleted successfully.",
                null,
                java.time.LocalDateTime.now());

        return ResponseEntity.ok(response);
    }

    // Set an address as default
    @PutMapping("/{addressId}/default")
    public ResponseEntity<ApiResponse<AddressResponse>> setDefaultAddress(
            @PathVariable Long addressId,
            Principal principal) {

        AddressResponse data = addressService.setDefaultAddress(
                principal.getName(), addressId);

        ApiResponse<AddressResponse> response = new ApiResponse<>(
                true,
                "Default address updated successfully.",
                data,
                java.time.LocalDateTime.now());

        return ResponseEntity.ok(response);
    }
}