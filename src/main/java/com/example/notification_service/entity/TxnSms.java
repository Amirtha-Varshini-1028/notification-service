package com.example.notification_service.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * TXN_SMS Entity (SMS Transaction Record)
 * 
 * Purpose: Stores the actual SMS details that were sent
 * 
 * Similar to TxnEmail, but for SMS messages:
 * - Tracks the exact message sent to which phone number
 * - Links to the notification in NotificationLog
 * - Provides audit trail for debugging and compliance
 * - Helps with billing and usage analytics
 * 
 * Relationship: 1-to-1 with NotificationLog (only when channel=SMS)
 */
@Entity
@Table(name = "txn_sms",
       indexes = {
           @Index(name = "idx_notification_id", columnList = "notification_id"),
           @Index(name = "idx_subscription_id", columnList = "subscription_id"),
           @Index(name = "idx_sent_at", columnList = "sent_at")
       })
public class TxnSms {
    
    // ============================================
    // PRIMARY KEY
    // ============================================
    /**
     * Unique identifier for each SMS transaction
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "tx_sms_id")
    private Integer txSmsId;
    
    // ============================================
    // FOREIGN KEYS - RELATIONSHIPS
    // ============================================
    /**
     * Links back to the NotificationLog entry
     * This is a 1-to-1 relationship
     * 
     * When a notification with channel=SMS is sent,
     * we create both a NotificationLog entry and a TxnSms entry
     */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "notification_id", nullable = false, unique = true)
    private NotificationLog notificationLog;
    
    /**
     * Which vendor subscription was used to send this SMS
     * Links to VendorSubscription entity
     * 
     * This is important because:
     * - Each SMS costs money (especially internationally)
     * - We need to track which tenant's subscription was charged
     * - Analytics: Which vendor is most used? Which has best delivery rates?
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subscription_id", nullable = false)
    private VendorSubscription vendorSubscription;
    
    // ============================================
    // SMS DETAILS
    // ============================================
    /**
     * Recipient's phone number
     * Should include country code: +1234567890
     * This is the actual phone number where the SMS was sent
     */
    @Column(name = "phone_number", nullable = false, length = 20)
    private String phoneNumber;
    
    /**
     * The actual SMS message that was sent (after placeholder replacement)
     * Example: "Your OTP is 123456. Valid for 5 minutes."
     * 
     * This is the FINAL message that was sent to the vendor
     * 
     * Important: SMS pricing is based on message length
     * - 160 chars or less = 1 SMS credit
     * - 161-306 chars = 2 SMS credits
     * - Each additional 153 chars = 1 more credit
     */
    @Column(name = "message_body", nullable = false, columnDefinition = "TEXT")
    private String messageBody;
    
    // ============================================
    // AUDIT TIMESTAMP
    // ============================================
    /**
     * Exact timestamp when the SMS was sent to the vendor's API
     * 
     * Timeline example:
     * - NotificationLog.created_at: 10:00:00 (Request received)
     * - NotificationLog.updated_at: 10:00:01 (Queued)
     * - TxnSms.sent_at: 10:00:02 (Actually sent to Twilio/AWS SNS)
     */
    @Column(name = "sent_at", nullable = false)
    private LocalDateTime sentAt;
    
    // ============================================
    // LIFECYCLE CALLBACKS
    // ============================================
    @PrePersist
    protected void onCreate() {
        if (this.sentAt == null) {
            this.sentAt = LocalDateTime.now();
        }
    }
    
    // ============================================
    // CONSTRUCTORS
    // ============================================
    /**
     * Default no-arg constructor (required by JPA)
     */
    public TxnSms() {
    }
    
    /**
     * Constructor with essential fields
     */
    public TxnSms(NotificationLog notificationLog, VendorSubscription vendorSubscription,
                 String phoneNumber, String messageBody) {
        this.notificationLog = notificationLog;
        this.vendorSubscription = vendorSubscription;
        this.phoneNumber = phoneNumber;
        this.messageBody = messageBody;
        this.sentAt = LocalDateTime.now();
    }
    
    // ============================================
    // BUSINESS LOGIC METHODS
    // ============================================
    /**
     * Calculate how many SMS segments this message will use
     * This affects billing cost
     * 
     * @return Number of SMS segments (1 segment = 160 chars for GSM, 70 for Unicode)
     */
    public int getSmsSegmentCount() {
        if (messageBody == null || messageBody.isEmpty()) {
            return 0;
        }
        
        // Simplified calculation (assumes GSM encoding)
        // In production, you'd check for Unicode characters
        int length = messageBody.length();
        
        if (length <= 160) {
            return 1;
        } else {
            // Multi-part SMS uses 153 chars per segment (7 chars for concatenation header)
            return (int) Math.ceil((double) length / 153);
        }
    }
    
    // ============================================
    // GETTERS AND SETTERS
    // ============================================
    public Integer getTxSmsId() {
        return txSmsId;
    }
    
    public void setTxSmsId(Integer txSmsId) {
        this.txSmsId = txSmsId;
    }
    
    public NotificationLog getNotificationLog() {
        return notificationLog;
    }
    
    public void setNotificationLog(NotificationLog notificationLog) {
        this.notificationLog = notificationLog;
    }
    
    public VendorSubscription getVendorSubscription() {
        return vendorSubscription;
    }
    
    public void setVendorSubscription(VendorSubscription vendorSubscription) {
        this.vendorSubscription = vendorSubscription;
    }
    
    public String getPhoneNumber() {
        return phoneNumber;
    }
    
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
    
    public String getMessageBody() {
        return messageBody;
    }
    
    public void setMessageBody(String messageBody) {
        this.messageBody = messageBody;
    }
    
    public LocalDateTime getSentAt() {
        return sentAt;
    }
    
    public void setSentAt(LocalDateTime sentAt) {
        this.sentAt = sentAt;
    }
    
    // ============================================
    // UTILITY METHODS
    // ============================================
    @Override
    public String toString() {
        return "TxnSms{" +
                "txSmsId=" + txSmsId +
                ", phoneNumber='" + phoneNumber + '\'' +
                ", messageLength=" + (messageBody != null ? messageBody.length() : 0) +
                ", segments=" + getSmsSegmentCount() +
                ", sentAt=" + sentAt +
                '}';
    }
}
