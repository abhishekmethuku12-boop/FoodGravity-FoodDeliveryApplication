package com.foodgravity.customer.dto.response;

import java.math.BigDecimal;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DeliveryQuoteResponse {

    private double distanceInKm;

    private BigDecimal deliveryFee;

    private double maximumDeliveryDistanceKm;

    private boolean deliveryAvailable;

    private String message;
}