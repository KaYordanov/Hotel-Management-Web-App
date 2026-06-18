package com.hotel.app.dtos;

public record ReservationDTO(
        String reservationName,

        String startDate,

        String endDate,

        String status
){}
