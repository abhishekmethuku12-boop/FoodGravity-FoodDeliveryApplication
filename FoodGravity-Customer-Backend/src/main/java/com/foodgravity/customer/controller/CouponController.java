package com.foodgravity.customer.controller;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.foodgravity.customer.dto.request.CouponValidationRequest;
import com.foodgravity.customer.dto.response.ApiResponse;
import com.foodgravity.customer.dto.response.CartResponse;
import com.foodgravity.customer.dto.response.CouponValidationResponse;
import com.foodgravity.customer.service.CouponService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/coupons")
@RequiredArgsConstructor
public class CouponController {

    private final CouponService couponService;

    // Validate coupon
    @PostMapping("/validate")
    public ResponseEntity<ApiResponse<CouponValidationResponse>> validateCoupon(
            @Valid @RequestBody CouponValidationRequest request,
            Authentication authentication) {

        CouponValidationResponse response = couponService.validateCoupon(
                authentication.getName(),
                request.getCouponCode());

        ApiResponse<CouponValidationResponse> apiResponse =
                new ApiResponse<>(
                        true,
                        "Coupon validated successfully.",
                        response,
                        LocalDateTime.now());

        return ResponseEntity.status(HttpStatus.OK).body(apiResponse);
    }

    // Apply coupon to cart
    @PostMapping("/apply")
    public ResponseEntity<ApiResponse<CartResponse>> applyCoupon(
            @Valid @RequestBody CouponValidationRequest request,
            Authentication authentication) {

        CartResponse response = couponService.applyCoupon(
                authentication.getName(),
                request.getCouponCode());

        ApiResponse<CartResponse> apiResponse =
                new ApiResponse<>(
                        true,
                        "Coupon applied successfully.",
                        response,
                        LocalDateTime.now());

        return ResponseEntity.status(HttpStatus.OK).body(apiResponse);
    }

    // Remove coupon from cart
    @DeleteMapping("/remove")
    public ResponseEntity<ApiResponse<CartResponse>> removeCoupon(
            Authentication authentication) {

        CartResponse response = couponService.removeCoupon(
                authentication.getName());

        ApiResponse<CartResponse> apiResponse =
                new ApiResponse<>(
                        true,
                        "Coupon removed successfully.",
                        response,
                        LocalDateTime.now());

        return ResponseEntity.status(HttpStatus.OK).body(apiResponse);
    }
}