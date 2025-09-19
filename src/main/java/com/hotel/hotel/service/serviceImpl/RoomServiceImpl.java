package com.hotel.hotel.service.serviceImpl;

import java.math.BigDecimal;
import java.sql.Blob;
import java.sql.SQLException;
import java.util.List;

import javax.sql.rowset.serial.SerialBlob;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.hotel.hotel.exception.ResourceNotFoundException;
import com.hotel.hotel.model.Room;
import com.hotel.hotel.repository.RoomRepository;
import com.hotel.hotel.service.RoomService;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class RoomServiceImpl implements RoomService {

    private final RoomRepository roomRepository;

    @Override
    public Room addNewRoom(MultipartFile file, String roomType, BigDecimal roomPrice,String roomDescription) throws Exception {
        Room room = new Room();
        room.setRoomType(roomType);
        room.setRoomPrice(roomPrice);
        room.setRoomDescription(roomDescription);

        if (file != null && !file.isEmpty()) {
            room.setPhoto(new SerialBlob(file.getBytes()));
        }

        return roomRepository.save(room);
    }

    @Override
    public List<String> getAllRoomTypes() {
        return roomRepository.findDistinctRoomType();
    }

    @Override
    public List<Room> getAllRoom() {
        return roomRepository.findAll();
    }

    @Override
    public byte[] getRoomPhotoByRoomId(Long roomId) throws SQLException {
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Sorry, room not found"));

        Blob photoBlob = room.getPhoto();
        return (photoBlob != null) ? photoBlob.getBytes(1, (int) photoBlob.length()) : null;
    }

    @Override
    public void deleteRoom(Long roomId) {
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found with id: " + roomId));
        roomRepository.delete(room);
    }

    @Override
    public Room updateRoom(Long roomId, String roomType, String roomPrice, String roomDescription, byte[] photoBytes) {
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found with id: " + roomId));

        if (roomType != null && !roomType.trim().isEmpty()) {
            room.setRoomType(roomType);
        }

        if (roomPrice != null && !roomPrice.trim().isEmpty()) {
            room.setRoomPrice(new BigDecimal(roomPrice));
        }
        if(roomDescription != null && !roomDescription.trim().isEmpty()) {
            room.setRoomDescription(roomDescription);
        }   

        if (photoBytes != null && photoBytes.length > 0) {
            try {
                room.setPhoto(new SerialBlob(photoBytes));
            } catch (SQLException e) {
                throw new RuntimeException("Failed to create Blob from photoBytes", e);
            }
        }

        return roomRepository.save(room);
    }

    @Override
    public Room getRoomById(Long roomId) {
        // NOTE: We should not return a Room with Blob directly in JSON
        return roomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found with id: " + roomId));
    }

    @Override
    public List<Room> getSimilarRooms(String roomType) {
        return roomRepository.findByRoomType(roomType);

 
    }
    
}
