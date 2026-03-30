package com.example.notification_service.repository;

import com.example.notification_service.entity.TxnSms;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * TXN_SMS Repository
 * 
 * Purpose: Data Access Layer for TxnSms entity
 * 
 * Similar to TxnEmailRepository but for SMS transactions
 */
@Repository
public interface TxnSmsRepository extends JpaRepository<TxnSms, Integer> {
    
    /**
     * Find SMS transaction by notification ID
     * 
     * SQL: SELECT * FROM txn_sms WHERE notification_id = ?
     * 
     * @param notificationId The notification ID (from notification_log)
     * @return Optional containing the SMS transaction if found
     * 
     * Use case: Given a notification ID, get the actual SMS that was sent
     */
    Optional<TxnSms> findByNotificationLog_NotificationId(Integer notificationId);
    
    /**
     * Find all SMS sent to a specific phone number
     * 
     * SQL: SELECT * FROM txn_sms WHERE phone_number = ?
     * 
     * @param phoneNumber The recipient phone number
     * @return List of all SMS sent to that number
     * 
     * Use case: "Show me all SMS we sent to +1234567890"
     */
    List<TxnSms> findByPhoneNumber(String phoneNumber);
    
    /**
     * Find SMS sent within a date range
     * 
     * SQL: SELECT * FROM txn_sms 
     *      WHERE sent_at BETWEEN ? AND ?
     * 
     * @param startDate Start of the date range
     * @param endDate End of the date range
     * @return List of SMS sent in that period
     * 
     * Use case: Generate SMS delivery report for billing period
     */
    List<TxnSms> findBySentAtBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * Find SMS by subscription (vendor subscription used)
     * 
     * SQL: SELECT * FROM txn_sms WHERE subscription_id = ?
     * 
     * @param subscriptionId The vendor subscription ID
     * @return List of SMS sent using that subscription
     * 
     * Use case: "How many SMS did we send via Twilio this month?"
     * Critical for billing since SMS has per-message cost
     */
    List<TxnSms> findByVendorSubscription_SubscriptionId(Integer subscriptionId);
    
    /**
     * Count SMS sent within a date range
     * 
     * SQL: SELECT COUNT(*) FROM txn_sms 
     *      WHERE sent_at BETWEEN ? AND ?
     * 
     * @param startDate Start of date range
     * @param endDate End of date range
     * @return Number of SMS sent
     * 
     * Use case: Dashboard showing "1,234 SMS sent today"
     */
    long countBySentAtBetween(LocalDateTime startDate, LocalDateTime endDate);
}
