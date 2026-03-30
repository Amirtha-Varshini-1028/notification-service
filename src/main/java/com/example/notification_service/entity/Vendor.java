package com.example.notification_service.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * VENDOR Entity
 * 
 * Purpose: Represents third-party service providers that actually send the notifications
 * Examples: 
 *   - Email: AWS SES, SendGrid, Mailgun
 *   - SMS: Twilio, AWS SNS, Nexmo
 * 
 * Each vendor specializes in one channel (EMAIL or SMS)
 * This allows the system to support multiple vendors and switch between them
 */
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Entity
@Table(name = "vendor")
public class Vendor {
    
    // ============================================
    // PRIMARY KEY
    // ============================================
    /**
     * Unique identifier for each vendor
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "vendor_id")
    private Integer vendorId;
    
    // ============================================
    // VENDOR INFORMATION
    // ============================================
    /**
     * Name of the vendor service
     * Examples: "TWILIO", "AWS_SES", "SENDGRID", "AWS_SNS"
     */
    @Column(name = "name", nullable = false, unique = true, length = 100)
    private String name;
    
    /**
     * Communication channel this vendor supports
     * ENUM: EMAIL or SMS
     * Each vendor only handles one type of communication
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "channel", nullable = false, length = 10)
    private ChannelType channel;
    
    /**
     * Current operational status of the vendor
     * ACTIVE: Vendor is available for sending notifications
     * INACTIVE: Vendor is temporarily disabled (maybe for maintenance)
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private VendorStatus status;
    
    // ============================================
    // AUDIT TIMESTAMPS
    // ============================================
    /**
     * When this vendor was added to the system
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    /**
     * When this vendor record was last updated
     */
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // ============================================
    // ENUMS
    // ============================================
    /**
     * Communication channel types supported by vendors
     */
    public enum ChannelType {
        EMAIL,  // For email notification vendors
        SMS     // For SMS notification vendors
    }
    
    /**
     * Vendor operational status
     */
    public enum VendorStatus {
        ACTIVE,    // Vendor is operational and can be used
        INACTIVE   // Vendor is disabled/unavailable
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
    public Vendor() {
    }
    
    /**
     * Constructor with essential fields
     * 
     * @param name Vendor name (e.g., "TWILIO")
     * @param channel Channel type (EMAIL or SMS)
     * @param status Vendor status (ACTIVE or INACTIVE)
     */
    public Vendor(String name, ChannelType channel, VendorStatus status) {
        this.name = name;
        this.channel = channel;
        this.status = status;
    }
    
    // ============================================
    // GETTERS AND SETTERS
    // ============================================
    public Integer getVendorId() {
        return vendorId;
    }
    
    public void setVendorId(Integer vendorId) {
        this.vendorId = vendorId;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public ChannelType getChannel() {
        return channel;
    }
    
    public void setChannel(ChannelType channel) {
        this.channel = channel;
    }
    
    public VendorStatus getStatus() {
        return status;
    }
    
    public void setStatus(VendorStatus status) {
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
        return "Vendor{" +
                "vendorId=" + vendorId +
                ", name='" + name + '\'' +
                ", channel=" + channel +
                ", status=" + status +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}
