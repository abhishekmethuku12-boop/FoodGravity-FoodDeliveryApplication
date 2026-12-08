package com.foodgravity.customer.dto.request;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.foodgravity.customer.entity.CouponApplicationType;
import com.foodgravity.customer.entity.CouponEligibilityType;
import com.foodgravity.customer.entity.DiscountType;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
public class CouponRequest {

    @Size(max = 50)
    private String couponCode;

    @Size(max = 500)
    private String description;

    @NotNull
    private DiscountType discountType;

    @NotNull
    private CouponApplicationType applicationType;

    @NotNull
    private CouponEligibilityType eligibilityType;

    @NotNull
    @DecimalMin(value = "0.00", inclusive = false)
    private BigDecimal discountValue;

    @NotNull
    @DecimalMin(value = "0.00")
    private BigDecimal minimumOrderAmount = BigDecimal.ZERO;

    @DecimalMin(value = "0.00", inclusive = false)
    private BigDecimal maximumDiscountAmount;

    @NotNull
    private LocalDateTime startDate;

    @NotNull
    private LocalDateTime endDate;

    @Positive
    private Integer overallUsageLimit;

    @Positive
    private Integer perCustomerUsageLimit;

    private boolean active = true;
}