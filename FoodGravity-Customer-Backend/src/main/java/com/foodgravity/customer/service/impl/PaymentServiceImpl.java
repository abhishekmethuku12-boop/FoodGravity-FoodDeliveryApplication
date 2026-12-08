
package com.foodgravity.customer.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.foodgravity.customer.dto.request.ProcessPaymentRequest;
import com.foodgravity.customer.dto.response.PaymentResponse;
import com.foodgravity.customer.entity.Order;
import com.foodgravity.customer.entity.OrderStatus;
import com.foodgravity.customer.entity.Payment;
import com.foodgravity.customer.entity.PaymentMethod;
import com.foodgravity.customer.entity.PaymentStatus;
import com.foodgravity.customer.entity.User;
import com.foodgravity.customer.exception.ResourceNotFoundException;
import com.foodgravity.customer.notification.NotificationService;
import com.foodgravity.customer.repository.OrderRepository;
import com.foodgravity.customer.repository.PaymentRepository;
import com.foodgravity.customer.repository.UserRepository;
import com.foodgravity.customer.service.PaymentService;

import jakarta.persistence.EntityManager;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final EntityManager entityManager;

    // Notification service
    private final NotificationService notificationService;

    // 1. Initiate payment
    @Override
    @Transactional
    public PaymentResponse initiatePayment(String email, Long orderId) {

        // Find customer
        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Customer not found."));

        // Lock order to prevent simultaneous payment initiation
        Order order = orderRepository.findByIdAndUserIdForUpdate(
                orderId, user.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Order not found."));

        // Prevent online payment initiation for COD orders
        if (order.getPaymentMethod() == PaymentMethod.CASH_ON_DELIVERY) {
            throw new IllegalStateException(
                    "COD orders do not require online payment initiation.");
        }

        // Prevent payment for cancelled orders
        if (order.getOrderStatus() == OrderStatus.CANCELLED) {
            throw new IllegalStateException(
                    "Payment cannot be initiated for a cancelled order.");
        }

        // Prevent duplicate successful payments
        if (order.getPaymentStatus() == PaymentStatus.SUCCESS) {
            throw new IllegalStateException(
                    "Payment has already been completed for this order.");
        }

        // Find existing payment attempts
        List<Payment> existingPayments =
                paymentRepository.findByOrderIdOrderByCreatedAtDesc(orderId);

        // Return an existing pending payment if available
        for (Payment existingPayment : existingPayments) {

            if (existingPayment.getPaymentStatus() == PaymentStatus.PENDING) {
                return mapToPaymentResponse(existingPayment);
            }
        }

        // Create a new payment attempt
        Payment payment = new Payment();

        payment.setOrder(order);
        payment.setPaymentMethod(order.getPaymentMethod());
        payment.setPaymentStatus(PaymentStatus.PENDING);
        payment.setAmount(order.getTotalAmount());

        payment = paymentRepository.save(payment);

        // Reset order payment status for retry
        order.setPaymentStatus(PaymentStatus.PENDING);
        orderRepository.save(order);

        return mapToPaymentResponse(payment);
    }

    // 2. Process dummy payment
    @Override
    @Transactional
    public PaymentResponse processPayment(
            String email,
            Long paymentId,
            ProcessPaymentRequest request) {

        // Find customer
        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Customer not found."));

        // Find payment
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Payment not found."));

        // Get associated order
        Order initialOrder = payment.getOrder();

        // Verify payment ownership
        if (!initialOrder.getUser().getId().equals(user.getId())) {
            throw new ResourceNotFoundException("Payment not found.");
        }

        // Lock the associated order
        Order order = orderRepository.findByIdAndUserIdForUpdate(
                initialOrder.getId(), user.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Order not found."));

        // Refresh records after acquiring the lock.
        entityManager.refresh(order);
        entityManager.refresh(payment);

        // Prevent payment for cancelled orders
        if (order.getOrderStatus() == OrderStatus.CANCELLED) {
            throw new IllegalStateException(
                    "Payment cannot be processed for a cancelled order.");
        }

        // Prevent processing an already completed payment
        if (payment.getPaymentStatus() != PaymentStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending payments can be processed.");
        }

        // Prevent another successful payment for the same order
        if (order.getPaymentStatus() == PaymentStatus.SUCCESS) {
            throw new IllegalStateException(
                    "Payment has already been completed for this order.");
        }

        // Prevent COD online payment processing
        if (payment.getPaymentMethod() == PaymentMethod.CASH_ON_DELIVERY) {
            throw new IllegalStateException(
                    "COD payments cannot be processed online.");
        }

        // Generate dummy transaction ID
        String transactionId = "DUMMY-" +
                UUID.randomUUID().toString()
                        .substring(0, 8).toUpperCase();

        payment.setTransactionId(transactionId);
        payment.setPaymentGateway("DUMMY");

        // Simulate payment success or failure
        if (Boolean.TRUE.equals(request.getSuccessful())) {

            // Payment successful
            payment.setPaymentStatus(PaymentStatus.SUCCESS);
            payment.setPaidAt(LocalDateTime.now());

            // Update order payment details
            order.setPaymentStatus(PaymentStatus.SUCCESS);
            order.setPaymentTransactionId(transactionId);

        } else {

            // Payment failed
            payment.setPaymentStatus(PaymentStatus.FAILED);
            payment.setFailureReason("Dummy payment failed.");

            // Update order payment status
            order.setPaymentStatus(PaymentStatus.FAILED);
        }

        // Save payment and order
        paymentRepository.save(payment);
        orderRepository.save(order);

        // Create payment notification
        if (payment.getPaymentStatus() == PaymentStatus.SUCCESS) {

            notificationService.createNotification(
                    user.getId(),
                    order.getId(),
                    "Payment Successful!",
                    "Your payment of ₹" + payment.getAmount()
                            + " for order " + order.getOrderNumber()
                            + " was successful.",
                    "PAYMENT"
            );

        } else {

            notificationService.createNotification(
                    user.getId(),
                    order.getId(),
                    "Payment Failed",
                    "Your payment for order " + order.getOrderNumber()
                            + " was unsuccessful. Please try again.",
                    "PAYMENT"
            );
        }

        return mapToPaymentResponse(payment);
    }

    // 3. Get payment by ID
    @Override
    @Transactional(readOnly = true)
    public PaymentResponse getPaymentById(String email, Long paymentId) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Customer not found."));

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Payment not found."));

        // Verify payment ownership
        if (!payment.getOrder().getUser().getId().equals(user.getId())) {
            throw new ResourceNotFoundException("Payment not found.");
        }

        return mapToPaymentResponse(payment);
    }

    // 4. Get all payments for an order
    @Override
    @Transactional(readOnly = true)
    public List<PaymentResponse> getPaymentsByOrder(
            String email, Long orderId) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Customer not found."));

        // Verify order ownership
        orderRepository.findByIdAndUserId(orderId, user.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Order not found."));

        return paymentRepository
                .findByOrderIdOrderByCreatedAtDesc(orderId)
                .stream()
                .map(this::mapToPaymentResponse)
                .toList();
    }

    // 5. Convert Payment entity into PaymentResponse DTO
    private PaymentResponse mapToPaymentResponse(Payment payment) {

        PaymentResponse response = new PaymentResponse();

        response.setPaymentId(payment.getId());
        response.setOrderId(payment.getOrder().getId());
        response.setOrderNumber(payment.getOrder().getOrderNumber());
        response.setPaymentMethod(payment.getPaymentMethod());
        response.setPaymentStatus(payment.getPaymentStatus());
        response.setAmount(payment.getAmount());

        response.setTransactionId(payment.getTransactionId());
        response.setPaymentGateway(payment.getPaymentGateway());
        response.setFailureReason(payment.getFailureReason());
        response.setPaidAt(payment.getPaidAt());
        response.setCreatedAt(payment.getCreatedAt());
        response.setRefundedAt(payment.getRefundedAt());
        response.setRefundTransactionId(payment.getRefundTransactionId());
        response.setRefundReason(payment.getRefundReason());

        return response;
    }

    // 6. Process full payment refund
    @Override
    @Transactional
    public PaymentResponse refundPayment(Long orderId, String refundReason) {

        // Find the latest successful payment for the order
        Payment payment = paymentRepository
                .findFirstByOrderIdAndPaymentStatusOrderByCreatedAtDesc(
                        orderId, PaymentStatus.SUCCESS)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "No successful payment found for this order."));

        // Get the customer ID associated with the payment
        Long userId = payment.getOrder().getUser().getId();

        // Lock the order
        Order order = orderRepository.findByIdAndUserIdForUpdate(
                orderId, userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Order not found."));

        // Refresh database records after acquiring the lock
        entityManager.refresh(order);
        entityManager.refresh(payment);

        // Check payment status again
        if (payment.getPaymentStatus() != PaymentStatus.SUCCESS) {
            throw new IllegalStateException(
                    "Only successful payments can be refunded.");
        }

        // Prevent COD refunds
        if (payment.getPaymentMethod() == PaymentMethod.CASH_ON_DELIVERY) {
            throw new IllegalStateException(
                    "COD payments do not require online refunds.");
        }

        // Prevent refunds for orders that are not cancelled
        if (order.getOrderStatus() != OrderStatus.CANCELLED) {
            throw new IllegalStateException(
                    "Refunds are allowed only for cancelled orders.");
        }

        // Generate dummy refund transaction ID
        String refundTransactionId = "DUMMY-REFUND-" +
                UUID.randomUUID().toString()
                        .substring(0, 8).toUpperCase();

        // Update payment refund details
        payment.setPaymentStatus(PaymentStatus.REFUNDED);
        payment.setRefundedAt(LocalDateTime.now());
        payment.setRefundTransactionId(refundTransactionId);
        payment.setRefundReason(refundReason);

        // Update order payment status
        order.setPaymentStatus(PaymentStatus.REFUNDED);

        // Save changes
        paymentRepository.save(payment);
        orderRepository.save(order);

        // Create refund notification
        notificationService.createNotification(
                userId,
                order.getId(),
                "Refund Successful!",
                "Your refund of ₹" + payment.getAmount()
                        + " for order " + order.getOrderNumber()
                        + " has been processed successfully.",
                "REFUND"
        );

        return mapToPaymentResponse(payment);
    }
}
