package com.example.hotel.dtos;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record ReservationRequest(
        @NotBlank String guestId,
        @NotBlank String roomId,
        @NotNull LocalDate checkinExpected,
        @NotNull LocalDate checkoutExpected,
        @NotNull @Min(1) Integer guestCount
) {
}
