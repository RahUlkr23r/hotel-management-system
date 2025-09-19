package com.hotel.hotel.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.hotel.hotel.model.Room;

public interface RoomService {
    Room addNewRoom(MultipartFile file, String roomType, BigDecimal roomPrice, String roomDescription) throws Exception;
    List<String> getAllRoomTypes();
    List<Room> getAllRoom();
    byte[] getRoomPhotoByRoomId(Long roomId) throws Exception;
    void deleteRoom(Long roomId);
    Room updateRoom(Long roomId, String roomType, String roomPrice, String roomDescription, byte[] photoBytes);
    Room getRoomById(Long id);
    List<Room> getSimilarRooms(String roomType);

}
