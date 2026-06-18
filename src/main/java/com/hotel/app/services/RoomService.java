package com.hotel.app.services;

import com.hotel.app.entities.Room;
import com.hotel.app.enums.ReservationStatus;
import com.hotel.app.repositories.RoomRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class RoomService {
    private final RoomRepository repository;

    public RoomService(RoomRepository repository) {
        this.repository = repository;
    }

    public List<Room> getAvailableRooms(LocalDate startDate, LocalDate endDate) {
        List<ReservationStatus> statuses = List.of(
                ReservationStatus.ACTIVE,
                ReservationStatus.CHECKED_IN);

        return repository.findAvailableRoomsForDates(startDate, endDate, statuses);
    }

}
