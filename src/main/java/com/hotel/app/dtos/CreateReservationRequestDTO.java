package com.hotel.app.dtos;

import jakarta.validation.constraints.NotNull;

public record CreateReservationRequestDTO(
        @NotNull(message = "Reservation name is required")
        String reservationName,
        @NotNull(message = "Start date is required")
        String startDate,

        @NotNull(message = "End date is required")
        String endDate,

        String status
){}
