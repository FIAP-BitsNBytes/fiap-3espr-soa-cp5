package com.example.hotel.services;

import com.example.hotel.dtos.RoomRequest;
import com.example.hotel.dtos.RoomResponse;
import com.example.hotel.exceptions.DuplicateResourceException;
import com.example.hotel.exceptions.EntityNotFoundException;
import com.example.hotel.models.Room;
import com.example.hotel.models.RoomStatus;
import com.example.hotel.repositories.RoomRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RoomService {

    private final RoomRepository roomRepository;

    public RoomService(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    @Transactional
    public RoomResponse create(RoomRequest request) {
        ensureUniqueNumber(request.number(), null);
        Room room = new Room(request.number(), request.type(), request.capacity(), request.pricePerNight(), request.status());
        return toResponse(roomRepository.save(room));
    }

    @Transactional(readOnly = true)
    public List<RoomResponse> findAll(RoomStatus status) {
        List<Room> rooms = status == null ? roomRepository.findAll() : roomRepository.findByStatus(status);
        return rooms.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public RoomResponse findById(String id) {
        return toResponse(findEntity(id));
    }

    @Transactional
    public RoomResponse update(String id, RoomRequest request) {
        Room room = findEntity(id);
        ensureUniqueNumber(request.number(), id);

        room.setNumber(request.number());
        room.setType(request.type());
        room.setCapacity(request.capacity());
        room.setPricePerNight(request.pricePerNight());
        room.setStatus(request.status());

        return toResponse(roomRepository.save(room));
    }

    @Transactional
    public void deactivate(String id) {
        Room room = findEntity(id);
        room.deactivate();
        roomRepository.save(room);
    }

    Room findEntity(String id) {
        return roomRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Quarto", id));
    }

    private void ensureUniqueNumber(Integer number, String currentId) {
        boolean duplicated = currentId == null
                ? roomRepository.existsByNumber(number)
                : roomRepository.existsByNumberAndIdNot(number, currentId);
        if (duplicated) {
            throw new DuplicateResourceException("Ja existe um quarto com o numero informado.");
        }
    }

    private RoomResponse toResponse(Room room) {
        return new RoomResponse(
                room.getId(),
                room.getNumber(),
                room.getType(),
                room.getCapacity(),
                room.getPricePerNight(),
                room.getStatus()
        );
    }
}
