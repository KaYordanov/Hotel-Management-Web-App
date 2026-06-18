package com.hotel.app.services;

import com.hotel.app.dtos.GuestDTO;
import com.hotel.app.entities.Guest;
import com.hotel.app.entities.Reservation;
import com.hotel.app.entities.Room;
import com.hotel.app.enums.ReservationStatus;
import com.hotel.app.mapper.GuestMapper;
import com.hotel.app.repositories.GuestRepository;
import com.hotel.app.repositories.ReservationRepository;
import com.hotel.app.repositories.RoomRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
public class ReservationService {
    private final ReservationRepository reservationRepository;
    private final RoomRepository roomRepository;
    private final GuestRepository guestRepository;
    private final GuestMapper guestMapper;

    public ReservationService(ReservationRepository reservationRepository, RoomRepository roomRepository, GuestRepository guestRepository, GuestMapper guestMapper) {
        this.reservationRepository = reservationRepository;
        this.roomRepository = roomRepository;
        this.guestRepository = guestRepository;
        this.guestMapper = guestMapper;
    }


    public Reservation getReservationById(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId).orElseThrow(() -> new EntityNotFoundException("Reservation not found with id: " + reservationId));

        return reservation;
    }

    public Page<Reservation> getFilteredReservations(String filter, Pageable pageable) {
        switch (filter){
            case "arriving":
                return getArriving(LocalDate.now(), ReservationStatus.ACTIVE, pageable);

            case "leaving":
                return getEnding(LocalDate.now(), ReservationStatus.CHECKED_IN, pageable);

            case "checked_in":
                return getCurrentGuests(ReservationStatus.CHECKED_IN, pageable);

            case "checked_out":
                return getEnded(ReservationStatus.CHECKED_OUT, pageable);

            case "cancelled":
                return getCancelled(ReservationStatus.CANCELLED, pageable);

            default:
                return getArriving(LocalDate.now(), ReservationStatus.ACTIVE, pageable);
        }
    }

    private Page<Reservation> getArriving(LocalDate currentDate, ReservationStatus status, Pageable pageable) {
        return reservationRepository.findByStartDateAndStatusOrderByStartDateAsc(currentDate, status, pageable);
    }

    private Page<Reservation> getEnding(LocalDate currentDate, ReservationStatus status, Pageable pageable) {
        return reservationRepository.findByEndDateAndStatusOrderByEndDateAsc(currentDate, status, pageable);
    }

    private Page<Reservation> getCurrentGuests(ReservationStatus status, Pageable pageable) {
        return reservationRepository.findByStatusOrderByStartDateAsc(status, pageable);
    }

    private Page<Reservation> getEnded(ReservationStatus status, Pageable pageable) {
        return reservationRepository.findByStatusOrderByEndDateAsc(status, pageable);
    }

    private Page<Reservation> getCancelled(ReservationStatus status, Pageable pageable) {
        return reservationRepository.findByStatusOrderByModifiedAt(status, pageable);
    }

    public void updateReservation(Long id, Reservation reservation) {
        Reservation existingReservation = getReservationById(id);

        existingReservation.setReservationName(reservation.getReservationName());
        existingReservation.setStartDate(reservation.getStartDate());
        existingReservation.setEndDate(reservation.getEndDate());
        existingReservation.setStatus(reservation.getStatus());
        existingReservation.setModifiedAt(LocalDateTime.now());

        reservationRepository.save(existingReservation);
    }

    public void assignOrChangeRoom(Long reservationId, Long roomId) {
        Reservation reservation = getReservationById(reservationId);
        Room room = roomRepository.findById(roomId).orElseThrow(() -> new EntityNotFoundException("Room not found with id: " + roomId));

        reservation.setRoom(room);
        reservation.setModifiedAt(LocalDateTime.now());

        reservationRepository.save(reservation);
    }

    public void addGuestToReservation(Long id, GuestDTO guestDTO) {
        Reservation reservation = getReservationById(id);
        Guest newGuest = guestMapper.toEntity(guestDTO);

        newGuest.setReservation(reservation);
        reservation.getGuests().add(newGuest);
        reservation.setModifiedAt(LocalDateTime.now());

        reservationRepository.save(reservation);
    }

    @Transactional
    public void removeGuestFromReservation(Long reservationId, Long guestId) {
        Reservation reservation = getReservationById(reservationId);

        Guest guest = guestRepository.findById(guestId).orElseThrow(() -> new EntityNotFoundException("Guest not found with id: " + guestId));

        reservation.getGuests().remove(guest);
        guest.setReservation(null);

        guestRepository.delete(guest);
    }

    @Transactional
    public void deleteReservation(Long id) {
        Reservation reservation = reservationRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Reservation not found with id: " + id));

        reservationRepository.delete(reservation);
    }
}
