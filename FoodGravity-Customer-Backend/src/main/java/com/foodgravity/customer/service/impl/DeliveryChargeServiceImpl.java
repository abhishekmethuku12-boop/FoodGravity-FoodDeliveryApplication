package com.foodgravity.customer.service.impl;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;

import com.foodgravity.customer.config.DeliveryProperties;
import com.foodgravity.customer.service.DeliveryChargeService;

@Service
public class DeliveryChargeServiceImpl implements DeliveryChargeService {

    private final DeliveryProperties deliveryProperties;

    public DeliveryChargeServiceImpl(
            DeliveryProperties deliveryProperties) {
        this.deliveryProperties = deliveryProperties;
    }

    @Override
    public BigDecimal calculateDeliveryFee(double distanceInKm) {

        if (!Double.isFinite(distanceInKm) || distanceInKm < 0) {
            throw new IllegalArgumentException(
                    "Invalid delivery distance.");
        }

        if (distanceInKm > deliveryProperties.getMaximumDistanceKm()) {
            throw new IllegalStateException(
                    "Sorry, your location is outside our delivery area.");
        }

        BigDecimal baseFee = deliveryProperties.getBaseFee();

        if (distanceInKm <= deliveryProperties.getSlab1MaxKm()) {
            return baseFee;
        }

        if (distanceInKm <= deliveryProperties.getSlab2MaxKm()) {
            return baseFee.add(
                    deliveryProperties.getSlab2AdditionalFee());
        }

        if (distanceInKm <= deliveryProperties.getSlab3MaxKm()) {
            return baseFee.add(
                    deliveryProperties.getSlab3AdditionalFee());
        }

        return baseFee.add(
                deliveryProperties.getSlab4AdditionalFee());
    }
}