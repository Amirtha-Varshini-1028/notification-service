package com.example.notification_service.service;

import com.example.notification_service.dto.NotificationLogRequestDTO;
import com.example.notification_service.entity.NotificationLog;

import java.time.LocalDateTime;
import java.util.List;

/**
 * NOTIFICATION_LOG Service Interface
 * 
 * Purpose: Business logic for managing notification lifecycle
 * This is the CORE service of the notification system
 */
public interface NotificationLogService {
    
    /**
     * Create a new notification (insert operation)
     * This is called when a new notification request is received
     * 
     * @param dto The notification request DTO
     * @return The saved notification with generated ID
     */
    NotificationLog createNotification(NotificationLogRequestDTO dto);
    
    /**
     * Update an existing notification (update operation)
     * Used to update status, retry count, etc.
     * 
     * @param notificationId The ID of the notification to update
     * @param dto The updated data
     * @return The updated notification
     */
    NotificationLog updateNotification(Integer notificationId, NotificationLogRequestDTO dto);
    
    /**
     * Update notification status
     * Common operation when processing notifications
     * 
     * @param notificationId The notification ID
     * @param newStatus The new status
     * @return The updated notification
     */
    NotificationLog updateNotificationStatus(Integer notificationId, 
                                            NotificationLog.NotificationStatus newStatus);
    
    /**
     * Get notification by ID
     * 
     * @param notificationId The notification ID
     * @return The notification (throws exception if not found)
     */
    NotificationLog getNotificationById(Integer notificationId);
    
    /**
     * Get all notifications for a tenant
     * 
     * @param tenantId The tenant/organization ID
     * @return List of notifications
     */
    List<NotificationLog> getNotificationsByTenantId(Integer tenantId);
    
    /**
     * Get notifications by status
     * Example: Get all PENDING notifications to process them
     * 
     * @param status The notification status
     * @return List of notifications with that status
     */
    List<NotificationLog> getNotificationsByStatus(NotificationLog.NotificationStatus status);
    
    /**
     * Get notifications eligible for retry
     * These are FAILED notifications where msg_retries < max_retries
     * 
     * @return List of notifications that can be retried
     */
    List<NotificationLog> getNotificationsEligibleForRetry();
    
    /**
     * Increment retry count and update status if needed
     * Called after each failed retry attempt
     * 
     * @param notificationId The notification ID
     * @return The updated notification
     */
    NotificationLog incrementRetryCount(Integer notificationId);
    
    /**
     * Get notifications created within a date range
     * Used for reporting and analytics
     * 
     * @param startDate Start of the date range
     * @param endDate End of the date range
     * @return List of notifications in that period
     */
    List<NotificationLog> getNotificationsByDateRange(LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * Count notifications by status for a tenant
     * Used for dashboard statistics
     * 
     * @param tenantId The tenant ID
     * @param status The notification status
     * @return Count of notifications
     */
    long countNotificationsByTenantAndStatus(Integer tenantId, 
                                             NotificationLog.NotificationStatus status);
}