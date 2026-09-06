package com.hotel.app.controller;

import com.hotel.app.dtos.GuestDTO;
import com.hotel.app.dtos.CreateReservationRequestDTO;
import com.hotel.app.entities.Guest;
import com.hotel.app.entities.Reservation;

import com.hotel.app.services.ReservationService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@Controller
@RequestMapping("/api/reservations")
public class ReservationController {
    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @GetMapping("/get")
    @PreAuthorize("hasAnyRole('ROLE_MANAGER', 'ROLE_RECEPTIONIST')")
    public String getReservationsPage(
            @RequestParam(defaultValue = "arriving") String filter,
            @RequestParam(defaultValue = "0") int page,
            @RequestHeader(value = "X-Requested-With", required = false) String requestedWith,
            Model model
    ) {

        int pageSize = 15;
        Pageable pageable = PageRequest.of(page, pageSize);

        Page<Reservation> reservationPage = reservationService.getFilteredReservations(filter, pageable);

        model.addAttribute("reservations", reservationPage.getContent());
        model.addAttribute("hasNextPage", reservationPage.hasNext());

        if("XMLHttpRequest".equals(requestedWith)){
            return "reservations :: reservationRows";
        }

        model.addAttribute("currentFilter", filter);
        return "reservations";
    }


    @GetMapping("/get/{id}")
    @PreAuthorize("hasAnyRole('ROLE_MANAGER', 'ROLE_RECEPTIONIST')")
    public String getReservation(@PathVariable Long id, Model model) {
        Reservation existingReservation = reservationService.getReservationById(id);

        model.addAttribute("reservation", existingReservation);
        model.addAttribute("newGuest", new Guest());

        return "reservation";
    }


    @PostMapping("/update/{id}")
    @PreAuthorize("hasAnyRole('ROLE_MANAGER', 'ROLE_RECEPTIONIST')")
    public String editReservation(@PathVariable Long id, @ModelAttribute Reservation reservation) {
        reservationService.updateReservation(id, reservation);

        return "redirect:/api/reservations/get/" + id;
    }

    @PostMapping("/room/{id}")
    @PreAuthorize("hasAnyRole('ROLE_MANAGER', 'ROLE_RECEPTIONIST')")
    public String editReservationRoom(@PathVariable Long id, @RequestParam Long newRoomId) {
        reservationService.assignOrChangeRoom(id, newRoomId);

        return "redirect:/api/reservations/get/" + id;
    }

    @PostMapping("/{reservationId}/add-guest")
    @PreAuthorize("hasAnyRole('ROLE_MANAGER', 'ROLE_RECEPTIONIST')")
    public String addGuestToReservation(@PathVariable("reservationId") Long reservationId, @ModelAttribute GuestDTO guestDTO) {
        reservationService.addGuestToReservation(reservationId, guestDTO);

        return "redirect:/api/reservations/get/" + reservationId;
    }

    @PostMapping("/{reservationId}/remove-guest/{guestId}")
    @PreAuthorize("hasAnyRole('ROLE_MANAGER', 'ROLE_RECEPTIONIST')")
    public String removeGuestFromReservation(@PathVariable("reservationId") Long reservationId, @PathVariable("guestId") Long guestId) {
        reservationService.removeGuestFromReservation(reservationId, guestId);

        return "redirect:/api/reservations/get/" + reservationId;
    }

    @PostMapping("/create")
    @PreAuthorize("hasAnyRole('ROLE_MANAGER', 'ROLE_RECEPTIONIST')")
    public String createReservation(@ModelAttribute CreateReservationRequestDTO reservation,
                                    @RequestParam(value = "room") Long roomId,
                                    Principal principal ) {

        Reservation newReservation = reservationService.createReservation(reservation, principal.getName(), roomId);

        /*
        if (roomId != null) {
            reservationService.assignOrChangeRoom(newReservation.getId(), roomId);
        }

         */

        return "redirect:/api/reservations/get";
    }

    @GetMapping("/create")
    @PreAuthorize("hasAnyRole('ROLE_MANAGER', 'ROLE_RECEPTIONIST')")
    public String showCreateReservationForm(Model model) {
        model.addAttribute("reservation", new Reservation());

        return "reservation";
    }

    @PostMapping("/delete/{id}")
    @PreAuthorize("hasAnyRole('ROLE_MANAGER', 'ROLE_RECEPTIONIST')")
    public String deleteReservation(@PathVariable Long id) {
        reservationService.deleteReservation(id);

        return "redirect:/api/reservations/get";
    }
}
