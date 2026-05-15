package com.example.hotel.dtos;

import java.time.LocalDateTime;

public record GuestResponse(
        String id,
        String fullName,
        String document,
        String email,
        String phone,
        LocalDateTime createdAt
) {
}
