package com.example.notification_service.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * NOTIFICATION_LOG Entity (CENTRAL TABLE)
 * 
 * Purpose: The heart of the notification system - tracks every notification request
 * 
 * This is the main table that:
 * - Records every notification that needs to be sent
 * - Tracks its status (PENDING → QUEUED → SENT or FAILED → DEAD)
 * - Links to recipient, vendor subscription, and notification type
 * - Manages retry logic for failed notifications
 * 
 * Flow:
 * 1. API receives request to send notification
 * 2. Create entry in notification_log with status=PENDING
 * 3. Queue it (status=QUEUED)
 * 4. Attempt to send via vendor
 * 5. Update status to SENT (success) or FAILED (error)
 * 6. If FAILED, retry up to max_retries times
 * 7. If all retries fail, mark as DEAD
 */
@Entity
@Table(name = "notification_log",
       indexes = {
           @Index(name = "idx_tenant_status", columnList = "tenant_id, status"),
           @Index(name = "idx_created_at", columnList = "created_at"),
           @Index(name = "idx_recipient_id", columnList = "recipient_id")
       })
public class NotificationLog {
    
    // ============================================
    // PRIMARY KEY
    // ============================================
    /**
     * Unique identifier for each notification
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "notification_id")
    private Integer notificationId;
    
    // ============================================
    // MULTI-TENANCY
    // ============================================
    /**
     * Tenant/organization ID
     * For isolating data between different organizations
     */
    @Column(name = "tenant_id", nullable = false)
    private Integer tenantId;
    
    // ============================================
    // FOREIGN KEYS - RELATIONSHIPS
    // ============================================
    /**
     * What type of notification is this?
     * Links to NotificationType (ORDER_PLACED, OTP, etc.)
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "type_id", nullable = false)
    private NotificationType notificationType;
    
    /**
     * Who should receive this notification?
     * Links to Recipient entity
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recipient_id", nullable = false)
    private Recipient recipient;
    
    /**
     * Which vendor subscription should be used to send this?
     * Links to VendorSubscription entity
     * This determines which vendor's API credentials to use
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subscription_id", nullable = false)
    private VendorSubscription vendorSubscription;
    
    // ============================================
    // NOTIFICATION DETAILS
    // ============================================
    /**
     * Communication channel for this notification
     * EMAIL: Send via email
     * SMS: Send via SMS/text message
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "channel", nullable = false, length = 10)
    private ChannelType channel;
    
    /**
     * Current status of the notification in its lifecycle
     * 
     * PENDING: Just created, not yet queued
     * QUEUED: In queue, waiting to be sent
     * SENT: Successfully delivered to vendor
     * FAILED: Failed to send, will retry
     * DEAD: All retries exhausted, permanently failed
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private NotificationStatus status;
    
    // ============================================
    // RETRY LOGIC
    // ============================================
    /**
     * How many times we've already tried to send this notification
     * Incremented after each failed attempt
     */
    @Column(name = "msg_retries", nullable = false)
    private Integer msgRetries = 0;
    
    /**
     * Maximum number of retry attempts allowed
     * After this many failures, status becomes DEAD
     * Typical value: 3-5 retries
     */
    @Column(name = "max_retries", nullable = false)
    private Integer maxRetries = 3;
    
    // ============================================
    // AUDIT TIMESTAMPS
    // ============================================
    /**
     * When this notification was first created/requested
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    /**
     * When this notification was last updated (status change, retry, etc.)
     */
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // ============================================
    // ENUMS
    // ============================================
    /**
     * Communication channels supported
     */
    public enum ChannelType {
        EMAIL,  // Email notification
        SMS     // SMS/text message notification
    }
    
    /**
     * Notification lifecycle statuses
     */
    public enum NotificationStatus {
        PENDING,  // Created, not yet queued
        QUEUED,   // In queue, waiting to be processed
        SENT,     // Successfully sent to vendor
        FAILED,   // Failed, but will retry
        DEAD      // All retries failed, permanently failed
    }
    
    // ============================================
    // LIFECYCLE CALLBACKS
    // ============================================
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        
        // Set default values if not provided
        if (this.msgRetries == null) {
            this.msgRetries = 0;
        }
        if (this.maxRetries == null) {
            this.maxRetries = 3;
        }
        if (this.status == null) {
            this.status = NotificationStatus.PENDING;
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
    
    // ============================================
    // CONSTRUCTORS
    // ============================================
    /**
     * Default no-arg constructor (required by JPA)
     */
    public NotificationLog() {
    }
    
    /**
     * Constructor with essential fields
     */
    public NotificationLog(Integer tenantId, NotificationType notificationType,
                          Recipient recipient, VendorSubscription vendorSubscription,
                          ChannelType channel, NotificationStatus status) {
        this.tenantId = tenantId;
        this.notificationType = notificationType;
        this.recipient = recipient;
        this.vendorSubscription = vendorSubscription;
        this.channel = channel;
        this.status = status;
        this.msgRetries = 0;
        this.maxRetries = 3;
    }
    
    // ============================================
    // BUSINESS LOGIC METHODS
    // ============================================
    /**
     * Check if this notification can be retried
     * @return true if msg_retries < max_retries
     */
    public boolean canRetry() {
        return this.msgRetries < this.maxRetries;
    }
    
    /**
     * Increment retry counter and check if we should mark as DEAD
     */
    public void incrementRetry() {
        this.msgRetries++;
        if (this.msgRetries >= this.maxRetries) {
            this.status = NotificationStatus.DEAD;
        }
    }
    
    // ============================================
    // GETTERS AND SETTERS
    // ============================================
    public Integer getNotificationId() {
        return notificationId;
    }
    
    public void setNotificationId(Integer notificationId) {
        this.notificationId = notificationId;
    }
    
    public Integer getTenantId() {
        return tenantId;
    }
    
    public void setTenantId(Integer tenantId) {
        this.tenantId = tenantId;
    }
    
    public NotificationType getNotificationType() {
        return notificationType;
    }
    
    public void setNotificationType(NotificationType notificationType) {
        this.notificationType = notificationType;
    }
    
    public Recipient getRecipient() {
        return recipient;
    }
    
    public void setRecipient(Recipient recipient) {
        this.recipient = recipient;
    }
    
    public VendorSubscription getVendorSubscription() {
        return vendorSubscription;
    }
    
    public void setVendorSubscription(VendorSubscription vendorSubscription) {
        this.vendorSubscription = vendorSubscription;
    }
    
    public ChannelType getChannel() {
        return channel;
    }
    
    public void setChannel(ChannelType channel) {
        this.channel = channel;
    }
    
    public NotificationStatus getStatus() {
        return status;
    }
    
    public void setStatus(NotificationStatus status) {
        this.status = status;
    }
    
    public Integer getMsgRetries() {
        return msgRetries;
    }
    
    public void setMsgRetries(Integer msgRetries) {
        this.msgRetries = msgRetries;
    }
    
    public Integer getMaxRetries() {
        return maxRetries;
    }
    
    public void setMaxRetries(Integer maxRetries) {
        this.maxRetries = maxRetries;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    // ============================================
    // UTILITY METHODS
    // ============================================
    @Override
    public String toString() {
        return "NotificationLog{" +
                "notificationId=" + notificationId +
                ", tenantId=" + tenantId +
                ", channel=" + channel +
                ", status=" + status +
                ", msgRetries=" + msgRetries +
                ", maxRetries=" + maxRetries +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}
