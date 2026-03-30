package com.example.notification_service.controller;

import com.example.notification_service.dto.RecipientRequestDTO;
import com.example.notification_service.entity.Recipient;
import com.example.notification_service.service.RecipientService;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recipients")
@CrossOrigin(origins = "*")
public class RecipientController {

    @Autowired
    private RecipientService recipientService;

    // ============================================
    // CREATE (POST) ✅ DTO + VALIDATION
    // ============================================
    @PostMapping
    public ResponseEntity<?> createRecipient(
            @Valid @RequestBody RecipientRequestDTO dto) {

        Recipient created = recipientService.createRecipient(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
@GetMapping("/test")
public String test() {
    return "API is working 🚀";
}
    // ============================================
    // READ (GET)
    // ============================================
    @GetMapping("/{id}")
    public ResponseEntity<?> getRecipientById(@PathVariable Integer id) {

        Recipient recipient = recipientService.getRecipientById(id);
        return ResponseEntity.ok(recipient);
    }

    @GetMapping("/tenant/{tenantId}")
    public ResponseEntity<?> getRecipientsByTenant(@PathVariable Integer tenantId) {

        List<Recipient> recipients = recipientService.getRecipientsByTenantId(tenantId);
        return ResponseEntity.ok(recipients);
    }

    @GetMapping("/tenant/{tenantId}/email/{email}")
    public ResponseEntity<?> getRecipientByEmail(
            @PathVariable Integer tenantId,
            @PathVariable String email) {

        Recipient recipient = recipientService.getRecipientByEmail(tenantId, email);
        return ResponseEntity.ok(recipient);
    }

    @GetMapping("/tenant/{tenantId}/search")
    public ResponseEntity<?> searchRecipientsByName(
            @PathVariable Integer tenantId,
            @RequestParam String name) {

        List<Recipient> recipients = recipientService.searchRecipientsByName(tenantId, name);
        return ResponseEntity.ok(recipients);
    }

    // ============================================
    // UPDATE (PUT) ✅ DTO
    // ============================================
    @PutMapping("/{id}")
    public ResponseEntity<?> updateRecipient(
            @PathVariable Integer id,
            @Valid @RequestBody RecipientRequestDTO dto) {

        Recipient updated = recipientService.updateRecipient(id, dto);
        return ResponseEntity.ok(updated);
    }

    // ============================================
    // DELETE
    // ============================================
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteRecipient(@PathVariable Integer id) {

        recipientService.deleteRecipient(id);
        return ResponseEntity.noContent().build();
    }
}