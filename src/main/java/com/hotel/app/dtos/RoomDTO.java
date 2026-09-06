package com.hotel.app.dtos;

import com.hotel.app.enums.RoomCategory;

import java.math.BigDecimal;

public record RoomDTO(
        String roomNumber,
        BigDecimal pricePerNight,
        Integer capacity,
        RoomCategory roomCategory,
        String description
) {
}
