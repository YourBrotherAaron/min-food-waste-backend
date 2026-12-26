package net.barnowlstudio.food_waste_backend.dto.request;

import jakarta.validation.constraints.NotBlank;

public record ConfirmEmailChangeRequest(
        @NotBlank(message = "Token is required")
        String token
) {}
