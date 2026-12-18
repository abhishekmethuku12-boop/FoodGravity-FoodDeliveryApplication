package com.foodgravity.customer.notification;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AdminNotificationRequest {

    private Long customerId;

    private Long relatedOrderId;

    private String title;

    private String message;

    private String notificationType;

    private String recipientType;
}