package com.foodgravity.customer.service;

public interface DeliveryDistanceService
{

    double calculateDistanceInKm(
            Double customerLatitude,
            Double customerLongitude);
}