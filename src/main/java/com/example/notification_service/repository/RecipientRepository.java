package com.example.notification_service.repository;

import com.example.notification_service.entity.Recipient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * RECIPIENT Repository
 * 
 * Purpose: Data Access Layer for Recipient entity
 * 
 * Handles queries for finding recipients by:
 * - Email address
 * - Phone number
 * - Tenant ID (for multi-tenancy)
 */
@Repository
public interface RecipientRepository extends JpaRepository<Recipient, Integer> {
    
    /**
     * Find a recipient by email address within a specific tenant
     * 
     * SQL: SELECT * FROM recipient WHERE tenant_id = ? AND email = ?
     * 
     * @param tenantId The tenant/organization ID
     * @param email The recipient's email
     * @return Optional containing the Recipient if found
     * 
     * Why tenant_id?
     * - Multi-tenant isolation: Each company has its own users
     * - Same email might exist in different tenants
     */
    Optional<Recipient> findByTenantIdAndEmail(Integer tenantId, String email);
    
    /**
     * Find a recipient by phone number within a specific tenant
     * 
     * SQL: SELECT * FROM recipient WHERE tenant_id = ? AND phone = ?
     * 
     * @param tenantId The tenant/organization ID
     * @param phone The recipient's phone number
     * @return Optional containing the Recipient if found
     */
    Optional<Recipient> findByTenantIdAndPhone(Integer tenantId, String phone);
    
    /**
     * Get all recipients for a specific tenant
     * 
     * SQL: SELECT * FROM recipient WHERE tenant_id = ?
     * 
     * @param tenantId The tenant/organization ID
     * @return List of all recipients for that tenant
     * 
     * Use case: Admin panel showing all users of a company
     */
    List<Recipient> findByTenantId(Integer tenantId);
    
    /**
     * Search recipients by name (case-insensitive partial match)
     * 
     * SQL: SELECT * FROM recipient WHERE tenant_id = ? AND name LIKE %?%
     * 
     * @param tenantId The tenant/organization ID
     * @param name Part of the recipient's name
     * @return List of matching recipients
     * 
     * Use case: Search functionality in admin panel
     * Example: searchByName(1, "john") finds "John Doe", "Johnny Smith", etc.
     */
    List<Recipient> findByTenantIdAndNameContainingIgnoreCase(Integer tenantId, String name);
    
    /**
     * Check if a recipient exists with the given email in a tenant
     * 
     * SQL: SELECT COUNT(*) > 0 FROM recipient WHERE tenant_id = ? AND email = ?
     * 
     * @param tenantId The tenant/organization ID
     * @param email The email to check
     * @return true if exists, false otherwise
     * 
     * Use case: Prevent duplicate recipient creation
     */
    boolean existsByTenantIdAndEmail(Integer tenantId, String email);
}
