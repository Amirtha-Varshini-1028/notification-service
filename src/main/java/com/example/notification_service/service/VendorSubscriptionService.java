package com.example.notification_service.service;

import com.example.notification_service.dto.VendorSubscriptionRequestDTO;
import com.example.notification_service.entity.Vendor;
import com.example.notification_service.entity.VendorSubscription;
import com.example.notification_service.exception.ResourceNotFoundException;
import com.example.notification_service.repository.VendorRepository;
import com.example.notification_service.repository.VendorSubscriptionRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VendorSubscriptionService {

    private static final String VENDOR_NOT_FOUND = "Vendor not found";
    private static final String SUBSCRIPTION_NOT_FOUND = "Subscription not found";
    
    private final VendorSubscriptionRepository subscriptionRepository;
    private final VendorRepository vendorRepository;
    
    public VendorSubscriptionService(
            VendorSubscriptionRepository subscriptionRepository,
            VendorRepository vendorRepository) {
        this.subscriptionRepository = subscriptionRepository;
        this.vendorRepository = vendorRepository;
    }

    // CREATE
    public VendorSubscription createSubscription(VendorSubscriptionRequestDTO dto) {

        Vendor vendor = vendorRepository.findById(dto.getVendorId().intValue())
                .orElseThrow(() -> new ResourceNotFoundException(VENDOR_NOT_FOUND));

        VendorSubscription sub = new VendorSubscription();
        sub.setVendor(vendor);
        sub.setTenantId(dto.getTenantId().intValue());
        sub.setPlanName(dto.getPlanName());
        sub.setStatus(VendorSubscription.SubscriptionStatus.valueOf(dto.getStatus().toUpperCase()));

        return subscriptionRepository.save(sub);
    }

    // GET ALL
    public List<VendorSubscription> getAllSubscriptions() {
        return subscriptionRepository.findAll();
    }

    // GET BY ID
    public VendorSubscription getById(Integer id) {
        return subscriptionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(SUBSCRIPTION_NOT_FOUND));
    }

    // UPDATE
    public VendorSubscription updateSubscription(Integer id, VendorSubscriptionRequestDTO dto) {

        VendorSubscription existing = subscriptionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(SUBSCRIPTION_NOT_FOUND));

        Vendor vendor = vendorRepository.findById(dto.getVendorId().intValue())
                .orElseThrow(() -> new ResourceNotFoundException(VENDOR_NOT_FOUND));

        existing.setVendor(vendor);
        existing.setTenantId(dto.getTenantId().intValue());
        existing.setPlanName(dto.getPlanName());
        existing.setStatus(VendorSubscription.SubscriptionStatus.valueOf(dto.getStatus().toUpperCase()));

        return subscriptionRepository.save(existing);
    }

    // DELETE
    public void deleteSubscription(Integer id) {

        VendorSubscription sub = subscriptionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(SUBSCRIPTION_NOT_FOUND));

        subscriptionRepository.delete(sub);
    }
}