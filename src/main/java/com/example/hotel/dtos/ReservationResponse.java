package com.example.hotel.dtos;

import com.example.hotel.models.ReservationStatus;
import com.example.hotel.models.RoomType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record ReservationResponse(
        String id,
        String guestId,
        String guestName,
        String roomId,
        Integer roomNumber,
        RoomType roomType,
        LocalDate checkinExpected,
        LocalDate checkoutExpected,
        LocalDateTime checkinAt,
        LocalDateTime checkoutAt,
        ReservationStatus status,
        BigDecimal estimatedAmount,
        BigDecimal finalAmount,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
