package com.example.notification_service.controller;

import com.example.notification_service.dto.VendorRequestDTO;
import com.example.notification_service.entity.Vendor;
import com.example.notification_service.service.VendorService;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vendors")
@CrossOrigin(origins = "*")
public class VendorController {

    @Autowired
    private VendorService vendorService;

    // CREATE Vendor ✅ DTO
    @PostMapping
    public ResponseEntity<?> createVendor(
            @Valid @RequestBody VendorRequestDTO dto) {

        Vendor savedVendor = vendorService.createVendor(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedVendor);
    }

    // GET all Vendors
    @GetMapping
    public ResponseEntity<?> getAllVendors() {

        List<Vendor> vendors = vendorService.getAllVendors();
        return ResponseEntity.ok(vendors);
    }

    // GET Vendor by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getVendorById(@PathVariable Integer id) {

        Vendor vendor = vendorService.getVendorById(id);
        return ResponseEntity.ok(vendor);
    }

    // UPDATE Vendor ✅ DTO
    @PutMapping("/{id}")
    public ResponseEntity<?> updateVendor(
            @PathVariable Integer id,
            @Valid @RequestBody VendorRequestDTO dto) {

        Vendor updatedVendor = vendorService.updateVendor(id, dto);
        return ResponseEntity.ok(updatedVendor);
    }

    // DELETE Vendor (added 🔥)
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteVendor(@PathVariable Integer id) {

        vendorService.deleteVendor(id);
        return ResponseEntity.noContent().build();
    }
}