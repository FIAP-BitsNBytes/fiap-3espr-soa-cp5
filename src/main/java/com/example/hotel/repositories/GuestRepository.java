package com.example.hotel.repositories;

import com.example.hotel.models.Guest;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GuestRepository extends JpaRepository<Guest, String> {
    boolean existsByDocument(String document);

    boolean existsByEmail(String email);

    boolean existsByDocumentAndIdNot(String document, String id);

    boolean existsByEmailAndIdNot(String email, String id);
}
