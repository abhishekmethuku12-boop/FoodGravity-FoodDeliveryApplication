package com.foodgravity.customer.dto.response;

import java.time.LocalDateTime;

import com.foodgravity.customer.entity.SupportCategory;
import com.foodgravity.customer.entity.SupportIssue;
import com.foodgravity.customer.entity.SupportStatus;
import com.foodgravity.customer.entity.OrderStatus;
import com.foodgravity.customer.entity.PaymentStatus;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
public class SupportTicketResponse {

    private Long ticketId;

    // Customer support details
    private SupportCategory category;

    private String categoryName;

    private SupportIssue issue;

    private String issueName;

    private String subject;

    private String message;

    private String suggestedSolution;

    // Related order details
    private Long orderId;

    private String orderNumber;

    private OrderStatus orderStatus;

    private PaymentStatus paymentStatus;

    // Ticket status and admin response
    private SupportStatus status;

    private String adminReply;

    // Timestamps
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}