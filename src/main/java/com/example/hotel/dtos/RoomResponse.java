package com.example.hotel.dtos;

import com.example.hotel.models.RoomStatus;
import com.example.hotel.models.RoomType;

import java.math.BigDecimal;

public record RoomResponse(
        String id,
        Integer number,
        RoomType type,
        Integer capacity,
        BigDecimal pricePerNight,
        RoomStatus status
) {
}
