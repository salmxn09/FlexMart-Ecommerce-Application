package com.flexmart.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import com.flexmart.dto.NotificationResponse;
import com.flexmart.service.NotificationService;

@RestController
@RequestMapping("/api/notifications")
@PreAuthorize("hasAnyRole('CUSTOMER', 'SELLER', 'ADMIN')")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    // 1. Get all notifications
    @GetMapping
    public List<NotificationResponse> getMyNotifications(
            @AuthenticationPrincipal String email) {
        return notificationService.getMyNotifications(email);
    }

    // 2. Get unread notifications
    @GetMapping("/unread")
    public List<NotificationResponse> getUnreadNotifications(
            @AuthenticationPrincipal String email) {
        return notificationService.getUnreadNotifications(email);
    }

    // 3. Get unread notification count
    @GetMapping("/unread/count")
    public long getUnreadCount(
            @AuthenticationPrincipal String email) {
        return notificationService.getUnreadCount(email);
    }

    // 4. Mark one notification as read
    @PutMapping("/{id}/read")
    public NotificationResponse markAsRead(
            @PathVariable Long id,
            @AuthenticationPrincipal String email) {
        return notificationService.markAsRead(id, email);
    }

    // 5. Mark all notifications as read
    @PutMapping("/read-all")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void markAllAsRead(
            @AuthenticationPrincipal String email) {
        notificationService.markAllAsRead(email);
    }

    // 6. Delete one notification
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteNotification(
            @PathVariable Long id,
            @AuthenticationPrincipal String email) {
        notificationService.deleteNotification(id, email);
    }

    // 7. Delete all notifications
    @DeleteMapping("/clear")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAllNotifications(
            @AuthenticationPrincipal String email) {
        notificationService.deleteAllNotifications(email);
    }
}