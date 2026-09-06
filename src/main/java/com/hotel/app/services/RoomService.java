package com.hotel.app.services;

import com.hotel.app.entities.Room;
import com.hotel.app.enums.ReservationStatus;
import com.hotel.app.exceptions.NoAvailableRoomsException;
import com.hotel.app.exceptions.RoomNotFoundException;
import com.hotel.app.repositories.RoomRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Description;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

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

        List<Room> rooms = repository.findAvailableRoomsForDates(startDate, endDate, statuses);

        if(rooms.isEmpty()) {
            throw new NoAvailableRoomsException("No available rooms found for the given dates.");
        }

        return rooms;
    }

    public Room getById(Long roomId) {
        Room room = repository.findById(roomId)
                .orElseThrow(() -> new RoomNotFoundException("Room not found with id: " + roomId));

        return room;
    }

    public Room checkRoomAvailability(Long roomId, LocalDate startDate, LocalDate endDate) {
        List<ReservationStatus> statuses = List.of(
                ReservationStatus.ACTIVE,
                ReservationStatus.CHECKED_IN);

        Room room = repository.findAvailableRoomForDates(roomId, startDate, endDate, statuses)
                .orElseThrow(() -> new NoAvailableRoomsException("Room with id " + roomId + " is not available for the given dates."));

        return room;
    }
}
