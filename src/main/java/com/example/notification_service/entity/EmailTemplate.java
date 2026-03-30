package com.example.notification_service.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * EMAIL_TEMPLATE Entity
 * 
 * Purpose: Stores reusable email templates for different notification types
 * 
 * How it works:
 * - Each tenant can create their own templates for each notification type
 * - Templates support placeholders like {{userName}}, {{orderNumber}}
 * - When sending an email, the system picks the right template and replaces placeholders
 * 
 * Example:
 *   Notification Type: ORDER_PLACED
 *   Subject: "Your order {{orderNumber}} has been placed!"
 *   Body: "Hi {{userName}}, thanks for ordering from us..."
 */
@Entity
@Table(name = "email_template",
       indexes = {
           @Index(name = "idx_tenant_type", columnList = "tenant_id, type_id")
       })
public class EmailTemplate {
    
    // ============================================
    // PRIMARY KEY
    // ============================================
    /**
     * Unique identifier for each email template
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "email_template_id")
    private Integer emailTemplateId;
    
    // ============================================
    // FOREIGN KEYS
    // ============================================
    /**
     * Which tenant/organization owns this template
     * Allows different companies to have their own branded templates
     */
    @Column(name = "tenant_id", nullable = false)
    private Integer tenantId;
    
    /**
     * What type of notification this template is for
     * Links to NotificationType entity
     * 
     * 
     * 
     * Example: ORDER_PLACED, PASSWORD_RESET, WELCOME_EMAIL
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "type_id", nullable = false)
    private NotificationType notificationType;
    
    // ============================================
    // TEMPLATE CONTENT
    // ============================================
    /**
     * Human-friendly name for this template
     * Example: "Order Confirmation Email v2", "Welcome Email - Holiday Edition"
     * Helps identify templates in admin panel
     */
    @Column(name = "template_name", nullable = false, length = 255)
    private String templateName;
    
    /**
     * Email subject line template
     * Can contain placeholders: "Your order {{orderNumber}} is confirmed!"
     * Placeholders will be replaced with actual values when sending
     */
    @Column(name = "subject_template", nullable = false, length = 500)
    private String subjectTemplate;
    
    /**
     * HTML version of the email body
     * Contains rich formatting, images, styling
     * Example: "<h1>Hello {{userName}}</h1><p>Your order...</p>"
     */
    @Column(name = "html_body_template", columnDefinition = "TEXT")
    private String htmlBodyTemplate;
    
    /**
     * Plain text version of the email body
     * Fallback for email clients that don't support HTML
     * Example: "Hello {{userName}}, Your order..."
     */
    @Column(name = "text_body_template", columnDefinition = "TEXT")
    private String textBodyTemplate;
    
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
     * Useful for versioning and audit trails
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
    public EmailTemplate() {
    }
    
    /**
     * Constructor with essential fields
     * 
     * @param tenantId Tenant/organization ID
     * @param notificationType Type of notification (ORDER_PLACED, etc.)
     * @param templateName Friendly name for the template
     * @param subjectTemplate Email subject with placeholders
     * @param htmlBodyTemplate HTML email body with placeholders
     * @param textBodyTemplate Plain text email body with placeholders
     */
    public EmailTemplate(Integer tenantId, NotificationType notificationType, String templateName,
                        String subjectTemplate, String htmlBodyTemplate, String textBodyTemplate) {
        this.tenantId = tenantId;
        this.notificationType = notificationType;
        this.templateName = templateName;
        this.subjectTemplate = subjectTemplate;
        this.htmlBodyTemplate = htmlBodyTemplate;
        this.textBodyTemplate = textBodyTemplate;
    }
    
    // ============================================
    // GETTERS AND SETTERS
    // ============================================
    public Integer getEmailTemplateId() {
        return emailTemplateId;
    }
    
    public void setEmailTemplateId(Integer emailTemplateId) {
        this.emailTemplateId = emailTemplateId;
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
    
    public String getSubjectTemplate() {
        return subjectTemplate;
    }
    
    public void setSubjectTemplate(String subjectTemplate) {
        this.subjectTemplate = subjectTemplate;
    }
    
    public String getHtmlBodyTemplate() {
        return htmlBodyTemplate;
    }
    
    public void setHtmlBodyTemplate(String htmlBodyTemplate) {
        this.htmlBodyTemplate = htmlBodyTemplate;
    }
    
    public String getTextBodyTemplate() {
        return textBodyTemplate;
    }
    
    public void setTextBodyTemplate(String textBodyTemplate) {
        this.textBodyTemplate = textBodyTemplate;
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
        return "EmailTemplate{" +
                "emailTemplateId=" + emailTemplateId +
                ", tenantId=" + tenantId +
                ", notificationType=" + (notificationType != null ? notificationType.getTypeCode() : "null") +
                ", templateName='" + templateName + '\'' +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}
