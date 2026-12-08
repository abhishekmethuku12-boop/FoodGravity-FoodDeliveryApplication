package com.foodgravity.customer.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.foodgravity.customer.entity.OrderStatus;
import com.foodgravity.customer.entity.PaymentMethod;
import com.foodgravity.customer.entity.PaymentStatus;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
public class OrderResponse {

    private Long orderId;

    private String orderNumber;

    private OrderStatus orderStatus;

    private PaymentMethod paymentMethod;

    private PaymentStatus paymentStatus;

    // Delivery details

    private String recipientName;

    private String mobileNumber;

    private String addressLine1;

    private String addressLine2;

    private String landmark;

    private String city;

    private String state;

    private String pincode;

    private String country;

    // Price details

    private BigDecimal subtotal;

    private BigDecimal discountAmount;

    private BigDecimal deliveryFee;

    private BigDecimal taxAmount;

    private BigDecimal totalAmount;

    private String couponCode;

    // Ordered food items

    private List<OrderItemResponse> items;

    private String specialInstructions;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}