package com.foodgravity.customer.service;

import java.math.BigDecimal;

import com.foodgravity.customer.dto.request.CouponRequest;
import com.foodgravity.customer.dto.response.CartResponse;
import com.foodgravity.customer.dto.response.CouponResponse;
import com.foodgravity.customer.dto.response.CouponValidationResponse;

public interface CouponService {


    CouponResponse createCoupon(CouponRequest request);

    CouponResponse updateCoupon(Long couponId, CouponRequest request);

    CouponResponse getCouponById(Long couponId);

    CouponResponse updateCouponStatus(Long couponId, boolean active);

    CouponValidationResponse validateCoupon(String email, String couponCode);

    CartResponse applyCoupon(String email, String couponCode);

    CartResponse removeCoupon(String email);
}