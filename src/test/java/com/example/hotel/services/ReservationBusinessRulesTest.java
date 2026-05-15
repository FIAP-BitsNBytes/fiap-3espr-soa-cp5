package com.example.hotel.services;

import com.example.hotel.dtos.ReservationRequest;
import com.example.hotel.dtos.ReservationResponse;
import com.example.hotel.dtos.RoomResponse;
import com.example.hotel.exceptions.CapacityExceededException;
import com.example.hotel.exceptions.CheckInWindowException;
import com.example.hotel.exceptions.InvalidDateRangeException;
import com.example.hotel.exceptions.InvalidReservationStateException;
import com.example.hotel.exceptions.RoomUnavailableException;
import com.example.hotel.models.ReservationStatus;
import com.example.hotel.models.RoomStatus;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@Transactional
class ReservationBusinessRulesTest {

    private static final String ANA_ID = "11111111-1111-1111-1111-111111111111";
    private static final String ROOM_101_ID = "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa";
    private static final String ROOM_201_ID = "bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb";
    private static final String SEED_RESERVATION_ID = "99999999-9999-9999-9999-999999999999";

    private final ReservationService reservationService;
    private final RoomService roomService;

    @Autowired
    ReservationBusinessRulesTest(ReservationService reservationService, RoomService roomService) {
        this.reservationService = reservationService;
        this.roomService = roomService;
    }

    @Test
    void shouldRejectInvalidDateRange() {
        ReservationRequest request = new ReservationRequest(
                ANA_ID,
                ROOM_201_ID,
                LocalDate.parse("2025-12-10"),
                LocalDate.parse("2025-12-10"),
                1
        );

        assertThrows(InvalidDateRangeException.class, () -> reservationService.create(request));
    }

    @Test
    void shouldRejectOverlappingReservationForSameRoom() {
        ReservationRequest request = new ReservationRequest(
                ANA_ID,
                ROOM_101_ID,
                LocalDate.parse("2025-11-06"),
                LocalDate.parse("2025-11-08"),
                1
        );

        assertThrows(RoomUnavailableException.class, () -> reservationService.create(request));
    }

    @Test
    void shouldRejectGuestCountAboveRoomCapacity() {
        ReservationRequest request = new ReservationRequest(
                ANA_ID,
                ROOM_201_ID,
                LocalDate.parse("2025-12-01"),
                LocalDate.parse("2025-12-03"),
                4
        );

        assertThrows(CapacityExceededException.class, () -> reservationService.create(request));
    }

    @Test
    void shouldRejectCheckoutBeforeCheckin() {
        assertThrows(InvalidReservationStateException.class,
                () -> reservationService.checkOut(SEED_RESERVATION_ID));
    }

    @Test
    void shouldUpdateCreatedReservationRecalculatingEstimatedAmount() {
        ReservationResponse updated = reservationService.update(SEED_RESERVATION_ID, new ReservationRequest(
                ANA_ID,
                ROOM_201_ID,
                LocalDate.parse("2025-12-01"),
                LocalDate.parse("2025-12-04"),
                2
        ));

        assertThat(updated.roomNumber()).isEqualTo(201);
        assertThat(updated.checkinExpected()).isEqualTo(LocalDate.parse("2025-12-01"));
        assertThat(updated.checkoutExpected()).isEqualTo(LocalDate.parse("2025-12-04"));
        assertThat(updated.estimatedAmount()).isEqualByComparingTo(new BigDecimal("1140.00"));
    }

    @Test
    void shouldRejectUpdateAfterCheckin() {
        reservationService.checkIn(SEED_RESERVATION_ID);

        ReservationRequest request = new ReservationRequest(
                ANA_ID,
                ROOM_201_ID,
                LocalDate.parse("2025-12-01"),
                LocalDate.parse("2025-12-04"),
                2
        );

        assertThrows(InvalidReservationStateException.class,
                () -> reservationService.update(SEED_RESERVATION_ID, request));
    }

    @Test
    void shouldRejectCheckinOutsideExpectedDate() {
        ReservationResponse reservation = reservationService.create(new ReservationRequest(
                ANA_ID,
                ROOM_201_ID,
                LocalDate.parse("2025-11-06"),
                LocalDate.parse("2025-11-07"),
                1
        ));

        assertThrows(CheckInWindowException.class, () -> reservationService.checkIn(reservation.id()));
    }

    @Test
    void shouldCheckInAndCheckOutCalculatingFinalAmount() {
        ReservationResponse checkedIn = reservationService.checkIn(SEED_RESERVATION_ID);
        assertThat(checkedIn.status()).isEqualTo(ReservationStatus.CHECKED_IN);

        ReservationResponse checkedOut = reservationService.checkOut(SEED_RESERVATION_ID);

        assertThat(checkedOut.status()).isEqualTo(ReservationStatus.CHECKED_OUT);
        assertThat(checkedOut.checkoutAt()).isNotNull();
        assertThat(checkedOut.finalAmount()).isEqualByComparingTo(new BigDecimal("250.00"));
    }

    @Test
    void shouldSoftDeleteRoomByMarkingInactive() {
        roomService.deactivate(ROOM_101_ID);

        RoomResponse room = roomService.findById(ROOM_101_ID);
        assertThat(room.status()).isEqualTo(RoomStatus.INATIVO);
    }

    @TestConfiguration
    static class FixedClockConfig {
        @Bean
        @Primary
        Clock fixedClock() {
            return Clock.fixed(Instant.parse("2025-11-05T10:00:00Z"), ZoneId.of("UTC"));
        }
    }
}
