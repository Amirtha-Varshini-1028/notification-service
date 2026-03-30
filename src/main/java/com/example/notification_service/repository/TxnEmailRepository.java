package com.example.notification_service.repository;

import com.example.notification_service.entity.TxnEmail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * TXN_EMAIL Repository
 * 
 * Purpose: Data Access Layer for TxnEmail entity
 * 
 * Handles queries for email transaction records:
 * - Find email details by notification ID
 * - Search by recipient email
 * - Date range queries for reporting
 */
@Repository
public interface TxnEmailRepository extends JpaRepository<TxnEmail, Integer> {
    
    /**
     * Find email transaction by notification ID
     * 
     * SQL: SELECT * FROM txn_email WHERE notification_id = ?
     * 
     * @param notificationId The notification ID (from notification_log)
     * @return Optional containing the email transaction if found
     * 
     * Use case: Given a notification ID, get the actual email that was sent
     * This is a 1-to-1 relationship
     */
    Optional<TxnEmail> findByNotificationLog_NotificationId(Integer notificationId);
    
    /**
     * Find all emails sent to a specific address
     * 
     * SQL: SELECT * FROM txn_email WHERE to_email = ?
     * 
     * @param toEmail The recipient email address
     * @return List of all emails sent to that address
     * 
     * Use case: "Show me all emails we sent to john@example.com"
     */
    List<TxnEmail> findByToEmail(String toEmail);
    
    /**
     * Find emails sent within a date range
     * 
     * SQL: SELECT * FROM txn_email 
     *      WHERE sent_at BETWEEN ? AND ?
     * 
     * @param startDate Start of the date range
     * @param endDate End of the date range
     * @return List of emails sent in that period
     * 
     * Use case: Generate email delivery report for last week
     */
    List<TxnEmail> findBySentAtBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * Find emails by subscription (vendor subscription used)
     * 
     * SQL: SELECT * FROM txn_email WHERE subscription_id = ?
     * 
     * @param subscriptionId The vendor subscription ID
     * @return List of emails sent using that subscription
     * 
     * Use case: "How many emails did we send via SendGrid this month?"
     * Used for billing and vendor usage analytics
     */
    List<TxnEmail> findByVendorSubscription_SubscriptionId(Integer subscriptionId);
    
    /**
     * Count emails sent within a date range
     * 
     * SQL: SELECT COUNT(*) FROM txn_email 
     *      WHERE sent_at BETWEEN ? AND ?
     * 
     * @param startDate Start of date range
     * @param endDate End of date range
     * @return Number of emails sent
     * 
     * Use case: Dashboard showing "5,234 emails sent today"
     */
    long countBySentAtBetween(LocalDateTime startDate, LocalDateTime endDate);
}
