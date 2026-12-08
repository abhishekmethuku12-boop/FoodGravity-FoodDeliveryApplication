package com.foodgravity.customer.service;

import java.util.List;

import com.foodgravity.customer.dto.request.ProcessPaymentRequest;
import com.foodgravity.customer.dto.response.PaymentResponse;

public interface PaymentService {

    PaymentResponse initiatePayment(String email, Long orderId);

    PaymentResponse processPayment(
            String email,
            Long paymentId,
            ProcessPaymentRequest request
    );

    PaymentResponse getPaymentById(String email, Long paymentId);
    
    PaymentResponse refundPayment(Long orderId, String refundReason);
    
    List<PaymentResponse> getPaymentsByOrder(String email, Long orderId);
}