package com.foodgravity.customer.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.foodgravity.customer.dto.request.PlaceOrderRequest;
import com.foodgravity.customer.dto.response.ApiResponse;
import com.foodgravity.customer.dto.response.OrderResponse;
import com.foodgravity.customer.service.OrderService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    // Place a new order
    @PostMapping
    public ResponseEntity<ApiResponse<OrderResponse>> placeOrder(
            @Valid @RequestBody PlaceOrderRequest request,
            Authentication authentication) {

        OrderResponse response = orderService.placeOrder(
                authentication.getName(), request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(
                        true,
                        "Order placed successfully.",
                        response,
                        java.time.LocalDateTime.now()));
    }

    // Get customer's order history
    @GetMapping
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getMyOrders(
            Authentication authentication) {

        List<OrderResponse> response =
                orderService.getMyOrders(authentication.getName());

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Orders retrieved successfully.",
                        response,
                        java.time.LocalDateTime.now()));
    }

    // Get a specific order
    @GetMapping("/{orderId}")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrderById(
            @PathVariable Long orderId,
            Authentication authentication) {

        OrderResponse response = orderService.getOrderById(
                authentication.getName(), orderId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Order retrieved successfully.",
                        response,
                        java.time.LocalDateTime.now()));
    }

    // Cancel an order
    @PutMapping("/{orderId}/cancel")
    public ResponseEntity<ApiResponse<OrderResponse>> cancelOrder(
            @PathVariable Long orderId,
            Authentication authentication) {

        OrderResponse response = orderService.cancelOrder(
                authentication.getName(), orderId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Order cancelled successfully.",
                        response,
                        java.time.LocalDateTime.now()));
    }
}