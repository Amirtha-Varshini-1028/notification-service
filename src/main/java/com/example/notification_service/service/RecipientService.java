package com.example.notification_service.service;

import com.example.notification_service.dto.RecipientRequestDTO;
import com.example.notification_service.entity.Recipient;

import java.util.List;

/**
 * RECIPIENT Service Interface
 * 
 * Purpose: Business logic for managing notification recipients
 */
public interface RecipientService {
    
    /**
     * Create a new recipient
     * 
     * @param dto The recipient request DTO
     * @return The saved recipient with generated ID
     */
    Recipient createRecipient(RecipientRequestDTO dto);
    
    /**
     * Update an existing recipient
     * 
     * @param recipientId The ID of the recipient to update
     * @param dto The updated data
     * @return The updated recipient
     */
    Recipient updateRecipient(Integer recipientId, RecipientRequestDTO dto);
    
    /**
     * Get recipient by ID
     * 
     * @param recipientId The recipient ID
     * @return The recipient
     */
    Recipient getRecipientById(Integer recipientId);
    
    /**
     * Get all recipients for a tenant
     * 
     * @param tenantId The tenant/organization ID
     * @return List of recipients for that tenant
     */
    List<Recipient> getRecipientsByTenantId(Integer tenantId);
    
    /**
     * Find recipient by email within a tenant
     * 
     * @param tenantId The tenant ID
     * @param email The recipient's email
     * @return The recipient
     */
    Recipient getRecipientByEmail(Integer tenantId, String email);
    
    /**
     * Search recipients by name
     * 
     * @param tenantId The tenant ID
     * @param name Search term (partial match)
     * @return List of matching recipients
     */
    List<Recipient> searchRecipientsByName(Integer tenantId, String name);
    
    /**
     * Delete a recipient
     * 
     * @param recipientId The recipient ID to delete
     */
    void deleteRecipient(Integer recipientId);
}