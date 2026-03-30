package com.example.notification_service.repository;

import com.example.notification_service.entity.Vendor;
import com.example.notification_service.entity.VendorSubscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * VENDOR_SUBSCRIPTION Repository
 * 
 * Purpose: Data Access Layer for VendorSubscription entity
 * 
 * Handles queries for finding subscriptions by:
 * - Tenant (which company owns the subscription)
 * - Vendor (which service provider)
 * - Status (ACTIVE, SUSPENDED, EXPIRED)
 */
@Repository
public interface VendorSubscriptionRepository extends JpaRepository<VendorSubscription, Integer> {
    
    /**
     * Find all subscriptions for a specific tenant
     * 
     * SQL: SELECT * FROM vendor_subscription WHERE tenant_id = ?
     * 
     * @param tenantId The tenant/organization ID
     * @return List of all subscriptions for that tenant
     * 
     * Use case: Show company's active vendor subscriptions in admin panel
     */
    List<VendorSubscription> findByTenantId(Integer tenantId);
    
    /**
     * Find all active subscriptions for a tenant
     * 
     * SQL: SELECT * FROM vendor_subscription 
     *      WHERE tenant_id = ? AND status = 'ACTIVE'
     * 
     * @param tenantId The tenant/organization ID
     * @param status Subscription status (ACTIVE)
     * @return List of active subscriptions
     * 
     * Use case: Get only working subscriptions when sending notifications
     */
    List<VendorSubscription> findByTenantIdAndStatus(Integer tenantId, 
                                                      VendorSubscription.SubscriptionStatus status);
    
    /**
     * Find a specific tenant's subscription with a specific vendor
     * 
     * SQL: SELECT * FROM vendor_subscription 
     *      WHERE tenant_id = ? AND vendor_id = ?
     * 
     * @param tenantId The tenant/organization ID
     * @param vendor The vendor entity
     * @return Optional containing the subscription if found
     * 
     * Use case: Check if tenant has subscription with a specific vendor
     * Example: Does Tenant 1 have a Twilio subscription?
     */
    Optional<VendorSubscription> findByTenantIdAndVendor(Integer tenantId, Vendor vendor);
    
    /**
     * Find all subscriptions for a specific vendor (across all tenants)
     * 
     * SQL: SELECT * FROM vendor_subscription WHERE vendor_id = ?
     * 
     * @param vendor The vendor entity
     * @return List of all subscriptions using this vendor
     * 
     * Use case: Analytics - How many tenants use Twilio? SendGrid?
     */
    List<VendorSubscription> findByVendor(Vendor vendor);
    
    /**
     * Find active subscriptions for a tenant that use a specific vendor channel
     * 
     * This is a JOIN query between vendor_subscription and vendor tables
     * 
     * SQL: SELECT vs.* FROM vendor_subscription vs
     *      JOIN vendor v ON vs.vendor_id = v.vendor_id
     *      WHERE vs.tenant_id = ? 
     *        AND v.channel = ?
     *        AND vs.status = 'ACTIVE'
     * 
     * @param tenantId The tenant/organization ID
     * @param channel Channel type (EMAIL or SMS)
     * @param status Subscription status (ACTIVE)
     * @return List of active subscriptions for that channel
     * 
     * Use case: When sending an email, find which email vendor subscription to use
     * Example: findByTenantIdAndVendor_ChannelAndStatus(1, EMAIL, ACTIVE)
     */
    List<VendorSubscription> findByTenantIdAndVendor_ChannelAndStatus(
            Integer tenantId, 
            Vendor.ChannelType channel,
            VendorSubscription.SubscriptionStatus status
    );
    
    /**
     * Check if a subscription exists for tenant + vendor combination
     * 
     * SQL: SELECT COUNT(*) > 0 FROM vendor_subscription 
     *      WHERE tenant_id = ? AND vendor_id = ?
     * 
     * @param tenantId The tenant/organization ID
     * @param vendor The vendor entity
     * @return true if exists, false otherwise
     * 
     * Use case: Prevent duplicate subscription creation
     */
    boolean existsByTenantIdAndVendor(Integer tenantId, Vendor vendor);
}
