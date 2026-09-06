package com.hotel.app.mapper;

import com.hotel.app.dtos.CompleteReservationRequestDTO;
import com.hotel.app.dtos.CreateReservationRequestDTO;
import org.springframework.stereotype.Component;

@Component
public class RequestMapper {

    public CreateReservationRequestDTO toCreateReservationRequestDTO(CompleteReservationRequestDTO request) {

        return new CreateReservationRequestDTO(
                request.reservationName(),
                request.startDate(),
                request.endDate(),
                null
        );
    }
}
