package com.hotel.app.controller;

import com.hotel.app.entities.Room;
import com.hotel.app.services.RoomService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/rooms")
public class RoomRestController {
    private final RoomService roomService;

    public RoomRestController(RoomService roomService) {
        this.roomService = roomService;
    }

    @GetMapping("/available-json")
    public ResponseEntity<List<Map<String, Object>>> getAvailableRoomsJson(
                        @RequestParam String startDate,
                        @RequestParam String endDate) {

        LocalDate start = LocalDate.parse(startDate);
        LocalDate end = LocalDate.parse(endDate);

        List<Room> availableRooms = roomService.getAvailableRooms(start, end);

        List<Map<String, Object>> responseList = availableRooms.stream().map(room ->
                Map.<String, Object>of(
                        "id", room.getId(),
                        "roomNumber", room.getRoomNumber(),
                        "type", room.getRoomType().getRoomCategory(),
                        "price", room.getRoomType().getPricePerNight()
                )
        ).collect(Collectors.toList());

        return ResponseEntity.ok(responseList);
    }
}
