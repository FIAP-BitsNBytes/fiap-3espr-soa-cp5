package com.example.hotel.services;

import com.example.hotel.dtos.ReservationRequest;
import com.example.hotel.dtos.ReservationResponse;
import com.example.hotel.exceptions.CapacityExceededException;
import com.example.hotel.exceptions.CheckInWindowException;
import com.example.hotel.exceptions.EntityNotFoundException;
import com.example.hotel.exceptions.InvalidDateRangeException;
import com.example.hotel.exceptions.InvalidReservationStateException;
import com.example.hotel.exceptions.RoomUnavailableException;
import com.example.hotel.models.Guest;
import com.example.hotel.models.Reservation;
import com.example.hotel.models.ReservationStatus;
import com.example.hotel.models.Room;
import com.example.hotel.models.RoomStatus;
import com.example.hotel.repositories.GuestRepository;
import com.example.hotel.repositories.ReservationRepository;
import com.example.hotel.repositories.RoomRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final GuestRepository guestRepository;
    private final RoomRepository roomRepository;
    private final Clock clock;

    public ReservationService(ReservationRepository reservationRepository,
                              GuestRepository guestRepository,
                              RoomRepository roomRepository,
                              Clock clock) {
        this.reservationRepository = reservationRepository;
        this.guestRepository = guestRepository;
        this.roomRepository = roomRepository;
        this.clock = clock;
    }

    @Transactional
    public ReservationResponse create(ReservationRequest request) {
        validateDateRange(request.checkinExpected(), request.checkoutExpected());

        Guest guest = guestRepository.findById(request.guestId())
                .orElseThrow(() -> new EntityNotFoundException("Hospede", request.guestId()));
        Room room = roomRepository.findById(request.roomId())
                .orElseThrow(() -> new EntityNotFoundException("Quarto", request.roomId()));

        if (room.getStatus() != RoomStatus.ATIVO) {
            throw new RoomUnavailableException(room.getNumber());
        }
        if (request.guestCount() > room.getCapacity()) {
            throw new CapacityExceededException(request.guestCount(), room.getCapacity());
        }
        if (reservationRepository.existsOverlappingReservation(
                room.getId(), request.checkinExpected(), request.checkoutExpected())) {
            throw new RoomUnavailableException(room.getNumber());
        }

        Reservation reservation = new Reservation(
                guest,
                room,
                request.checkinExpected(),
                request.checkoutExpected(),
                calculateAmount(request.checkinExpected(), request.checkoutExpected(), room.getPricePerNight())
        );

        return toResponse(reservationRepository.save(reservation));
    }

    @Transactional(readOnly = true)
    public List<ReservationResponse> findAll() {
        return reservationRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ReservationResponse findById(String id) {
        return toResponse(findEntity(id));
    }

    @Transactional
    public ReservationResponse update(String id, ReservationRequest request) {
        Reservation reservation = findEntity(id);
        if (reservation.getStatus() != ReservationStatus.CREATED) {
            throw new InvalidReservationStateException("Somente reservas CREATED podem ser atualizadas.");
        }

        validateDateRange(request.checkinExpected(), request.checkoutExpected());

        Guest guest = guestRepository.findById(request.guestId())
                .orElseThrow(() -> new EntityNotFoundException("Hospede", request.guestId()));
        Room room = roomRepository.findById(request.roomId())
                .orElseThrow(() -> new EntityNotFoundException("Quarto", request.roomId()));

        if (room.getStatus() != RoomStatus.ATIVO) {
            throw new RoomUnavailableException(room.getNumber());
        }
        if (request.guestCount() > room.getCapacity()) {
            throw new CapacityExceededException(request.guestCount(), room.getCapacity());
        }
        if (reservationRepository.existsOverlappingReservationExcluding(
                reservation.getId(), room.getId(), request.checkinExpected(), request.checkoutExpected())) {
            throw new RoomUnavailableException(room.getNumber());
        }

        reservation.setGuest(guest);
        reservation.setRoom(room);
        reservation.setCheckinExpected(request.checkinExpected());
        reservation.setCheckoutExpected(request.checkoutExpected());
        reservation.setEstimatedAmount(calculateAmount(
                request.checkinExpected(), request.checkoutExpected(), room.getPricePerNight()));

        return toResponse(reservationRepository.save(reservation));
    }

    @Transactional
    public ReservationResponse checkIn(String id) {
        Reservation reservation = findEntity(id);
        if (reservation.getStatus() != ReservationStatus.CREATED) {
            throw new InvalidReservationStateException("Somente reservas CREATED podem realizar check-in.");
        }

        LocalDate today = LocalDate.now(clock);
        if (!today.equals(reservation.getCheckinExpected())) {
            throw new CheckInWindowException();
        }

        reservation.setStatus(ReservationStatus.CHECKED_IN);
        reservation.setCheckinAt(LocalDateTime.now(clock));
        return toResponse(reservationRepository.save(reservation));
    }

    @Transactional
    public ReservationResponse checkOut(String id) {
        Reservation reservation = findEntity(id);
        if (reservation.getStatus() != ReservationStatus.CHECKED_IN) {
            throw new InvalidReservationStateException("Somente reservas CHECKED_IN podem realizar check-out.");
        }

        LocalDateTime checkoutAt = LocalDateTime.now(clock);
        long nights = Math.max(1, ChronoUnit.DAYS.between(reservation.getCheckinAt().toLocalDate(), checkoutAt.toLocalDate()));
        BigDecimal finalAmount = reservation.getRoom().getPricePerNight().multiply(BigDecimal.valueOf(nights));

        reservation.setCheckoutAt(checkoutAt);
        reservation.setFinalAmount(finalAmount);
        reservation.setStatus(ReservationStatus.CHECKED_OUT);

        return toResponse(reservationRepository.save(reservation));
    }

    @Transactional
    public ReservationResponse cancel(String id) {
        Reservation reservation = findEntity(id);
        if (reservation.getStatus() != ReservationStatus.CREATED) {
            throw new InvalidReservationStateException("Somente reservas CREATED podem ser canceladas.");
        }

        reservation.setStatus(ReservationStatus.CANCELED);
        return toResponse(reservationRepository.save(reservation));
    }

    private Reservation findEntity(String id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Reserva", id));
    }

    private void validateDateRange(LocalDate checkinExpected, LocalDate checkoutExpected) {
        if (!checkoutExpected.isAfter(checkinExpected)) {
            throw new InvalidDateRangeException();
        }
    }

    private BigDecimal calculateAmount(LocalDate checkinExpected, LocalDate checkoutExpected, BigDecimal pricePerNight) {
        long nights = Math.max(1, ChronoUnit.DAYS.between(checkinExpected, checkoutExpected));
        return pricePerNight.multiply(BigDecimal.valueOf(nights));
    }

    private ReservationResponse toResponse(Reservation reservation) {
        return new ReservationResponse(
                reservation.getId(),
                reservation.getGuest().getId(),
                reservation.getGuest().getFullName(),
                reservation.getRoom().getId(),
                reservation.getRoom().getNumber(),
                reservation.getRoom().getType(),
                reservation.getCheckinExpected(),
                reservation.getCheckoutExpected(),
                reservation.getCheckinAt(),
                reservation.getCheckoutAt(),
                reservation.getStatus(),
                reservation.getEstimatedAmount(),
                reservation.getFinalAmount(),
                reservation.getCreatedAt(),
                reservation.getUpdatedAt()
        );
    }
}
