package com.example.notification_service.controller;

import com.example.notification_service.dto.VendorSubscriptionRequestDTO;
import com.example.notification_service.entity.VendorSubscription;
import com.example.notification_service.service.VendorSubscriptionService;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vendor-subscriptions")
@CrossOrigin(origins = "*")
public class VendorSubscriptionController {

    @Autowired
    private VendorSubscriptionService subscriptionService;

    // CREATE subscription ✅ DTO
    @PostMapping
    public ResponseEntity<?> createSubscription(
            @Valid @RequestBody VendorSubscriptionRequestDTO dto) {

        VendorSubscription saved = subscriptionService.createSubscription(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // GET all subscriptions
    @GetMapping
    public ResponseEntity<?> getAllSubscriptions() {

        List<VendorSubscription> list = subscriptionService.getAllSubscriptions();
        return ResponseEntity.ok(list);
    }

    // GET subscription by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Integer id) {

        VendorSubscription sub = subscriptionService.getById(id);
        return ResponseEntity.ok(sub);
    }

    // UPDATE subscription ✅ DTO
    @PutMapping("/{id}")
    public ResponseEntity<?> updateSubscription(
            @PathVariable Integer id,
            @Valid @RequestBody VendorSubscriptionRequestDTO dto) {

        VendorSubscription updated = subscriptionService.updateSubscription(id, dto);
        return ResponseEntity.ok(updated);
    }

    // DELETE subscription
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteSubscription(@PathVariable Integer id) {

        subscriptionService.deleteSubscription(id);
        return ResponseEntity.noContent().build();
    }
}