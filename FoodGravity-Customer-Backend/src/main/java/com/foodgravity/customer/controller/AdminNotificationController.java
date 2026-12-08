package com.foodgravity.customer.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.foodgravity.customer.notification.AdminNotificationRequest;
import com.foodgravity.customer.notification.Notification;
import com.foodgravity.customer.notification.NotificationService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/admin/notifications")
@RequiredArgsConstructor
public class AdminNotificationController {

    private final NotificationService notificationService;

    // Send notification to a customer
    @PostMapping
    public ResponseEntity<Notification> sendNotification(
            @RequestBody AdminNotificationRequest request) {

        Notification notification = notificationService.createNotification(
                request.getCustomerId(),
                request.getRelatedOrderId(),
                request.getTitle(),
                request.getMessage(),
                request.getNotificationType()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(notification);
    }
}