package com.foodgravity.customer.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.foodgravity.customer.dto.request.DeliveryQuoteRequest;
import com.foodgravity.customer.dto.response.DeliveryQuoteResponse;
import com.foodgravity.customer.service.DeliveryQuoteService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/delivery")
@RequiredArgsConstructor
@Validated
public class DeliveryController {

    private final DeliveryQuoteService deliveryQuoteService;

    // Get delivery fee for selected customer location
    @PostMapping("/quote")
    public ResponseEntity<DeliveryQuoteResponse> getDeliveryQuote(
            @Valid @RequestBody DeliveryQuoteRequest request) {

        DeliveryQuoteResponse response =
                deliveryQuoteService.getDeliveryQuote(request);

        return ResponseEntity.ok(response);
    }
}