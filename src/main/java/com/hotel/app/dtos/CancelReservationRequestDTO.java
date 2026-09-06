package com.hotel.app.dtos;

import jakarta.validation.constraints.NotNull;

public record CancelReservationRequestDTO(
        @NotNull(message = "Reservation name is required")
        String reservationName
) {
}
