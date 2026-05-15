package com.example.hotel.exceptions;

import org.springframework.http.HttpStatus;

public class RoomUnavailableException extends DomainException {
    public RoomUnavailableException(Integer roomNumber) {
        super("ROOM_UNAVAILABLE", HttpStatus.CONFLICT,
                "O quarto " + roomNumber + " nao esta disponivel no periodo solicitado.");
    }
}
