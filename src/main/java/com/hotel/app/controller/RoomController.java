package com.hotel.app.controller;

import com.hotel.app.entities.Room;
import com.hotel.app.services.RoomService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/api/rooms")
public class RoomController {
    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    @GetMapping("/get")
    public String getRoomsPage() {
        // returning all rooms

        return "rooms";
    }

    @GetMapping("/get/{id}")
    public String getRoom(@RequestParam Long id) {
        // returning specific room by id

        return "room";
    }

    @GetMapping("/available")
    public String getAvailableRooms(@RequestParam Long reservationId,
                                    @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
                                    @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
                                    Model model) {
        List<Room> availableRooms = roomService.getAvailableRooms(startDate, endDate);

        // catch 404 not found for availableRooms

        model.addAttribute("rooms", availableRooms);
        model.addAttribute("reservationId", reservationId);

        return "available_rooms";
    }
}
