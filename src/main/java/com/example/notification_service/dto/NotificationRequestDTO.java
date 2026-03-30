package com.example.notification_service.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
public class NotificationRequestDTO {

    @NotNull
    private Long recipientId;

    @NotBlank
    private String message;

    @NotBlank
    private String type;

    // getters setters
}
