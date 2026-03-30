package com.example.notification_service.service;

import com.example.notification_service.dto.NotificationLogRequestDTO;
import com.example.notification_service.entity.NotificationLog;
import com.example.notification_service.entity.NotificationType;
import com.example.notification_service.entity.Recipient;
import com.example.notification_service.entity.VendorSubscription;

import com.example.notification_service.exception.ResourceNotFoundException;

import com.example.notification_service.repository.NotificationLogRepository;
import com.example.notification_service.repository.NotificationTypeRepository;
import com.example.notification_service.repository.RecipientRepository;
import com.example.notification_service.repository.VendorSubscriptionRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * NOTIFICATION_LOG Service Implementation
 * 
 * Purpose: Core business logic for notification lifecycle management
 */
@Service
@Transactional
public class NotificationLogServiceImpl implements NotificationLogService {
    
    private static final String NOTIFICATION_NOT_FOUND = "Notification not found";
    
    private final NotificationLogRepository notificationLogRepository;
    private final NotificationTypeRepository notificationTypeRepository;
    private final RecipientRepository recipientRepository;
    private final VendorSubscriptionRepository vendorSubscriptionRepository;
    
    public NotificationLogServiceImpl(
            NotificationLogRepository notificationLogRepository,
            NotificationTypeRepository notificationTypeRepository,
            RecipientRepository recipientRepository,
            VendorSubscriptionRepository vendorSubscriptionRepository) {
        this.notificationLogRepository = notificationLogRepository;
        this.notificationTypeRepository = notificationTypeRepository;
        this.recipientRepository = recipientRepository;
        this.vendorSubscriptionRepository = vendorSubscriptionRepository;
    }

    // ============================================
    // CREATE ✅ DTO BASED
    // ============================================
    @Override
    public NotificationLog createNotification(NotificationLogRequestDTO dto) {

        NotificationType type = notificationTypeRepository.findById(dto.getTypeId().intValue())
                .orElseThrow(() -> new ResourceNotFoundException("NotificationType not found"));

        Recipient recipient = recipientRepository.findById(dto.getRecipientId().intValue())
                .orElseThrow(() -> new ResourceNotFoundException("Recipient not found"));

        VendorSubscription subscription = vendorSubscriptionRepository.findById(dto.getSubscriptionId().intValue())
                .orElseThrow(() -> new ResourceNotFoundException("VendorSubscription not found"));

        NotificationLog log = new NotificationLog();

        log.setTenantId(dto.getTenantId().intValue());
        log.setNotificationType(type);
        log.setRecipient(recipient);
        log.setVendorSubscription(subscription);
        log.setChannel(NotificationLog.ChannelType.valueOf(dto.getChannel().toUpperCase()));

        // defaults
        NotificationLog.NotificationStatus statusEnum = dto.getStatus() != null 
            ? NotificationLog.NotificationStatus.valueOf(dto.getStatus().toUpperCase())
            : NotificationLog.NotificationStatus.PENDING;
        log.setStatus(statusEnum);
        log.setMsgRetries(0);
        log.setMaxRetries(3);

        return notificationLogRepository.save(log);
    }

    // ============================================
    // UPDATE ✅ DTO BASED
    // ============================================
    @Override
    public NotificationLog updateNotification(Integer id, NotificationLogRequestDTO dto) {

        NotificationLog existing = notificationLogRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(NOTIFICATION_NOT_FOUND));

        if (dto.getStatus() != null) {
            existing.setStatus(NotificationLog.NotificationStatus.valueOf(dto.getStatus().toUpperCase()));
        }

        return notificationLogRepository.save(existing);
    }

    // ============================================
    // STATUS UPDATE
    // ============================================
    @Override
    public NotificationLog updateNotificationStatus(Integer id,
            NotificationLog.NotificationStatus newStatus) {

        NotificationLog notification = notificationLogRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(NOTIFICATION_NOT_FOUND));

        notification.setStatus(newStatus);
        return notificationLogRepository.save(notification);
    }

    // ============================================
    // RETRY LOGIC 🔥
    // ============================================
    @Override
    public NotificationLog incrementRetryCount(Integer id) {

        NotificationLog notification = notificationLogRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(NOTIFICATION_NOT_FOUND));

        notification.incrementRetry(); // your entity logic

        return notificationLogRepository.save(notification);
    }

    // ============================================
    // GET BY ID
    // ============================================
    @Override
    @Transactional(readOnly = true)
    public NotificationLog getNotificationById(Integer id) {

        return notificationLogRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(NOTIFICATION_NOT_FOUND));
    }

    // ============================================
    // GET BY TENANT
    // ============================================
    @Override
    @Transactional(readOnly = true)
    public List<NotificationLog> getNotificationsByTenantId(Integer tenantId) {

        return notificationLogRepository.findByTenantId(tenantId);
    }

    // ============================================
    // GET BY STATUS
    // ============================================
    @Override
    @Transactional(readOnly = true)
    public List<NotificationLog> getNotificationsByStatus(NotificationLog.NotificationStatus status) {

        return notificationLogRepository.findByStatus(status);
    }

    // ============================================
    // RETRY ELIGIBLE
    // ============================================
    @Override
    @Transactional(readOnly = true)
    public List<NotificationLog> getNotificationsEligibleForRetry() {

        return notificationLogRepository.findNotificationsEligibleForRetry();
    }

    // ============================================
    // DATE RANGE
    // ============================================
    @Override
    @Transactional(readOnly = true)
    public List<NotificationLog> getNotificationsByDateRange(LocalDateTime startDate,
                                                             LocalDateTime endDate) {

        return notificationLogRepository.findByCreatedAtBetween(startDate, endDate);
    }

    // ============================================
    // COUNT
    // ============================================
    @Override
    @Transactional(readOnly = true)
    public long countNotificationsByTenantAndStatus(Integer tenantId,
                                                    NotificationLog.NotificationStatus status) {

        return notificationLogRepository.countByTenantIdAndStatus(tenantId, status);
    }
}