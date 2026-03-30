package com.example.notification_service.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * TXN_EMAIL Entity (Email Transaction Record)
 * 
 * Purpose: Stores the actual email details that were sent
 * 
 * Why separate from NotificationLog?
 * - NotificationLog tracks the notification lifecycle (PENDING → SENT)
 * - TxnEmail stores the actual content that was sent (subject, body, addresses)
 * - This separation allows:
 *   1. Query notification_log for statistics without loading heavy email bodies
 *   2. Keep a detailed audit trail of exactly what was sent
 *   3. Support debugging: "What did we actually send to this user?"
 * 
 * Relationship: 1-to-1 with NotificationLog (only when channel=EMAIL)
 */
@Entity
@Table(name = "txn_email",
       indexes = {
           @Index(name = "idx_notification_id", columnList = "notification_id"),
           @Index(name = "idx_subscription_id", columnList = "subscription_id"),
           @Index(name = "idx_sent_at", columnList = "sent_at")
       })
public class TxnEmail {
    
    // ============================================
    // PRIMARY KEY
    // ============================================
    /**
     * Unique identifier for each email transaction
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "tx_email_id")
    private Integer txEmailId;
    
    // ============================================
    // FOREIGN KEYS - RELATIONSHIPS
    // ============================================
    /**
     * Links back to the NotificationLog entry
     * This is a 1-to-1 relationship
     * 
     * When a notification with channel=EMAIL is sent,
     * we create both a NotificationLog entry and a TxnEmail entry
     */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "notification_id", nullable = false, unique = true)
    private NotificationLog notificationLog;
    
    /**
     * Which vendor subscription was used to send this email
     * Links to VendorSubscription entity
     * 
     * This helps with:
     * - Billing: Track usage per subscription
     * - Analytics: Which vendor sends most emails?
     * - Debugging: Which credentials were used?
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subscription_id", nullable = false)
    private VendorSubscription vendorSubscription;
    
    // ============================================
    // EMAIL DETAILS
    // ============================================
    /**
     * Sender's email address
     * Example: "noreply@yourcompany.com", "support@store.com"
     * Must be verified with the email vendor (AWS SES, SendGrid, etc.)
     */
    @Column(name = "from_email", nullable = false, length = 255)
    private String fromEmail;
    
    /**
     * Recipient's email address
     * The actual email where the notification was sent
     */
    @Column(name = "to_email", nullable = false, length = 255)
    private String toEmail;
    
    /**
     * Email subject line (after placeholder replacement)
     * Example: "Your order #12345 has been placed!"
     * This is the FINAL subject that was actually sent
     */
    @Column(name = "subject", nullable = false, length = 500)
    private String subject;
    
    /**
     * HTML version of the email body (after placeholder replacement)
     * This is the FINAL HTML that was actually sent
     * Can be very large, hence TEXT type
     */
    @Column(name = "html_body", columnDefinition = "TEXT")
    private String htmlBody;
    
    /**
     * Plain text version of the email body (after placeholder replacement)
     * This is the FINAL text that was actually sent
     * Fallback for clients that don't support HTML
     */
    @Column(name = "text_body", columnDefinition = "TEXT")
    private String textBody;
    
    // ============================================
    // AUDIT TIMESTAMP
    // ============================================
    /**
     * Exact timestamp when the email was sent to the vendor's API
     * This is different from NotificationLog.created_at
     * 
     * Example timeline:
     * - NotificationLog.created_at: Request received
     * - NotificationLog.updated_at: Queued for processing
     * - TxnEmail.sent_at: Actually sent to vendor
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
    public TxnEmail() {
    }
    
    /**
     * Constructor with essential fields
     */
    public TxnEmail(NotificationLog notificationLog, VendorSubscription vendorSubscription,
                   String fromEmail, String toEmail, String subject,
                   String htmlBody, String textBody) {
        this.notificationLog = notificationLog;
        this.vendorSubscription = vendorSubscription;
        this.fromEmail = fromEmail;
        this.toEmail = toEmail;
        this.subject = subject;
        this.htmlBody = htmlBody;
        this.textBody = textBody;
        this.sentAt = LocalDateTime.now();
    }
    
    // ============================================
    // GETTERS AND SETTERS
    // ============================================
    public Integer getTxEmailId() {
        return txEmailId;
    }
    
    public void setTxEmailId(Integer txEmailId) {
        this.txEmailId = txEmailId;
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
    
    public String getFromEmail() {
        return fromEmail;
    }
    
    public void setFromEmail(String fromEmail) {
        this.fromEmail = fromEmail;
    }
    
    public String getToEmail() {
        return toEmail;
    }
    
    public void setToEmail(String toEmail) {
        this.toEmail = toEmail;
    }
    
    public String getSubject() {
        return subject;
    }
    
    public void setSubject(String subject) {
        this.subject = subject;
    }
    
    public String getHtmlBody() {
        return htmlBody;
    }
    
    public void setHtmlBody(String htmlBody) {
        this.htmlBody = htmlBody;
    }
    
    public String getTextBody() {
        return textBody;
    }
    
    public void setTextBody(String textBody) {
        this.textBody = textBody;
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
        return "TxnEmail{" +
                "txEmailId=" + txEmailId +
                ", fromEmail='" + fromEmail + '\'' +
                ", toEmail='" + toEmail + '\'' +
                ", subject='" + subject + '\'' +
                ", sentAt=" + sentAt +
                '}';
    }
}
