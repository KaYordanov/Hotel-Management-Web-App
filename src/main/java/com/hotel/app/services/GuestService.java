package com.hotel.app.services;

import com.hotel.app.mapper.GuestMapper;
import com.hotel.app.entities.Guest;
import com.hotel.app.dtos.GuestDTO;
import com.hotel.app.entities.Reservation;
import com.hotel.app.repositories.GuestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GuestService {
    private final GuestMapper guestMapper;
    private final GuestRepository guestRepository;
    private final ReservationService reservationService;

    public GuestService(GuestMapper guestMapper, GuestRepository guestRepository, ReservationService reservationService) {
        this.guestMapper = guestMapper;
        this.guestRepository = guestRepository;
        this.reservationService = reservationService;
    }


    @Transactional
    public void create(Long reservationId, GuestDTO dto) {
        Reservation reservation = reservationService.getReservationById(reservationId);
        Guest guest = guestMapper.toEntity(dto);

        guest.setReservation(reservation);
        guestRepository.save(guest);
    }


}
