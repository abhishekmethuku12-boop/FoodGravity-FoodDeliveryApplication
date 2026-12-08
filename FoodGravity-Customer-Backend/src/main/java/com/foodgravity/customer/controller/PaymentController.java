package com.foodgravity.customer.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.foodgravity.customer.dto.request.ProcessPaymentRequest;
import com.foodgravity.customer.dto.response.PaymentResponse;
import com.foodgravity.customer.service.PaymentService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    // Initiate payment
    @PostMapping("/orders/{orderId}/initiate")
    public ResponseEntity<PaymentResponse> initiatePayment(
            Authentication authentication,
            @PathVariable Long orderId) {

        PaymentResponse response = paymentService.initiatePayment(
                authentication.getName(), orderId);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Get payment by ID
    @GetMapping("/{paymentId}")
    public ResponseEntity<PaymentResponse> getPaymentById(
            Authentication authentication,
            @PathVariable Long paymentId) {

        PaymentResponse response = paymentService.getPaymentById(
                authentication.getName(), paymentId);

        return ResponseEntity.ok(response);
    }

    // Get all payments for an order
    @GetMapping("/orders/{orderId}")
    public ResponseEntity<List<PaymentResponse>> getPaymentsByOrder(
            Authentication authentication,
            @PathVariable Long orderId) {

        List<PaymentResponse> response = paymentService.getPaymentsByOrder(
                authentication.getName(), orderId);

        return ResponseEntity.ok(response);
    }
    @PostMapping("/{paymentId}/process")
    public ResponseEntity<PaymentResponse> processPayment(
            Authentication authentication,
            @PathVariable Long paymentId,
            @Valid @RequestBody ProcessPaymentRequest request) {

        PaymentResponse response = paymentService.processPayment(
                authentication.getName(),
                paymentId,
                request
        );

        return ResponseEntity.ok(response);
    }
}