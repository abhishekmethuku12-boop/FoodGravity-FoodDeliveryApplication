package com.foodgravity.customer.notification;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;

import com.foodgravity.customer.dto.response.ApiResponse;
import com.foodgravity.customer.entity.User;
import com.foodgravity.customer.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;
    private final UserRepository userRepository;

    // Get authenticated customer ID
    private Long getAuthenticatedCustomerId() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "Authenticated customer not found."
                        ));

        return user.getId();
    }

    // Get all notifications
    @GetMapping
    public ApiResponse<List<Notification>> getAllNotifications() {

        Long customerId = getAuthenticatedCustomerId();

        return new ApiResponse<>(
                true,
                "Notifications retrieved successfully.",
                notificationService.getAllNotifications(customerId),
                LocalDateTime.now()
        );
    }

    // Get unread notifications
    @GetMapping("/unread")
    public ApiResponse<List<Notification>> getUnreadNotifications() {

        Long customerId = getAuthenticatedCustomerId();

        return new ApiResponse<>(
                true,
                "Unread notifications retrieved successfully.",
                notificationService.getUnreadNotifications(customerId),
                LocalDateTime.now()
        );
    }

    // Mark notification as read
    @PutMapping("/{notificationId}/read")
    public ApiResponse<String> markAsRead(
            @PathVariable Long notificationId) {

        Long customerId = getAuthenticatedCustomerId();

        notificationService.markAsRead(notificationId, customerId);

        return new ApiResponse<>(
                true,
                "Notification marked as read.",
                null,
                LocalDateTime.now()
        );
    }

    // Mark all notifications as read
    @PutMapping("/read-all")
    public ApiResponse<String> markAllAsRead() {

        Long customerId = getAuthenticatedCustomerId();

        notificationService.markAllAsRead(customerId);

        return new ApiResponse<>(
                true,
                "All notifications marked as read.",
                null,
                LocalDateTime.now()
        );
    }

    // Get unread notification count
    @GetMapping("/unread-count")
    public ApiResponse<Long> getUnreadCount() {

        Long customerId = getAuthenticatedCustomerId();

        return new ApiResponse<>(
                true,
                "Unread notification count retrieved successfully.",
                notificationService.getUnreadCount(customerId),
                LocalDateTime.now()
        );
    }
}