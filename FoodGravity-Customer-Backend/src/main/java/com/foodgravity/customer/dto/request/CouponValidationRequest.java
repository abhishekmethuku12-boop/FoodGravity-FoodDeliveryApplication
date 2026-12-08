package com.foodgravity.customer.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
public class CouponValidationRequest {

    @NotBlank(message = "Coupon code is required.")
    @Size(max = 50, message = "Coupon code cannot exceed 50 characters.")
    private String couponCode;
}