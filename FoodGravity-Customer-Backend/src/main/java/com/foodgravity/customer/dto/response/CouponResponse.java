package com.foodgravity.customer.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.foodgravity.customer.entity.CouponApplicationType;
import com.foodgravity.customer.entity.CouponEligibilityType;
import com.foodgravity.customer.entity.DiscountType;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
public class CouponResponse {

    private Long couponId;

    private String couponCode;

    private String description;

    private DiscountType discountType;

    private CouponApplicationType applicationType;

    private CouponEligibilityType eligibilityType;

    private BigDecimal discountValue;

    private BigDecimal minimumOrderAmount;

    private BigDecimal maximumDiscountAmount;

    private LocalDateTime startDate;

    private LocalDateTime endDate;

    private Integer overallUsageLimit;

    private Integer perCustomerUsageLimit;

    private Integer usedCount;

    private boolean active;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}