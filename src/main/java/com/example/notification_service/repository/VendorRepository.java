package com.example.notification_service.repository;

import com.example.notification_service.entity.Vendor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * VENDOR Repository
 * 
 * Purpose: Data Access Layer for Vendor entity
 * 
 * Handles queries for finding vendors by:
 * - Name (TWILIO, AWS_SES, etc.)
 * - Channel (EMAIL or SMS)
 * - Status (ACTIVE or INACTIVE)
 */
@Repository
public interface VendorRepository extends JpaRepository<Vendor, Integer> {
    
    /**
     * Find a vendor by its name
     * 
     * SQL: SELECT * FROM vendor WHERE name = ?
     * 
     * @param name Vendor name (e.g., "TWILIO", "AWS_SES")
     * @return Optional containing the Vendor if found
     * 
     * Use case: Look up vendor by name when configuring subscriptions
     */
    Optional<Vendor> findByName(String name);
    
    /**
     * Find all vendors for a specific channel
     * 
     * SQL: SELECT * FROM vendor WHERE channel = ?
     * 
     * @param channel Channel type (EMAIL or SMS)
     * @return List of vendors supporting that channel
     * 
     * Use case: Get all email providers or all SMS providers
     * Example: findByChannel(ChannelType.EMAIL) → [AWS_SES, SendGrid, Mailgun]
     */
    List<Vendor> findByChannel(Vendor.ChannelType channel);
    
    /**
     * Find all active vendors for a specific channel
     * 
     * SQL: SELECT * FROM vendor WHERE channel = ? AND status = 'ACTIVE'
     * 
     * @param channel Channel type (EMAIL or SMS)
     * @param status Vendor status (ACTIVE)
     * @return List of active vendors for that channel
     * 
     * Use case: Get only working/available vendors when sending notifications
     * Example: findByChannelAndStatus(ChannelType.SMS, VendorStatus.ACTIVE)
     */
    List<Vendor> findByChannelAndStatus(Vendor.ChannelType channel, Vendor.VendorStatus status);
    
    /**
     * Find all vendors by status
     * 
     * SQL: SELECT * FROM vendor WHERE status = ?
     * 
     * @param status Vendor status (ACTIVE or INACTIVE)
     * @return List of vendors with that status
     * 
     * Use case: Admin panel showing which vendors are down/inactive
     */
    List<Vendor> findByStatus(Vendor.VendorStatus status);
    
    /**
     * Check if a vendor exists with the given name
     * 
     * SQL: SELECT COUNT(*) > 0 FROM vendor WHERE name = ?
     * 
     * @param name Vendor name to check
     * @return true if exists, false otherwise
     * 
     * Use case: Prevent duplicate vendor creation
     */
    boolean existsByName(String name);
}
