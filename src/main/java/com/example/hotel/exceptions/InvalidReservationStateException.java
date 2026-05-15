package com.example.hotel.exceptions;

import org.springframework.http.HttpStatus;

public class InvalidReservationStateException extends DomainException {
    public InvalidReservationStateException(String message) {
        super("INVALID_RESERVATION_STATE", HttpStatus.CONFLICT, message);
    }
}
