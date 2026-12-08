package com.foodgravity.customer.service;

import java.util.List;

import com.foodgravity.customer.dto.request.PlaceOrderRequest;
import com.foodgravity.customer.dto.response.OrderResponse;
import com.foodgravity.customer.entity.OrderStatus;

public interface OrderService {

    OrderResponse placeOrder(String email, PlaceOrderRequest request);

    List<OrderResponse> getMyOrders(String email);

    OrderResponse getOrderById(String email, Long orderId);

    OrderResponse cancelOrder(String email, Long orderId);

    // Admin updates order status
    OrderResponse updateOrderStatusByAdmin(
            Long orderId,
            OrderStatus newStatus
    );
}