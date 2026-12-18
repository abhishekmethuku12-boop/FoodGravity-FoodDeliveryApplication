package com.foodgravity.customer.notification;

import java.util.List;

import org.springframework.mail.MailException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.foodgravity.customer.entity.User;
import com.foodgravity.customer.repository.UserRepository;
import com.foodgravity.customer.service.EmailService;

@Service
@Transactional
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final EmailService emailService;
    private final UserRepository userRepository;

    public NotificationServiceImpl(
            NotificationRepository notificationRepository,
            EmailService emailService,
            UserRepository userRepository) {

        this.notificationRepository = notificationRepository;
        this.emailService = emailService;
        this.userRepository = userRepository;
    }

    @Override
    public Notification createNotification(
            Long customerId,
            Long relatedOrderId,
            String title,
            String message,
            String notificationType) {

        // Step 1: Create notification
        Notification notification = new Notification();

        notification.setCustomerId(customerId);
        notification.setRelatedOrderId(relatedOrderId);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setNotificationType(notificationType);
        notification.setRead(false);

        // Step 2: Save notification in database
        Notification savedNotification =
                notificationRepository.save(notification);

        // Step 3: Retrieve customer and send email
        try {

            User user = userRepository.findById(customerId)
                    .orElse(null);

            if (user != null && user.getEmail() != null) {

                emailService.sendNotificationEmail(
                        user.getEmail(),
                        title,
                        message
                );
            }

        } catch (MailException e) {

            System.err.println(
                    "Failed to send notification email: "
                    + e.getMessage()
            );
        }

        return savedNotification;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Notification> getAllNotifications(Long customerId) {

        return notificationRepository
                .findByCustomerIdOrderByCreatedAtDesc(customerId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Notification> getUnreadNotifications(Long customerId) {

        return notificationRepository
                .findByCustomerIdAndIsReadFalseOrderByCreatedAtDesc(
                        customerId);
    }

    @Override
    public void markAsRead(Long notificationId, Long customerId) {

        Notification notification = notificationRepository
                .findByIdAndCustomerId(notificationId, customerId)
                .orElseThrow(() -> new RuntimeException(
                        "Notification not found."
                ));

        notification.setRead(true);

        notificationRepository.save(notification);
    }

    @Override
    public void markAllAsRead(Long customerId) {

        List<Notification> notifications =
                notificationRepository
                .findByCustomerIdAndIsReadFalseOrderByCreatedAtDesc(
                        customerId);

        notifications.forEach(
                notification -> notification.setRead(true));

        notificationRepository.saveAll(notifications);
    }

    @Override
    @Transactional(readOnly = true)
    public long getUnreadCount(Long customerId) {

        return notificationRepository
                .countByCustomerIdAndIsReadFalse(customerId);
    }
    
    @Override
    public List<Notification> createNotificationForAll(
            String title,
            String message,
            String notificationType) {

        // Retrieve all customers
        List<User> customers = userRepository.findAll();

        List<Notification> notifications = new java.util.ArrayList<>();

        // Create notification for each customer
        for (User customer : customers) {

            Notification notification = createNotification(
                    customer.getId(),
                    null,
                    title,
                    message,
                    notificationType
            );

            notifications.add(notification);
        }

        return notifications;
    }
}