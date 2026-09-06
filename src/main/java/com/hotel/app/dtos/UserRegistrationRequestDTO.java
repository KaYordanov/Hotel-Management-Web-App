package com.hotel.app.dtos;

import com.hotel.app.enums.Role;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record UserRegistrationRequestDTO(
        @NotNull(message = "Username is required")
        String username,
        @NotNull(message = "First name is required")
        String firstName,
        @NotNull(message = "Last name is required")
        String lastName,
        @NotNull(message = "Email is required")
        String email,
        @NotNull(message = "Password is required")
        String password,
        @NotNull(message = "Salary is required")
        BigDecimal salary,
        @NotNull(message = "Role is required")
        Role role
) {
}
