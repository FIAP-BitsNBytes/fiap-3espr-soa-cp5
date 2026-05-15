package com.example.hotel.services;

import com.example.hotel.dtos.GuestRequest;
import com.example.hotel.dtos.GuestResponse;
import com.example.hotel.exceptions.DuplicateResourceException;
import com.example.hotel.exceptions.EntityNotFoundException;
import com.example.hotel.models.Guest;
import com.example.hotel.repositories.GuestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class GuestService {

    private final GuestRepository guestRepository;

    public GuestService(GuestRepository guestRepository) {
        this.guestRepository = guestRepository;
    }

    @Transactional
    public GuestResponse create(GuestRequest request) {
        ensureUniqueDocumentAndEmail(request.document(), request.email(), null);
        Guest guest = new Guest(request.fullName(), request.document(), request.email(), request.phone());
        return toResponse(guestRepository.save(guest));
    }

    @Transactional(readOnly = true)
    public List<GuestResponse> findAll() {
        return guestRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public GuestResponse findById(String id) {
        return toResponse(findEntity(id));
    }

    @Transactional
    public GuestResponse update(String id, GuestRequest request) {
        Guest guest = findEntity(id);
        ensureUniqueDocumentAndEmail(request.document(), request.email(), id);

        guest.setFullName(request.fullName());
        guest.setDocument(request.document());
        guest.setEmail(request.email());
        guest.setPhone(request.phone());

        return toResponse(guestRepository.save(guest));
    }

    @Transactional
    public void delete(String id) {
        Guest guest = findEntity(id);
        guestRepository.delete(guest);
    }

    private Guest findEntity(String id) {
        return guestRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Hospede", id));
    }

    private void ensureUniqueDocumentAndEmail(String document, String email, String currentId) {
        boolean duplicatedDocument = currentId == null
                ? guestRepository.existsByDocument(document)
                : guestRepository.existsByDocumentAndIdNot(document, currentId);
        if (duplicatedDocument) {
            throw new DuplicateResourceException("Ja existe um hospede com o documento informado.");
        }

        boolean duplicatedEmail = currentId == null
                ? guestRepository.existsByEmail(email)
                : guestRepository.existsByEmailAndIdNot(email, currentId);
        if (duplicatedEmail) {
            throw new DuplicateResourceException("Ja existe um hospede com o e-mail informado.");
        }
    }

    private GuestResponse toResponse(Guest guest) {
        return new GuestResponse(
                guest.getId(),
                guest.getFullName(),
                guest.getDocument(),
                guest.getEmail(),
                guest.getPhone(),
                guest.getCreatedAt()
        );
    }
}
