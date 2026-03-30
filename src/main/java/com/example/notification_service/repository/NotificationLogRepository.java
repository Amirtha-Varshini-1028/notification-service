package com.example.notification_service.repository;

import com.example.notification_service.entity.NotificationLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * NOTIFICATION_LOG Repository
 * 
 * Purpose: Data Access Layer for NotificationLog entity (THE CENTRAL TABLE)
 * 
 * This repository is crucial for:
 * - Tracking all notifications
 * - Finding notifications by status (PENDING, FAILED, DEAD)
 * - Retry management
 * - Analytics and reporting
 */
@Repository
public interface NotificationLogRepository extends JpaRepository<NotificationLog, Integer> {
    
    /**
     * Find all notifications for a specific tenant
     * 
     * SQL: SELECT * FROM notification_log WHERE tenant_id = ?
     * 
     * @param tenantId The tenant/organization ID
     * @return List of all notifications for that tenant
     */
    List<NotificationLog> findByTenantId(Integer tenantId);
    
    /**
     * Find notifications by status
     * 
     * SQL: SELECT * FROM notification_log WHERE status = ?
     * 
     * @param status The notification status (PENDING, QUEUED, SENT, FAILED, DEAD)
     * @return List of notifications with that status
     * 
     * Use case: Get all PENDING notifications to process them
     */
    List<NotificationLog> findByStatus(NotificationLog.NotificationStatus status);
    
    /**
     * Find notifications by tenant and status
     * 
     * SQL: SELECT * FROM notification_log 
     *      WHERE tenant_id = ? AND status = ?
     * 
     * @param tenantId The tenant/organization ID
     * @param status The notification status
     * @return List of matching notifications
     * 
     * Use case: Get all FAILED notifications for a specific company
     */
    List<NotificationLog> findByTenantIdAndStatus(Integer tenantId,
                                                   NotificationLog.NotificationStatus status);
    
    /**
     * Find notifications by channel (EMAIL or SMS)
     * 
     * SQL: SELECT * FROM notification_log WHERE channel = ?
     * 
     * @param channel The communication channel
     * @return List of notifications for that channel
     * 
     * Use case: Analytics - How many emails vs SMS were sent?
     */
    List<NotificationLog> findByChannel(NotificationLog.ChannelType channel);
    
    /**
     * Find notifications created within a date range
     * 
     * SQL: SELECT * FROM notification_log 
     *      WHERE created_at BETWEEN ? AND ?
     * 
     * @param startDate Start of the date range
     * @param endDate End of the date range
     * @return List of notifications created in that period
     * 
     * Use case: Generate reports for a specific time period
     */
    List<NotificationLog> findByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * Find notifications that can be retried
     * (Status = FAILED and msg_retries < max_retries)
     * 
     * Custom JPQL query for complex condition
     * 
     * @return List of notifications eligible for retry
     * 
     * Use case: Retry job picks these up and tries to send again
     */
    @Query("SELECT n FROM NotificationLog n " +
           "WHERE n.status = 'FAILED' " +
           "AND n.msgRetries < n.maxRetries")
    List<NotificationLog> findNotificationsEligibleForRetry();
    
    /**
     * Find recent DEAD notifications (permanently failed)
     * 
     * SQL: SELECT * FROM notification_log 
     *      WHERE status = 'DEAD' AND updated_at >= ?
     * 
     * @param since Only include notifications updated after this time
     * @return List of recently failed notifications
     * 
     * Use case: Alert system - notify admins of recent permanent failures
     */
    List<NotificationLog> findByStatusAndUpdatedAtAfter(
            NotificationLog.NotificationStatus status,
            LocalDateTime since
    );
    
    /**
     * Count notifications by tenant and status
     * 
     * SQL: SELECT COUNT(*) FROM notification_log 
     *      WHERE tenant_id = ? AND status = ?
     * 
     * @param tenantId The tenant/organization ID
     * @param status The notification status
     * @return Number of matching notifications
     * 
     * Use case: Dashboard showing "123 emails sent today"
     */
    long countByTenantIdAndStatus(Integer tenantId, NotificationLog.NotificationStatus status);
    
    /**
     * Count notifications by tenant, channel, and status within a date range
     * 
     * Complex analytics query
     * 
     * @param tenantId The tenant/organization ID
     * @param channel Communication channel (EMAIL or SMS)
     * @param status Notification status
     * @param startDate Start of date range
     * @param endDate End of date range
     * @return Number of matching notifications
     * 
     * Use case: "How many SMS were successfully sent last week?"
     */
    @Query("SELECT COUNT(n) FROM NotificationLog n " +
           "WHERE n.tenantId = :tenantId " +
           "AND n.channel = :channel " +
           "AND n.status = :status " +
           "AND n.createdAt BETWEEN :startDate AND :endDate")
    long countByTenantChannelStatusAndDateRange(
            @Param("tenantId") Integer tenantId,
            @Param("channel") NotificationLog.ChannelType channel,
            @Param("status") NotificationLog.NotificationStatus status,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );
}
