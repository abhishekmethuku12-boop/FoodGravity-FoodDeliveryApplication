package com.foodgravity.customer.notification;

import java.util.List;

public interface NotificationService {

    Notification createNotification(
            Long customerId,
            Long relatedOrderId,
            String title,
            String message,
            String notificationType
    );

    List<Notification> createNotificationForAll(
            String title,
            String message,
            String notificationType
    );

    List<Notification> getAllNotifications(Long customerId);

    List<Notification> getUnreadNotifications(Long customerId);

    void markAsRead(Long notificationId, Long customerId);

    void markAllAsRead(Long customerId);

    long getUnreadCount(Long customerId);
}