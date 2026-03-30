package com.example.notification_service.service;

import com.example.notification_service.dto.VendorRequestDTO;
import com.example.notification_service.entity.Vendor;
import com.example.notification_service.exception.ResourceNotFoundException;
import com.example.notification_service.repository.VendorRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VendorService {

    private static final String VENDOR_NOT_FOUND = "Vendor not found";
    
    private final VendorRepository vendorRepository;
    
    public VendorService(VendorRepository vendorRepository) {
        this.vendorRepository = vendorRepository;
    }

    // CREATE
    public Vendor createVendor(VendorRequestDTO dto) {

        Vendor v = new Vendor();
        v.setName(dto.getName());
        v.setChannel(Vendor.ChannelType.valueOf(dto.getChannel().toUpperCase()));
        v.setStatus(Vendor.VendorStatus.valueOf(dto.getStatus().toUpperCase()));

        return vendorRepository.save(v);
    }

    // GET ALL
    public List<Vendor> getAllVendors() {
        return vendorRepository.findAll();
    }

    // GET BY ID
    public Vendor getVendorById(Integer id) {
        return vendorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(VENDOR_NOT_FOUND));
    }

    // UPDATE
    public Vendor updateVendor(Integer id, VendorRequestDTO dto) {

        Vendor vendor = vendorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(VENDOR_NOT_FOUND));

        vendor.setName(dto.getName());
        vendor.setChannel(Vendor.ChannelType.valueOf(dto.getChannel().toUpperCase()));
        vendor.setStatus(Vendor.VendorStatus.valueOf(dto.getStatus().toUpperCase()));

        return vendorRepository.save(vendor);
    }

    // DELETE
    public void deleteVendor(Integer id) {

        Vendor vendor = vendorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(VENDOR_NOT_FOUND));

        vendorRepository.delete(vendor);
    }
}