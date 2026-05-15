package com.example.hotel.repositories;

import com.example.hotel.models.Room;
import com.example.hotel.models.RoomStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RoomRepository extends JpaRepository<Room, String> {
    List<Room> findByStatus(RoomStatus status);

    boolean existsByNumber(Integer number);

    boolean existsByNumberAndIdNot(Integer number, String id);
}
