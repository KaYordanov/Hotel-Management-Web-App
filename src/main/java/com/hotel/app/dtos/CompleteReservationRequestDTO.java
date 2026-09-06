package com.hotel.app.dtos;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import com.hotel.app.enums.ReservationStatus;
import jakarta.validation.constraints.NotNull;
import org.springframework.context.annotation.Description;

public record CompleteReservationRequestDTO(
        @NotNull(message = "Reservation name is required")
        String reservationName,
        @NotNull(message = "Start date is required")
        @JsonPropertyDescription("The check-in date must be strictly in YYYY-MM-DD format (for example - 2026-08-15). Do not use words like 'tomorrow' or 'August 15' or similar")
        String startDate,
        @NotNull(message = "End date is required")
        @JsonPropertyDescription("The check-out date must be strictly in YYYY-MM-DD format (for example - 2026-08-15). Do not use words like 'tomorrow' or 'August 15' or similar")
        String endDate,
        Long roomId
){}
