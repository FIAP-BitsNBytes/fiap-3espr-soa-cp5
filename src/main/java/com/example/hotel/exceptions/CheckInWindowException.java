package com.example.hotel.exceptions;

import org.springframework.http.HttpStatus;

public class CheckInWindowException extends DomainException {
    public CheckInWindowException() {
        super("CHECKIN_WINDOW_VIOLATION", HttpStatus.UNPROCESSABLE_ENTITY,
                "O check-in so pode ser realizado no dia previsto para entrada.");
    }
}
