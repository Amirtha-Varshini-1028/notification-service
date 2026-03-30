package com.example.notification_service.service;

import com.example.notification_service.dto.RecipientRequestDTO;
import com.example.notification_service.entity.Recipient;
import com.example.notification_service.exception.ResourceNotFoundException;
import com.example.notification_service.exception.DuplicateResourceException;
import com.example.notification_service.repository.RecipientRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * RECIPIENT Service Implementation
 * 
 * Purpose: Implements business logic for Recipient operations
 */
@Service
@Transactional
public class RecipientServiceImpl implements RecipientService {
    
    private static final String RECIPIENT_NOT_FOUND = "Recipient not found";
    
    private final RecipientRepository recipientRepository;
    
    public RecipientServiceImpl(RecipientRepository recipientRepository) {
        this.recipientRepository = recipientRepository;
    }
    
    /**
     * Create a new recipient
     */
    @Override
    public Recipient createRecipient(RecipientRequestDTO dto) {

        // Duplicate email check (only if email provided)
        if (dto.getEmail() != null && !dto.getEmail().trim().isEmpty() &&
                recipientRepository.existsByTenantIdAndEmail(dto.getTenantId().intValue(), dto.getEmail())) {
            throw new DuplicateResourceException(
                    "Recipient with email '" + dto.getEmail() + "' already exists");
        }

        Recipient r = new Recipient();
        r.setTenantId(dto.getTenantId().intValue());
        r.setName(dto.getName());
        r.setEmail(dto.getEmail());
        r.setPhone(dto.getPhone());

        return recipientRepository.save(r);
    }
    
    /**
     * Update an existing recipient
     */
    @Override
    public Recipient updateRecipient(Integer recipientId, RecipientRequestDTO dto) {

        Recipient existing = recipientRepository.findById(recipientId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(RECIPIENT_NOT_FOUND));

        // Name update
        if (dto.getName() != null && !dto.getName().trim().isEmpty()) {
            existing.setName(dto.getName());
        }

        // Email update with duplicate check
        if (dto.getEmail() != null && !dto.getEmail().trim().isEmpty()) {

            recipientRepository.findByTenantIdAndEmail(
                    existing.getTenantId(), dto.getEmail())
                    .ifPresent(r -> {
                        if (!r.getRecipientId().equals(recipientId)) {
                            throw new DuplicateResourceException(
                                    "Email already used by another recipient");
                        }
                    });

            existing.setEmail(dto.getEmail());
        }

        // Phone update
        if (dto.getPhone() != null && !dto.getPhone().trim().isEmpty()) {
            existing.setPhone(dto.getPhone());
        }

        return recipientRepository.save(existing);
    }
    
    /**
     * Get recipient by ID
     */
    @Override
    @Transactional(readOnly = true)
    public Recipient getRecipientById(Integer recipientId) {

        return recipientRepository.findById(recipientId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(RECIPIENT_NOT_FOUND));
    }
    
    /**
     * Get all recipients for a tenant
     */
    @Override
    @Transactional(readOnly = true)
    public List<Recipient> getRecipientsByTenantId(Integer tenantId) {

        return recipientRepository.findByTenantId(tenantId);
    }
    
    /**
     * Find recipient by email within a tenant
     */
    @Override
    @Transactional(readOnly = true)
    public Recipient getRecipientByEmail(Integer tenantId, String email) {

        return recipientRepository.findByTenantIdAndEmail(tenantId, email)
                .orElseThrow(() ->
                        new ResourceNotFoundException(RECIPIENT_NOT_FOUND));
    }
    
    /**
     * Search recipients by name
     */
    @Override
    @Transactional(readOnly = true)
    public List<Recipient> searchRecipientsByName(Integer tenantId, String name) {

        return recipientRepository
                .findByTenantIdAndNameContainingIgnoreCase(tenantId, name);
    }
    
    /**
     * Delete a recipient
     */
    @Override
    public void deleteRecipient(Integer recipientId) {

        Recipient r = recipientRepository.findById(recipientId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(RECIPIENT_NOT_FOUND));

        recipientRepository.delete(r);
    }
}