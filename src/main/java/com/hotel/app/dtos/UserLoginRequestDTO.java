package com.hotel.app.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UserLoginRequestDTO(
        @NotNull(message = "Username is required")
        String username,
        @NotNull(message = "Password is required")
        String password
) {
}
