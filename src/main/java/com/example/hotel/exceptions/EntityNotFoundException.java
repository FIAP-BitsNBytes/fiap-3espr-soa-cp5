package com.example.hotel.exceptions;

import org.springframework.http.HttpStatus;

public class EntityNotFoundException extends DomainException {
    public EntityNotFoundException(String entity, String id) {
        super("ENTITY_NOT_FOUND", HttpStatus.NOT_FOUND, entity + " nao encontrado(a): " + id);
    }
}
