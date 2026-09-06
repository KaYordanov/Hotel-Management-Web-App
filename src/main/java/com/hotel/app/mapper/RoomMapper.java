package com.hotel.app.mapper;

import com.hotel.app.dtos.RoomDTO;
import com.hotel.app.entities.Room;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class RoomMapper {
    public RoomDTO toDTO (Room room) {
        return new RoomDTO(
                room.getRoomNumber(),
                room.getRoomType().getPricePerNight(),
                room.getRoomType().getCapacity(),
                room.getRoomType().getRoomCategory(),
                room.getRoomType().getDescription()
        );
    }

    public List<RoomDTO> toDTOList(List<Room> rooms) {
        return rooms.stream()
                .map(this::toDTO)
                .toList();
    }
}
