package com.example.notification_service.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * SMS_TEMPLATE Entity
 * 
 * Purpose: Stores reusable SMS message templates for different notification types
 * 
 * SMS templates are simpler than email templates because:
 * - No subject line needed
 * - No HTML formatting (plain text only)
 * - Character limit considerations (usually 160 chars per SMS segment)
 * 
 * Example:
 *   Notification Type: OTP
 *   Message: "Your verification code is {{otpCode}}. Valid for 5 minutes."
 */
@Entity
@Table(name = "sms_template",
       indexes = {
           @Index(name = "idx_tenant_type", columnList = "tenant_id, type_id")
       })
public class SmsTemplate {
    
    // ============================================
    // PRIMARY KEY
    // ============================================
    /**
     * Unique identifier for each SMS template
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "sms_template_id")
    private Integer smsTemplateId;
    
    // ============================================
    // FOREIGN KEYS
    // ============================================
    /**
     * Which tenant/organization owns this template
     */
    @Column(name = "tenant_id", nullable = false)
    private Integer tenantId;
    
    /**
     * What type of notification this template is for
     * Links to NotificationType entity
     * 
     * Example: OTP, ORDER_UPDATE, DELIVERY_STATUS
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "type_id", nullable = false)
    private NotificationType notificationType;
    
    // ============================================
    // TEMPLATE CONTENT
    // ============================================
    /**
     * Human-friendly name for this template
     * Example: "OTP SMS Template", "Delivery Notification v1"
     * Helps identify templates in admin panel
     */
    @Column(name = "template_name", nullable = false, length = 255)
    private String templateName;
    
    /**
     * SMS message template with placeholders
     * Example: "Hi {{name}}! Your order {{orderId}} will arrive by {{date}}."
     * 
     * Important: Keep messages concise!
     * - 160 chars = 1 SMS segment
     * - 161-306 chars = 2 SMS segments (costs double)
     * - Each segment costs money, so brevity is important
     */
    @Column(name = "message_template", nullable = false, columnDefinition = "TEXT")
    private String messageTemplate;
    
    // ============================================
    // AUDIT TIMESTAMPS
    // ============================================
    /**
     * When this template was created
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    /**
     * When this template was last updated
     */
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // ============================================
    // LIFECYCLE CALLBACKS
    // ============================================
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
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
    public SmsTemplate() {
    }
    
    /**
     * Constructor with essential fields
     * 
     * @param tenantId Tenant/organization ID
     * @param notificationType Type of notification (OTP, ORDER_UPDATE, etc.)
     * @param templateName Friendly name for the template
     * @param messageTemplate SMS message body with placeholders
     */
    public SmsTemplate(Integer tenantId, NotificationType notificationType,
                      String templateName, String messageTemplate) {
        this.tenantId = tenantId;
        this.notificationType = notificationType;
        this.templateName = templateName;
        this.messageTemplate = messageTemplate;
    }
    
    // ============================================
    // GETTERS AND SETTERS
    // ============================================
    public Integer getSmsTemplateId() {
        return smsTemplateId;
    }
    
    public void setSmsTemplateId(Integer smsTemplateId) {
        this.smsTemplateId = smsTemplateId;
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
    
    public String getTemplateName() {
        return templateName;
    }
    
    public void setTemplateName(String templateName) {
        this.templateName = templateName;
    }
    
    public String getMessageTemplate() {
        return messageTemplate;
    }
    
    public void setMessageTemplate(String messageTemplate) {
        this.messageTemplate = messageTemplate;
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
    /**
     * Get the length of the message template
     * Useful for checking if it fits in one SMS segment (160 chars)
     */
    public int getMessageLength() {
        return messageTemplate != null ? messageTemplate.length() : 0;
    }
    
    @Override
    public String toString() {
        return "SmsTemplate{" +
                "smsTemplateId=" + smsTemplateId +
                ", tenantId=" + tenantId +
                ", notificationType=" + (notificationType != null ? notificationType.getTypeCode() : "null") +
                ", templateName='" + templateName + '\'' +
                ", messageLength=" + getMessageLength() +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}
