package com.example.hotel.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record GuestRequest(
        @NotBlank @Size(max = 120) String fullName,
        @NotBlank @Size(max = 30) String document,
        @NotBlank @Email @Size(max = 120) String email,
        @Size(max = 30) String phone
) {
}
