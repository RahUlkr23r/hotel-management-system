package com.hotel.hotel.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import com.hotel.hotel.model.Room;

public interface RoomRepository extends JpaRepository<Room, Long> {
    List<Room> findByRoomType(String roomType);
    @Query("SELECT DISTINCT r.roomType FROM Room r")
    List<String> findDistinctRoomType();
}
