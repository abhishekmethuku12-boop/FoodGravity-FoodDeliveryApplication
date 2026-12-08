package com.foodgravity.customer.dto.response;

import java.time.LocalDateTime;

import com.foodgravity.customer.entity.SupportCategory;
import com.foodgravity.customer.entity.SupportIssue;
import com.foodgravity.customer.entity.SupportStatus;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AdminSupportTicketResponse {

    private Long id;
    private Long customerId;
    private String customerName;
    private String customerEmail;
    private Long orderId;
    private String subject;
    private String message;
    private SupportCategory category;
    private SupportIssue issue;
    private SupportStatus status;
    private String adminReply;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}