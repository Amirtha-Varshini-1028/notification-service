package com.example.notification_service.service;

import com.example.notification_service.dto.NotificationTypeRequestDTO;
import com.example.notification_service.entity.NotificationType;
import com.example.notification_service.exception.ResourceNotFoundException;
import com.example.notification_service.exception.DuplicateResourceException;
import com.example.notification_service.repository.NotificationTypeRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * NOTIFICATION_TYPE Service Implementation
 * 
 * Purpose: Implements business logic for NotificationType operations
 * 
 * Key Features:
 * - Validation before saving
 * - Duplicate checking
 * - Error handling
 */
@Service
@Transactional
public class NotificationTypeServiceImpl implements NotificationTypeService {
    
    private static final String NOTIFICATION_TYPE_NOT_FOUND = "NotificationType not found";
    
    private final NotificationTypeRepository notificationTypeRepository;
    
    public NotificationTypeServiceImpl(NotificationTypeRepository notificationTypeRepository) {
        this.notificationTypeRepository = notificationTypeRepository;
    }
    
    // ============================================
    // CREATE OPERATIONS
    // ============================================
    @Override
    public NotificationType createNotificationType(NotificationTypeRequestDTO dto) {

        // Duplicate check
        if (notificationTypeRepository.existsByTypeCode(dto.getTypeCode())) {
            throw new DuplicateResourceException(
                    "Notification type with code '" + dto.getTypeCode() + "' already exists");
        }

        NotificationType type = new NotificationType();
        type.setTypeCode(dto.getTypeCode());
        type.setDescription(dto.getDescription());

        return notificationTypeRepository.save(type);
    }
    
    // ============================================
    // UPDATE OPERATIONS
    // ============================================
    @Override
    public NotificationType updateNotificationType(Integer typeId, NotificationTypeRequestDTO dto) {

        NotificationType existingType = notificationTypeRepository.findById(typeId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(NOTIFICATION_TYPE_NOT_FOUND));

        // Update typeCode (with duplicate check)
        if (dto.getTypeCode() != null && !dto.getTypeCode().trim().isEmpty()) {

            notificationTypeRepository.findByTypeCode(dto.getTypeCode())
                    .ifPresent(t -> {
                        if (!t.getTypeId().equals(typeId)) {
                            throw new DuplicateResourceException(
                                    "Type code '" + dto.getTypeCode() + "' already used");
                        }
                    });

            existingType.setTypeCode(dto.getTypeCode());
        }

        // Update description
        if (dto.getDescription() != null) {
            existingType.setDescription(dto.getDescription());
        }

        return notificationTypeRepository.save(existingType);
    }
    
    // ============================================
    // READ OPERATIONS
    // ============================================
    @Override
    @Transactional(readOnly = true)
    public NotificationType getNotificationTypeById(Integer typeId) {

        return notificationTypeRepository.findById(typeId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(NOTIFICATION_TYPE_NOT_FOUND));
    }
    
    @Override
    @Transactional(readOnly = true)
    public NotificationType getNotificationTypeByCode(String typeCode) {

        return notificationTypeRepository.findByTypeCode(typeCode)
                .orElseThrow(() ->
                        new ResourceNotFoundException(NOTIFICATION_TYPE_NOT_FOUND));
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<NotificationType> getAllNotificationTypes() {
        return notificationTypeRepository.findAll();
    }
    
    // ============================================
    // DELETE OPERATIONS
    // ============================================
    @Override
    public void deleteNotificationType(Integer typeId) {

        NotificationType type = notificationTypeRepository.findById(typeId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(NOTIFICATION_TYPE_NOT_FOUND));

        notificationTypeRepository.delete(type);
    }
}