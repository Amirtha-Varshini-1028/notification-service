package com.example.notification_service.controller;

import com.example.notification_service.dto.NotificationLogRequestDTO;
import com.example.notification_service.entity.NotificationLog;
import com.example.notification_service.service.NotificationLogService;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@CrossOrigin(origins = "*")
public class NotificationLogController {

    @Autowired
    private NotificationLogService notificationLogService;

    // ============================================
    // CREATE (POST) ✅ DTO + VALIDATION
    // ============================================
    @PostMapping
    public ResponseEntity<?> createNotification(
            @Valid @RequestBody NotificationLogRequestDTO dto) {

        NotificationLog created = notificationLogService.createNotification(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // ============================================
    // READ (GET)
    // ============================================
    @GetMapping("/{id}")
    public ResponseEntity<?> getNotificationById(@PathVariable Integer id) {

        NotificationLog notification = notificationLogService.getNotificationById(id);
        return ResponseEntity.ok(notification);
    }

    @GetMapping("/tenant/{tenantId}")
    public ResponseEntity<?> getNotificationsByTenant(@PathVariable Integer tenantId) {

        List<NotificationLog> notifications =
                notificationLogService.getNotificationsByTenantId(tenantId);

        return ResponseEntity.ok(notifications);
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<?> getNotificationsByStatus(
            @PathVariable NotificationLog.NotificationStatus status) {

        List<NotificationLog> notifications =
                notificationLogService.getNotificationsByStatus(status);

        return ResponseEntity.ok(notifications);
    }

    @GetMapping("/retry-eligible")
    public ResponseEntity<?> getRetryEligibleNotifications() {

        List<NotificationLog> notifications =
                notificationLogService.getNotificationsEligibleForRetry();

        return ResponseEntity.ok(notifications);
    }

    @GetMapping("/date-range")
    public ResponseEntity<?> getNotificationsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime startDate,

            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime endDate) {

        List<NotificationLog> notifications =
                notificationLogService.getNotificationsByDateRange(startDate, endDate);

        return ResponseEntity.ok(notifications);
    }

    @GetMapping("/tenant/{tenantId}/count")
    public ResponseEntity<?> countNotificationsByTenantAndStatus(
            @PathVariable Integer tenantId,
            @RequestParam NotificationLog.NotificationStatus status) {

        long count =
                notificationLogService.countNotificationsByTenantAndStatus(tenantId, status);

        return ResponseEntity.ok(count);
    }

    // ============================================
    // UPDATE (PUT) ✅ DTO
    // ============================================
    @PutMapping("/{id}")
    public ResponseEntity<?> updateNotification(
            @PathVariable Integer id,
            @Valid @RequestBody NotificationLogRequestDTO dto) {

        NotificationLog updated =
                notificationLogService.updateNotification(id, dto);

        return ResponseEntity.ok(updated);
    }

    // ============================================
    // PATCH (STATUS UPDATE)
    // ============================================
    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updateNotificationStatus(
            @PathVariable Integer id,
            @RequestParam NotificationLog.NotificationStatus status) {

        NotificationLog updated =
                notificationLogService.updateNotificationStatus(id, status);

        return ResponseEntity.ok(updated);
    }

    // ============================================
    // RETRY COUNT INCREMENT
    // ============================================
    @PostMapping("/{id}/increment-retry")
    public ResponseEntity<?> incrementRetryCount(@PathVariable Integer id) {

        NotificationLog updated =
                notificationLogService.incrementRetryCount(id);

        return ResponseEntity.ok(updated);
    }
}