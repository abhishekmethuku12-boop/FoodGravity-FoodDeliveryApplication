package com.foodgravity.customer.config;

import java.math.BigDecimal;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "foodgravity.delivery")
public class DeliveryProperties {

    private String osrmBaseUrl;

    private BigDecimal baseFee;

    private double slab1MaxKm;
    private double slab2MaxKm;
    private double slab3MaxKm;

    private double maximumDistanceKm;

    private BigDecimal slab2AdditionalFee;
    private BigDecimal slab3AdditionalFee;
    private BigDecimal slab4AdditionalFee;
}