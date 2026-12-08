package com.foodgravity.customer.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.foodgravity.customer.entity.CouponUsage;

public interface CouponUsageRepository extends JpaRepository<CouponUsage, Long> {

    // Count total times a coupon has been used
    long countByCoupon_Id(Long couponId);

    // Count how many times a particular customer used a coupon
    long countByCoupon_IdAndUser_Id(Long couponId, Long userId);

}