package com.example.hotel.exceptions;

import org.springframework.http.HttpStatus;

public class CapacityExceededException extends DomainException {
    public CapacityExceededException(Integer guestCount, Integer capacity) {
        super("CAPACITY_EXCEEDED", HttpStatus.BAD_REQUEST,
                "A quantidade de hospedes informada (" + guestCount + ") excede a capacidade do quarto (" + capacity + ").");
    }
}
