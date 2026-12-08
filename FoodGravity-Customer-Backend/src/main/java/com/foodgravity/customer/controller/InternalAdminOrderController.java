package com.foodgravity.customer.controller;

import java.time.LocalDateTime;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.foodgravity.customer.dto.request.AdminOrderStatusUpdateRequest;
import com.foodgravity.customer.dto.response.ApiResponse;
import com.foodgravity.customer.dto.response.OrderResponse;
import com.foodgravity.customer.entity.OrderStatus;
import com.foodgravity.customer.service.OrderService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/admin/orders")
@RequiredArgsConstructor
public class InternalAdminOrderController {

    private final OrderService orderService;

    // Admin updates customer order status
    @PutMapping("/{orderId}/status")
    public ResponseEntity<ApiResponse<OrderResponse>> updateOrderStatus(
            @PathVariable Long orderId,
            @Valid @RequestBody AdminOrderStatusUpdateRequest request) {

        OrderStatus newStatus =
                OrderStatus.valueOf(request.getOrderStatus());

        OrderResponse response =
                orderService.updateOrderStatusByAdmin(
                        orderId,
                        newStatus);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Order status updated successfully.",
                        response,
                        LocalDateTime.now()
                )
        );
    }
}