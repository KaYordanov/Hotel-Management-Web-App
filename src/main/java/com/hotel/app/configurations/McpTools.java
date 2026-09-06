package com.hotel.app.configurations;

import com.hotel.app.dtos.*;
import com.hotel.app.entities.Reservation;
import com.hotel.app.entities.Room;
import com.hotel.app.exceptions.NoAvailableRoomsException;
import com.hotel.app.exceptions.RoomNotFoundException;
import com.hotel.app.mapper.RequestMapper;
import com.hotel.app.mapper.RoomMapper;
import com.hotel.app.services.ReservationService;
import com.hotel.app.services.RoomService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Description;

import java.util.List;
import java.util.function.Function;

@Configuration
public class McpTools {
    private final RoomService roomService;
    private final ReservationService reservationService;
    private final RequestMapper requestMapper;
    private final RoomMapper roomMapper;

    public McpTools(RoomService roomService, ReservationService reservationService, RequestMapper requestMapper, RoomMapper roomMapper) {
        this.roomService = roomService;
        this.reservationService = reservationService;
        this.requestMapper = requestMapper;
        this.roomMapper = roomMapper;
    }

    @Bean
    @Description("Check for available hotel rooms for a given check-in and check-out dates. And return a list of available rooms with their details (if there are available) to returns as information to the caller.")
    public Function<RoomAvailabilityRequestDTO, List<RoomDTO>> getAvailableRooms() {

        return request -> {
            try {
                List<Room> availableRooms = roomService.getAvailableRooms(request.checkInDate(), request.checkOutDate());

                return roomMapper.toDTOList(availableRooms);
            } catch (NoAvailableRoomsException e) {
                System.err.println("Error fetching available rooms: " + e.getMessage());
                return List.of();
            }
        };
    }

    @Bean
    @Description("Cancel or terminate an existing hotel reservation using the guest's reservation name.")
    public Function<CancelReservationRequestDTO, String> deleteReservation(){
        return request -> {
            try {
                reservationService.deleteReservation(request.reservationName());
                return "Reservation cancelled successfully for guest: " + request.reservationName();
            } catch (EntityNotFoundException e) {
                System.err.println("Error cancelling reservation: " + e.getMessage());
                return "Failed to cancel reservation with name: " + request.reservationName() + ". Ask the guest to try again.";
            }
        };
    }

    @Bean
    @Description("Create new reservation for a guest with the provided details.")
    public Function<CompleteReservationRequestDTO, String> createReservation(){

        return request -> {
            CreateReservationRequestDTO createReservationRequest = requestMapper.toCreateReservationRequestDTO(request);

            try {
                Reservation res = reservationService.createReservation(createReservationRequest, "Ai", request.roomId());

                return "Reservation for: " + request.reservationName() + " with room number: " + res.getRoom().getRoomNumber() + " created successfully for dates: " + res.getStartDate() + " to " + res.getEndDate() + ".";

            } catch (RoomNotFoundException e){
                return "The chosen room does not exist or was just booked. Start the procedure of creating a reservation from the beginning by explaining tho the guest that the room cannot be chosen and list the guest the remaining alternatives to that room if there are any.";
            } catch (EntityNotFoundException e){
                return "Failed to create the reservation because the guest with the provided details does not exist. Ask the guest to provide their details again.";
            } catch (Exception e){
                return "System error: Failed to create the reservation due to a database error. " +
                        "Apologize to the guest. DO NOT ask them to repeat their details, as you already know them. " +
                        "Just ask them if they want you to try submitting the exact same reservation again.";
            }
        };
    }
}
