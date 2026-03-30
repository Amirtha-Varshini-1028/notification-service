package com.example.notification_service.service;

import com.example.notification_service.dto.NotificationTypeRequestDTO;
import com.example.notification_service.entity.NotificationType;

import java.util.List;

/**
 * NOTIFICATION_TYPE Service
 * 
 * Purpose: Business logic layer for NotificationType operations
 * 
 * What is a Service?
 * - Acts as a bridge between Controller (API layer) and Repository (database layer)
 * - Contains business logic and validation
 * - Provides a clean API for controllers to use
 * 
 * Flow: Controller → Service → Repository → Database
 */
public interface NotificationTypeService {
    
    /**
     * Create a new notification type
     * 
     * @param dto The notification type request DTO
     * @return The saved notification type with generated ID
     */
    NotificationType createNotificationType(NotificationTypeRequestDTO dto);
    
    /**
     * Update an existing notification type
     * 
     * @param typeId The ID of the type to update
     * @param dto The updated data
     * @return The updated notification type
     */
    NotificationType updateNotificationType(Integer typeId, NotificationTypeRequestDTO dto);
    
    /**
     * Get a notification type by ID
     * 
     * @param typeId The type ID
     * @return The notification type
     */
    NotificationType getNotificationTypeById(Integer typeId);
    
    /**
     * Get a notification type by code
     * 
     * @param typeCode The type code (e.g., "ORDER_PLACED")
     * @return The notification type
     */
    NotificationType getNotificationTypeByCode(String typeCode);
    
    /**
     * Get all notification types
     * 
     * @return List of all notification types
     */
    List<NotificationType> getAllNotificationTypes();
    
    /**
     * Delete a notification type
     * 
     * @param typeId The type ID to delete
     */
    void deleteNotificationType(Integer typeId);
}