package com.foodgravity.customer.service;

import java.math.BigDecimal;

public interface DeliveryChargeService {

    BigDecimal calculateDeliveryFee(double distanceInKm);
}