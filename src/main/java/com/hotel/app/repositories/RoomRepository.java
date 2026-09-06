package com.hotel.app.repositories;

import com.hotel.app.entities.Room;
import com.hotel.app.enums.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {
    @Query("SELECT r " +
            "FROM Room r " +
            "WHERE r.id NOT IN (SELECT res.room.id " +
                                "FROM Reservation res " +
                                "WHERE res.status IN (:statuses) " +
                                "AND (res.startDate < :endDate " +
                                "AND res.endDate > :startDate))"
    )
    List<Room> findAvailableRoomsForDates(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("statuses") List<ReservationStatus> statuses);

    @Query("SELECT r " +
            "FROM Room r " +
            "WHERE r.id = :id " +
            "AND NOT EXISTS (SELECT 1 " +
                            "FROM Reservation res " +
                            "WHERE res.room.id = :id " +
                            "AND res.status IN (:statuses) " +
                            "AND (res.startDate < :endDate " +
                            "AND res.endDate > :startDate))"
    )
    Optional<Room> findAvailableRoomForDates(
            @Param("id") Long roomId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("statuses") List<ReservationStatus> statuses);
}
