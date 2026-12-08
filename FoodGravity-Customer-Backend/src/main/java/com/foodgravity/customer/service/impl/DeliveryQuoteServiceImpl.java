package com.foodgravity.customer.service.impl;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;

import com.foodgravity.customer.config.DeliveryProperties;
import com.foodgravity.customer.dto.request.DeliveryQuoteRequest;
import com.foodgravity.customer.dto.response.DeliveryQuoteResponse;
import com.foodgravity.customer.service.DeliveryChargeService;
import com.foodgravity.customer.service.DeliveryDistanceService;
import com.foodgravity.customer.service.DeliveryQuoteService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DeliveryQuoteServiceImpl implements DeliveryQuoteService {

    private final DeliveryDistanceService deliveryDistanceService;
    private final DeliveryChargeService deliveryChargeService;
    private final DeliveryProperties deliveryProperties;

    @Override
    public DeliveryQuoteResponse getDeliveryQuote(
            DeliveryQuoteRequest request) {

        // Calculate road distance using OSRM
        double distanceInKm =
                deliveryDistanceService.calculateDistanceInKm(
                        request.getLatitude(),
                        request.getLongitude());

        DeliveryQuoteResponse response = new DeliveryQuoteResponse();

        response.setDistanceInKm(distanceInKm);
        response.setMaximumDeliveryDistanceKm(
                deliveryProperties.getMaximumDistanceKm());

        // Check maximum delivery distance
        if (distanceInKm > deliveryProperties.getMaximumDistanceKm()) {

            response.setDeliveryAvailable(false);
            response.setDeliveryFee(null);
            response.setMessage(
                    "Sorry, delivery is not available at your location.");

            return response;
        }

        // Calculate delivery fee
        BigDecimal deliveryFee =
                deliveryChargeService.calculateDeliveryFee(distanceInKm);

        response.setDeliveryFee(deliveryFee);
        response.setDeliveryAvailable(true);
        response.setMessage(
                "Delivery is available at your location.");

        return response;
    }
}