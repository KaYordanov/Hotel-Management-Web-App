package com.hotel.app.mapper;

import com.hotel.app.dtos.CreateReservationRequestDTO;
import com.hotel.app.entities.Reservation;
import com.hotel.app.enums.ReservationStatus;
import org.springframework.stereotype.Component;
import java.time.LocalDate;
import static com.hotel.app.enums.ReservationStatus.ACTIVE;

@Component
public class ReservationMapper {
    public Reservation toEntity(CreateReservationRequestDTO dto) {
        if (dto == null) {
            return null;
        }

        Reservation reservation = new Reservation();

        reservation.setReservationName(dto.reservationName());
        reservation.setStartDate(parseDate(dto.startDate()));
        reservation.setEndDate(parseDate(dto.endDate()));

        String currentStatus = dto.status();
        if (currentStatus == null || currentStatus.trim().isEmpty()) {
            reservation.setStatus(ACTIVE);
        } else {
            reservation.setStatus(ReservationStatus.valueOf(currentStatus));
        }

        return reservation;
    }

    private LocalDate parseDate(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            return null;
        }

        try {
            return LocalDate.parse(dateStr);
        } catch (Exception e) {
            System.out.println("Invalid date format: " + dateStr + ". Expected format is YYYY-MM-DD.");
            return null;
        }
    }
}
