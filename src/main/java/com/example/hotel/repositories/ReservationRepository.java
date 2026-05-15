package com.example.hotel.repositories;

import com.example.hotel.models.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;

public interface ReservationRepository extends JpaRepository<Reservation, String> {

    @Query("""
        select count(r) > 0
        from Reservation r
        where r.room.id = :roomId
          and r.status <> com.example.hotel.models.ReservationStatus.CANCELED
          and :checkinExpected < r.checkoutExpected
          and r.checkinExpected < :checkoutExpected
        """)
    boolean existsOverlappingReservation(
            @Param("roomId") String roomId,
            @Param("checkinExpected") LocalDate checkinExpected,
            @Param("checkoutExpected") LocalDate checkoutExpected
    );

    @Query("""
        select count(r) > 0
        from Reservation r
        where r.room.id = :roomId
          and r.id <> :reservationId
          and r.status <> com.example.hotel.models.ReservationStatus.CANCELED
          and :checkinExpected < r.checkoutExpected
          and r.checkinExpected < :checkoutExpected
        """)
    boolean existsOverlappingReservationExcluding(
            @Param("reservationId") String reservationId,
            @Param("roomId") String roomId,
            @Param("checkinExpected") LocalDate checkinExpected,
            @Param("checkoutExpected") LocalDate checkoutExpected
    );

    boolean existsByRoomId(String roomId);

    boolean existsByGuestId(String guestId);
}
