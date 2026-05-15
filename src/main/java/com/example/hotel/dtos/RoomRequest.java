package com.example.hotel.dtos;

import com.example.hotel.models.RoomStatus;
import com.example.hotel.models.RoomType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record RoomRequest(
        @NotNull @Min(1) Integer number,
        @NotNull RoomType type,
        @NotNull @Min(1) Integer capacity,
        @NotNull @DecimalMin(value = "0.00", inclusive = false) BigDecimal pricePerNight,
        @NotNull RoomStatus status
) {
}
