package com.example.notification_service.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * VENDOR_SUBSCRIPTION Entity
 * 
 * Purpose: Represents a tenant's subscription/plan with a specific vendor
 * 
 * Why this exists:
 * - Each tenant (organization) has their own API keys/credentials with vendors
 * - Different tenants may use different vendors for the same channel
 * - Allows tracking which vendor plan each tenant is using
 * - Enables per-tenant billing and usage analytics
 * 
 * Example: Tenant A uses Twilio for SMS, Tenant B uses AWS SNS for SMS
 */
@Entity
@Table(name = "vendor_subscription",
       indexes = {
           @Index(name = "idx_tenant_vendor", columnList = "tenant_id, vendor_id")
       })
public class VendorSubscription {
    
    // ============================================
    // PRIMARY KEY
    // ============================================
    /**
     * Unique identifier for each subscription
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "subscription_id")
    private Integer subscriptionId;
    
    // ============================================
    // FOREIGN KEYS
    // ============================================
    /**
     * Which tenant/organization owns this subscription
     * Links to the Recipient's tenant_id
     */
    @Column(name = "tenant_id", nullable = false)
    private Integer tenantId;
    
    /**
     * Which vendor this subscription is for
     * Links to Vendor entity
     * 
     * ManyToOne: Many subscriptions can belong to one vendor
     * Example: Multiple companies can subscribe to Twilio
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vendor_id", nullable = false)
    private Vendor vendor;
    
    // ============================================
    // SUBSCRIPTION DETAILS
    // ============================================
    /**
     * Name of the plan the tenant is subscribed to
     * Examples: "Basic", "Professional", "Enterprise", "Pay-as-you-go"
     * This helps track different pricing tiers
     */
    @Column(name = "plan_name", length = 100)
    private String planName;
    
    /**
     * Current status of the subscription
     * ACTIVE: Subscription is working, can send notifications
     * SUSPENDED: Temporarily disabled (payment issue, manual pause)
     * EXPIRED: Subscription period ended
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private SubscriptionStatus status;
    
    // ============================================
    // AUDIT TIMESTAMPS
    // ============================================
    /**
     * When this subscription was created
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    /**
     * When this subscription was last modified
     */
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // ============================================
    // ENUMS
    // ============================================
    /**
     * Subscription status values
     */
    public enum SubscriptionStatus {
        ACTIVE,      // Subscription is active and working
        SUSPENDED,   // Temporarily paused (payment issue, manual pause)
        EXPIRED      // Subscription period has ended
    }
    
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
    public VendorSubscription() {
    }
    
    /**
     * Constructor with essential fields
     * 
     * @param tenantId Tenant/organization ID
     * @param vendor Vendor entity this subscription is for
     * @param planName Name of the subscription plan
     * @param status Current subscription status
     */
    public VendorSubscription(Integer tenantId, Vendor vendor, String planName, SubscriptionStatus status) {
        this.tenantId = tenantId;
        this.vendor = vendor;
        this.planName = planName;
        this.status = status;
    }
    
    // ============================================
    // GETTERS AND SETTERS
    // ============================================
    public Integer getSubscriptionId() {
        return subscriptionId;
    }
    
    public void setSubscriptionId(Integer subscriptionId) {
        this.subscriptionId = subscriptionId;
    }
    
    public Integer getTenantId() {
        return tenantId;
    }
    
    public void setTenantId(Integer tenantId) {
        this.tenantId = tenantId;
    }
    
    public Vendor getVendor() {
        return vendor;
    }
    
    public void setVendor(Vendor vendor) {
        this.vendor = vendor;
    }
    
    public String getPlanName() {
        return planName;
    }
    
    public void setPlanName(String planName) {
        this.planName = planName;
    }
    
    public SubscriptionStatus getStatus() {
        return status;
    }
    
    public void setStatus(SubscriptionStatus status) {
        this.status = status;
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
        return "VendorSubscription{" +
                "subscriptionId=" + subscriptionId +
                ", tenantId=" + tenantId +
                ", vendor=" + (vendor != null ? vendor.getName() : "null") +
                ", planName='" + planName + '\'' +
                ", status=" + status +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}
