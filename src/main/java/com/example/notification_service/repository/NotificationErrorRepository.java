package com.example.notification_service.repository;

import com.example.notification_service.entity.NotificationError;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * NOTIFICATION_ERROR Repository
 * 
 * Purpose: Data Access Layer for NotificationError entity
 * 
 * Handles queries for error tracking and debugging:
 * - Find errors by notification
 * - Find unresolved errors
 * - Vendor-specific error analysis
 */
@Repository
public interface NotificationErrorRepository extends JpaRepository<NotificationError, Integer> {
    
    /**
     * Find all errors for a specific notification
     * 
     * SQL: SELECT * FROM notification_error WHERE notification_id = ?
     * 
     * @param notificationId The notification ID
     * @return List of all errors for that notification
     * 
     * Use case: Debug a failed notification by seeing all retry errors
     * Example: Notification might have 3 error records (one per retry)
     */
    List<NotificationError> findByNotificationLog_NotificationId(Integer notificationId);
    
    /**
     * Find all errors from a specific vendor
     * 
     * SQL: SELECT * FROM notification_error WHERE vendor_id = ?
     * 
     * @param vendorId The vendor ID
     * @return List of errors from that vendor
     * 
     * Use case: Vendor reliability analysis - "Which vendor has most errors?"
     */
    List<NotificationError> findByVendor_VendorId(Integer vendorId);
    
    /**
     * Find all unresolved errors
     * 
     * SQL: SELECT * FROM notification_error WHERE resolved = false
     * 
     * @param resolved Resolution status (false for unresolved)
     * @return List of unresolved errors
     * 
     * Use case: Admin dashboard showing errors that need attention
     */
    List<NotificationError> findByResolved(Boolean resolved);
    
    /**
     * Find unresolved errors from a specific vendor
     * 
     * SQL: SELECT * FROM notification_error 
     *      WHERE vendor_id = ? AND resolved = false
     * 
     * @param vendorId The vendor ID
     * @param resolved Resolution status
     * @return List of unresolved errors from that vendor
     * 
     * Use case: "Show me all unresolved Twilio errors"
     */
    List<NotificationError> findByVendor_VendorIdAndResolved(Integer vendorId, Boolean resolved);
    
    /**
     * Find errors that occurred within a date range
     * 
     * SQL: SELECT * FROM notification_error 
     *      WHERE dead_at BETWEEN ? AND ?
     * 
     * @param startDate Start of the date range
     * @param endDate End of the date range
     * @return List of errors in that period
     * 
     * Use case: "Show me all errors from last week"
     */
    List<NotificationError> findByDeadAtBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * Find recent unresolved errors
     * 
     * SQL: SELECT * FROM notification_error 
     *      WHERE resolved = false AND dead_at >= ?
     * 
     * @param resolved Resolution status
     * @param since Only include errors after this time
     * @return List of recent unresolved errors
     * 
     * Use case: Real-time alerts - "New errors in last hour"
     */
    List<NotificationError> findByResolvedAndDeadAtAfter(Boolean resolved, LocalDateTime since);
    
    /**
     * Count errors by vendor
     * 
     * SQL: SELECT COUNT(*) FROM notification_error WHERE vendor_id = ?
     * 
     * @param vendorId The vendor ID
     * @return Number of errors from that vendor
     * 
     * Use case: Vendor comparison - error rate statistics
     */
    long countByVendor_VendorId(Integer vendorId);
    
    /**
     * Count unresolved errors
     * 
     * SQL: SELECT COUNT(*) FROM notification_error WHERE resolved = false
     * 
     * @param resolved Resolution status
     * @return Number of unresolved errors
     * 
     * Use case: Dashboard showing "23 unresolved errors"
     */
    long countByResolved(Boolean resolved);
    
    /**
     * Find errors containing specific text in error message
     * 
     * SQL: SELECT * FROM notification_error 
     *      WHERE error_message LIKE %?%
     * 
     * @param keyword Search term
     * @return List of errors containing that keyword
     * 
     * Use case: Search for specific error types
     * Example: searchByErrorMessageContaining("rate limit")
     */
    List<NotificationError> findByErrorMessageContainingIgnoreCase(String keyword);
    
    /**
     * Get error statistics by vendor (count of errors per vendor)
     * 
     * Custom query returning vendor name and error count
     * 
     * @return List of [VendorName, ErrorCount] tuples
     * 
     * Use case: Analytics dashboard showing vendor reliability
     */
    @Query("SELECT v.name, COUNT(e) FROM NotificationError e " +
           "JOIN e.vendor v " +
           "GROUP BY v.name " +
           "ORDER BY COUNT(e) DESC")
    List<Object[]> getErrorStatisticsByVendor();
}
