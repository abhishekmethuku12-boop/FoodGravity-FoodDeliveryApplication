package com.foodgravity.customer.dto.response;

import java.math.BigDecimal;

import com.foodgravity.customer.entity.CouponApplicationType;
import com.foodgravity.customer.entity.DiscountType;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
public class CouponValidationResponse {

    private Long couponId;

    private String couponCode;

    private DiscountType discountType;

    private CouponApplicationType applicationType;

    private BigDecimal orderAmount;

    private BigDecimal discountAmount;

    private BigDecimal payableAmount;

    private String message;
}