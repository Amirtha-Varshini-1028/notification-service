package com.example.notification_service.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * NOTIFICATION_ERROR Entity
 * 
 * Purpose: Tracks errors and failures in the notification system
 * 
 * When a notification fails:
 * - NotificationLog.status = FAILED or DEAD
 * - Create a NotificationError record with details
 * 
 * This helps with:
 * - Debugging: What went wrong and why?
 * - Vendor monitoring: Which vendor has most failures?
 * - Issue resolution: Track which errors have been resolved
 * - Analytics: Common failure patterns (invalid email, rate limits, etc.)
 * 
 * Relationship: 1 NotificationLog can have many NotificationError records
 * (one for each retry that failed)
 */
@Entity
@Table(name = "notification_error",
       indexes = {
           @Index(name = "idx_notification_id", columnList = "notification_id"),
           @Index(name = "idx_vendor_id", columnList = "vendor_id"),
           @Index(name = "idx_resolved", columnList = "resolved"),
           @Index(name = "idx_dead_at", columnList = "dead_at")
       })
public class NotificationError {
    
    // ============================================
    // PRIMARY KEY
    // ============================================
    /**
     * Unique identifier for each error record
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "error_id")
    private Integer errorId;
    
    // ============================================
    // FOREIGN KEYS - RELATIONSHIPS
    // ============================================
    /**
     * Which notification failed?
     * Links to NotificationLog entity
     * 
     * One notification can have multiple errors (one per retry attempt)
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "notification_id", nullable = false)
    private NotificationLog notificationLog;
    
    /**
     * Which vendor returned this error?
     * Links to Vendor entity
     * 
     * This is important for:
     * - Vendor reliability tracking
     * - Identifying vendor-specific issues
     * - Deciding when to switch vendors
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vendor_id", nullable = false)
    private Vendor vendor;
    
    // ============================================
    // ERROR DETAILS
    // ============================================
    /**
     * Detailed error message from the vendor or system
     * 
     * Examples:
     * - "Invalid email address format"
     * - "Rate limit exceeded: 100 emails per minute"
     * - "Invalid API credentials"
     * - "Recipient email bounced - mailbox does not exist"
     * - "Network timeout after 30 seconds"
     * 
     * This raw message helps with debugging
     */
    @Column(name = "error_message", nullable = false, columnDefinition = "TEXT")
    private String errorMessage;
    
    /**
     * When this error occurred / when notification became DEAD
     * If status=DEAD, this is the final failure time
     */
    @Column(name = "dead_at", nullable = false)
    private LocalDateTime deadAt;
    
    /**
     * Has this error been investigated and resolved?
     * 
     * false: New error, needs investigation
     * true: Error has been reviewed and addressed
     * 
     * Use cases:
     * - Track which errors still need attention
     * - Filter dashboard to show only unresolved errors
     * - Measure time to resolution
     */
    @Column(name = "resolved", nullable = false)
    private Boolean resolved = false;
    
    // ============================================
    // LIFECYCLE CALLBACKS
    // ============================================
    @PrePersist
    protected void onCreate() {
        if (this.deadAt == null) {
            this.deadAt = LocalDateTime.now();
        }
        if (this.resolved == null) {
            this.resolved = false;
        }
    }
    
    // ============================================
    // CONSTRUCTORS
    // ============================================
    /**
     * Default no-arg constructor (required by JPA)
     */
    public NotificationError() {
    }
    
    /**
     * Constructor with essential fields
     */
    public NotificationError(NotificationLog notificationLog, Vendor vendor,
                           String errorMessage) {
        this.notificationLog = notificationLog;
        this.vendor = vendor;
        this.errorMessage = errorMessage;
        this.deadAt = LocalDateTime.now();
        this.resolved = false;
    }
    
    // ============================================
    // BUSINESS LOGIC METHODS
    // ============================================
    /**
     * Mark this error as resolved after investigation
     */
    public void markAsResolved() {
        this.resolved = true;
    }
    
    /**
     * Check if error is a rate limit issue
     * (Simple heuristic - in production, you'd have more sophisticated detection)
     */
    public boolean isRateLimitError() {
        return errorMessage != null &&
               (errorMessage.toLowerCase().contains("rate limit") ||
                errorMessage.toLowerCase().contains("too many requests") ||
                errorMessage.toLowerCase().contains("429"));
    }
    
    /**
     * Check if error is due to invalid recipient
     */
    public boolean isInvalidRecipientError() {
        return errorMessage != null &&
               (errorMessage.toLowerCase().contains("invalid email") ||
                errorMessage.toLowerCase().contains("invalid phone") ||
                errorMessage.toLowerCase().contains("bounced") ||
                errorMessage.toLowerCase().contains("does not exist"));
    }
    
    // ============================================
    // GETTERS AND SETTERS
    // ============================================
    public Integer getErrorId() {
        return errorId;
    }
    
    public void setErrorId(Integer errorId) {
        this.errorId = errorId;
    }
    
    public NotificationLog getNotificationLog() {
        return notificationLog;
    }
    
    public void setNotificationLog(NotificationLog notificationLog) {
        this.notificationLog = notificationLog;
    }
    
    public Vendor getVendor() {
        return vendor;
    }
    
    public void setVendor(Vendor vendor) {
        this.vendor = vendor;
    }
    
    public String getErrorMessage() {
        return errorMessage;
    }
    
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
    
    public LocalDateTime getDeadAt() {
        return deadAt;
    }
    
    public void setDeadAt(LocalDateTime deadAt) {
        this.deadAt = deadAt;
    }
    
    public Boolean getResolved() {
        return resolved;
    }
    
    public void setResolved(Boolean resolved) {
        this.resolved = resolved;
    }
    
    // ============================================
    // UTILITY METHODS
    // ============================================
    @Override
    public String toString() {
        return "NotificationError{" +
                "errorId=" + errorId +
                ", vendor=" + (vendor != null ? vendor.getName() : "null") +
                ", errorMessage='" + errorMessage + '\'' +
                ", deadAt=" + deadAt +
                ", resolved=" + resolved +
                '}';
    }
}
