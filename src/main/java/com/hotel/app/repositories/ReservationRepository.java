package com.hotel.app.repositories;

import com.hotel.app.entities.Reservation;
import com.hotel.app.enums.ReservationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    Page<Reservation> findByStartDateAndStatusOrderByStartDateAsc(LocalDate startDate, ReservationStatus status, Pageable pageable);
    Page<Reservation> findByEndDateAndStatusOrderByEndDateAsc(LocalDate currentDate, ReservationStatus status, Pageable pageable);
    Page<Reservation> findByStatusOrderByStartDateAsc(ReservationStatus status, Pageable pageable);
    Page<Reservation> findByStatusOrderByEndDateAsc(ReservationStatus status, Pageable pageable);
    Page<Reservation> findByStatusOrderByModifiedAt(ReservationStatus status, Pageable pageable);
    Optional<Reservation> findByReservationName(String reservationName);
}
