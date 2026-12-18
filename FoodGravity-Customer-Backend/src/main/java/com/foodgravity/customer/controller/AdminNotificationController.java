package com.foodgravity.customer.controller;

import java.util.List;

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

    @PostMapping
    public ResponseEntity<?> sendNotification(
            @RequestBody AdminNotificationRequest request) {

        if (request.getTitle() == null || request.getTitle().isBlank()
                || request.getMessage() == null || request.getMessage().isBlank()
                || request.getNotificationType() == null
                || request.getNotificationType().isBlank()) {

            return ResponseEntity.badRequest()
                    .body("Title, message and notification type are required.");
        }

        // Send to all customers
        if ("ALL".equalsIgnoreCase(request.getRecipientType())) {

            List<Notification> notifications =
                    notificationService.createNotificationForAll(
                            request.getTitle(),
                            request.getMessage(),
                            request.getNotificationType()
                    );

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(notifications);
        }

        // Send to one customer
        if ("INDIVIDUAL".equalsIgnoreCase(request.getRecipientType())) {

            if (request.getCustomerId() == null) {
                return ResponseEntity.badRequest()
                        .body("Customer ID is required for individual notifications.");
            }

            Notification notification =
                    notificationService.createNotification(
                            request.getCustomerId(),
                            request.getRelatedOrderId(),
                            request.getTitle(),
                            request.getMessage(),
                            request.getNotificationType()
                    );

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(notification);
        }

        return ResponseEntity.badRequest()
                .body("Recipient type must be ALL or INDIVIDUAL.");
    }
}