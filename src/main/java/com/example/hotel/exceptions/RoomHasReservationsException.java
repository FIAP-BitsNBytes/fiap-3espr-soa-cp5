package com.example.hotel.exceptions;

import org.springframework.http.HttpStatus;

public class RoomHasReservationsException extends DomainException {
    public RoomHasReservationsException(Integer roomNumber) {
        super("ROOM_HAS_RESERVATIONS", HttpStatus.CONFLICT,
                "O quarto " + roomNumber + " possui reservas e nao pode ser excluido fisicamente.");
    }
}
