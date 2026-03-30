package com.example.notification_service.dto;

import jakarta.validation.constraints.NotBlank;

public class NotificationTypeRequestDTO {

    @NotBlank(message = "Type name is required")
    private String typeCode;

    @NotBlank(message = "Description is required")
    private String description;

    // ✅ GETTERS & SETTERS
    public String getTypeCode() {
        return typeCode;
    }

    public void setTypeCode(String typeCode) {
        this.typeCode = typeCode;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}