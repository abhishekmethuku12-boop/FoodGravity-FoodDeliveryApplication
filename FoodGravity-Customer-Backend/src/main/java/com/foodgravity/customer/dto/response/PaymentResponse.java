package com.foodgravity.customer.dto.response;

import java.math.BigDecimal;

import java.time.LocalDateTime;

import com.foodgravity.customer.entity.PaymentMethod;
import com.foodgravity.customer.entity.PaymentStatus;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
public class PaymentResponse {

    private Long paymentId;

    private Long orderId;

    private String orderNumber;

    private PaymentMethod paymentMethod;

    private PaymentStatus paymentStatus;

    private BigDecimal amount;

    private String transactionId;

    private String paymentGateway;

    private String failureReason;

    private LocalDateTime paidAt;

    private LocalDateTime createdAt;
    
    private LocalDateTime refundedAt;
    
    private String refundTransactionId;
    
    private String refundReason;
}