package com.example.notification_service.controller;

import com.example.notification_service.dto.NotificationTypeRequestDTO;
import com.example.notification_service.entity.NotificationType;
import com.example.notification_service.service.NotificationTypeService;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * NOTIFICATION_TYPE REST Controller
 * 
 * Purpose: Provides HTTP REST API endpoints for NotificationType operations
 * 
 * What is a Controller?
 * - Handles HTTP requests (GET, POST, PUT, DELETE)
 * - Maps URLs to methods (@GetMapping, @PostMapping, etc.)
 * - Receives JSON from client, converts to Java objects
 * - Calls Service layer for business logic
 * - Converts response to JSON and sends back to client
 * 
 * Base URL: http://localhost:8080/api/notification-types
 * 
 * Example Requests:
 * - GET    /api/notification-types           → Get all types
 * - GET    /api/notification-types/1         → Get type by ID
 * - POST   /api/notification-types           → Create new type
 * - PUT    /api/notification-types/1         → Update type
 * - DELETE /api/notification-types/1         → Delete type
 */
@RestController
@RequestMapping("/api/notification-types")
@CrossOrigin(origins = "*")  // Allow requests from any origin (for development)
public class NotificationTypeController {
    
    @Autowired
    private NotificationTypeService notificationTypeService;
    
    // ============================================
    // CREATE OPERATION (INSERT)
    // ============================================
    /**
     * Create a new notification type
     * 
     * HTTP Method: POST
     * URL: /api/notification-types
     * Request Body: JSON representing NotificationType
     * 
     * Example Request:
     * POST http://localhost:8080/api/notification-types
     * Content-Type: application/json
     * 
     * {
     *   "typeCode": "ORDER_PLACED",
     *   "description": "Sent when a new order is placed"
     * }
     * 
     * Response: 201 Created with the created NotificationType (including generated ID)
     */
    @PostMapping
    public ResponseEntity<?> createNotificationType(
            @Valid @RequestBody NotificationTypeRequestDTO dto) {

        NotificationType created =
                notificationTypeService.createNotificationType(dto);

        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    // ============================================
    // READ OPERATIONS (SELECT)
    // ============================================
    /**
     * Get all notification types
     * 
     * HTTP Method: GET
     * URL: /api/notification-types
     * 
     * Example Request:
     * GET http://localhost:8080/api/notification-types
     * 
     * Response: 200 OK with array of NotificationType objects
     */
    @GetMapping
    public ResponseEntity<?> getAllNotificationTypes() {

        List<NotificationType> types =
                notificationTypeService.getAllNotificationTypes();

        return ResponseEntity.ok(types);
    }
    
    /**
     * Get notification type by ID
     * 
     * HTTP Method: GET
     * URL: /api/notification-types/{id}
     * 
     * Example Request:
     * GET http://localhost:8080/api/notification-types/1
     * 
     * Response: 200 OK with NotificationType object, or 404 Not Found
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getNotificationTypeById(@PathVariable Integer id) {

        NotificationType type =
                notificationTypeService.getNotificationTypeById(id);

        return ResponseEntity.ok(type);
    }
    
    /**
     * Get notification type by code
     * 
     * HTTP Method: GET
     * URL: /api/notification-types/code/{code}
     * 
     * Example Request:
     * GET http://localhost:8080/api/notification-types/code/ORDER_PLACED
     * 
     * Response: 200 OK with NotificationType object, or 404 Not Found
     */
    @GetMapping("/code/{code}")
    public ResponseEntity<?> getNotificationTypeByCode(@PathVariable String code) {

        NotificationType type =
                notificationTypeService.getNotificationTypeByCode(code);

        return ResponseEntity.ok(type);
    }
    
    // ============================================
    // UPDATE OPERATION
    // ============================================
    /**
     * Update an existing notification type
     * 
     * HTTP Method: PUT
     * URL: /api/notification-types/{id}
     * Request Body: JSON with updated fields
     * 
     * Example Request:
     * PUT http://localhost:8080/api/notification-types/1
     * Content-Type: application/json
     * 
     * {
     *   "description": "Updated description"
     * }
     * 
     * Response: 200 OK with updated NotificationType, or 404 Not Found
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateNotificationType(
            @PathVariable Integer id,
            @Valid @RequestBody NotificationTypeRequestDTO dto) {

        NotificationType updated =
                notificationTypeService.updateNotificationType(id, dto);

        return ResponseEntity.ok(updated);
    }
    
    // ============================================
    // DELETE OPERATION
    // ============================================
    /**
     * Delete a notification type
     * 
     * HTTP Method: DELETE
     * URL: /api/notification-types/{id}
     * 
     * Example Request:
     * DELETE http://localhost:8080/api/notification-types/1
     * 
     * Response: 204 No Content (success), or 404 Not Found
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteNotificationType(@PathVariable Integer id) {

        notificationTypeService.deleteNotificationType(id);
        return ResponseEntity.noContent().build();
    }
}