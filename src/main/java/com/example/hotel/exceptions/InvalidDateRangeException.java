package com.example.hotel.exceptions;

import org.springframework.http.HttpStatus;

public class InvalidDateRangeException extends DomainException {
    public InvalidDateRangeException() {
        super("INVALID_DATE_RANGE", HttpStatus.BAD_REQUEST,
                "A data de check-out deve ser posterior a data de check-in.");
    }
}
