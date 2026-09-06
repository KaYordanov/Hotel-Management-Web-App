package com.hotel.app.dtos;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record RoomAvailabilityRequestDTO(
        @NotNull(message = "Check-in date is required")
        LocalDate checkInDate,
        @NotNull(message = "Check-out date is required")
        LocalDate checkOutDate) {
}
