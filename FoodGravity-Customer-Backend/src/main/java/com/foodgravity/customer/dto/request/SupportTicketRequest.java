package com.foodgravity.customer.dto.request;

import com.foodgravity.customer.entity.SupportCategory;
import com.foodgravity.customer.entity.SupportIssue;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SupportTicketRequest {

    @NotNull(message = "Support category is required.")
    private SupportCategory category;

    @NotNull(message = "Please select a support issue.")
    private SupportIssue issue;

    @NotBlank(message = "Subject is required.")
    private String subject;

    @NotBlank(message = "Message is required.")
    private String message;
    
    private Long orderId;
}