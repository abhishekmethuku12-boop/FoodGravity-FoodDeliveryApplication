package com.foodgravity.customer.service.impl;

import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.foodgravity.customer.config.DeliveryProperties;
import com.foodgravity.customer.config.RestaurantProperties;
import com.foodgravity.customer.dto.response.OsrmRouteResponse;
import com.foodgravity.customer.service.DeliveryDistanceService;

@Service
public class DeliveryDistanceServiceImpl implements DeliveryDistanceService {

    private final RestClient restClient;
    private final RestaurantProperties restaurantProperties;

    public DeliveryDistanceServiceImpl(
            DeliveryProperties deliveryProperties,
            RestaurantProperties restaurantProperties) {

        this.restClient = RestClient.builder()
                .baseUrl(deliveryProperties.getOsrmBaseUrl())
                .defaultHeader(HttpHeaders.ACCEPT_ENCODING, "identity")
                .build();

        this.restaurantProperties = restaurantProperties;
    }

    @Override
    public double calculateDistanceInKm(
            Double customerLatitude,
            Double customerLongitude) {

        if (customerLatitude == null || customerLongitude == null) {
            throw new IllegalArgumentException(
                    "Customer coordinates are required.");
        }

        if (customerLatitude < -90 || customerLatitude > 90
                || customerLongitude < -180 || customerLongitude > 180) {

            throw new IllegalArgumentException(
                    "Invalid customer coordinates.");
        }

        String url = "/route/v1/driving/"
                + restaurantProperties.getLongitude() + ","
                + restaurantProperties.getLatitude() + ";"
                + customerLongitude + ","
                + customerLatitude
                + "?overview=false";

        OsrmRouteResponse response = restClient.get()
                .uri(url)
                .retrieve()
                .body(OsrmRouteResponse.class);

        if (response == null
                || !"Ok".equals(response.getCode())
                || response.getRoutes() == null
                || response.getRoutes().isEmpty()) {

            throw new IllegalStateException(
            "Unable to calculate delivery distance.");
        }

        double distanceInMeters =
                response.getRoutes().get(0).getDistance();

        return distanceInMeters / 1000.0;
    }
}