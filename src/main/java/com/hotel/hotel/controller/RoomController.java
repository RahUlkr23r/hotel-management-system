package com.hotel.hotel.controller;

import java.math.BigDecimal;
import java.sql.Blob;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.hotel.hotel.model.BookedRoom;
import com.hotel.hotel.model.Room;
import com.hotel.hotel.response.BookingResponse;
import com.hotel.hotel.response.RoomResponse;
import com.hotel.hotel.service.BookingService;
import com.hotel.hotel.service.RoomService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@CrossOrigin(origins ="http://localhost:5173")
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Slf4j
public class RoomController {

    private final RoomService roomService;
    private final BookingService bookedRoomService;

  @PostMapping("/new")
public ResponseEntity<RoomResponse> addRoom(
        @RequestParam("photo") MultipartFile photo,
        @RequestParam("roomType") String roomType,
        @RequestParam("roomPrice") BigDecimal roomPrice,
        @RequestParam("roomDescription") String roomDescription) {

    try {
        if (photo == null || photo.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(new RoomResponse(-1L, "Photo is required", BigDecimal.ZERO, false, null, null, roomDescription));
        }

        Room savedRoom = roomService.addNewRoom(photo, roomType, roomPrice, roomDescription);

        // ✅ Use getRoomResponse so response is always consistent
        return ResponseEntity.ok(getRoomResponse(savedRoom));

    } catch (Exception e) {
        log.error("Error occurred while adding room", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new RoomResponse(-1L, "Internal Server Error", BigDecimal.ZERO, false, null, null, roomDescription));
    }
}


    @GetMapping("/types")
    public ResponseEntity<List<String>> getRoomTypes() {
        try {
            log.info("Received request to get room types.");
            return ResponseEntity.ok(roomService.getAllRoomTypes());
        } catch (Exception e) {
            log.error("Failed to fetch room types", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ArrayList<>());
        }
    }

    @GetMapping("/rooms")
    public ResponseEntity<?> getAllRoom() {
        try {
            List<Room> rooms = roomService.getAllRoom();
            List<RoomResponse> roomResponses = new ArrayList<>();

            for (Room room : rooms) {
                try {
                    RoomResponse roomResponse = getRoomResponse(room);
                    roomResponses.add(roomResponse);
                } catch (Exception ex) {
                    log.warn("Skipping room with ID {} due to error: {}", room.getId(), ex.getMessage());
                }
            }

            return ResponseEntity.ok(roomResponses);

        } catch (Exception e) {
            log.error("Error fetching room list", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to fetch rooms: " + e.getMessage());
        }
    }

    private RoomResponse getRoomResponse(Room room) {
        List<BookedRoom> bookings;
        try {
            bookings = getAllBookingsByRoomId(room.getId());
        } catch (Exception e) {
            log.error("Failed to get bookings for room ID: {}", room.getId(), e);
            bookings = new ArrayList<>();
        }

        List<BookingResponse> bookingInfo = bookings.stream()
                .map(booking -> new BookingResponse(
                        booking.getBookingId(),
                        booking.getCheckInDate(),
                        booking.getCheckOutDate(),
                        booking.getBookingConfirmationCode()))
                .toList();

        byte[] photoBytes = null;
        try {
            Blob photoBlob = room.getPhoto();
            if (photoBlob != null) {
                photoBytes = photoBlob.getBytes(1, (int) photoBlob.length());
            }
        } catch (SQLException e) {
            log.error("Failed to extract photo for room ID: {}", room.getId(), e);
        }

        RoomResponse roomResponse = new RoomResponse();
        roomResponse.setId(room.getId());
        roomResponse.setRoomType(room.getRoomType());
        roomResponse.setRoomPrice(room.getRoomPrice());
        roomResponse.setRoomDescription(room.getRoomDescription());
        roomResponse.setPhoto(photoBytes != null ? Base64.getEncoder().encodeToString(photoBytes) : null);
        roomResponse.setBookings(bookingInfo);
        roomResponse.setBooked(!bookings.isEmpty());

        return roomResponse;
    }

    private List<BookedRoom> getAllBookingsByRoomId(Long roomId) {
        return bookedRoomService.getAllBookingsByRoomId(roomId);
    }
    @DeleteMapping("/delete/{roomId}")
    public ResponseEntity<Void> deleteRoom(@PathVariable Long roomId) {
        roomService.deleteRoom(roomId);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

@PutMapping("/update/{roomId}")
public ResponseEntity<RoomResponse> updateRoom(
        @PathVariable Long roomId,
        @RequestParam(required = false) String roomType,
        @RequestParam(required = false) String roomPrice,
        @RequestParam(required = false) String roomDescription,
        @RequestParam(required = false) MultipartFile photo) {
    try {
        // Convert MultipartFile to byte[]
        byte[] photoBytes = null;
        if (photo != null && !photo.isEmpty()) {
            photoBytes = photo.getBytes();
        } else {
            photoBytes = roomService.getRoomPhotoByRoomId(roomId);
        }

        // ✅ Corrected parameter order
        Room updatedRoom = roomService.updateRoom(roomId, roomType, roomPrice, roomDescription, photoBytes);

        RoomResponse roomResponse = getRoomResponse(updatedRoom);
        return ResponseEntity.ok(roomResponse);

    } catch (Exception e) {
        log.error("Error updating room with id: {}", roomId, e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
    }
}
 @GetMapping("/similar/{roomType}")
    public List<Room> getSimilarRooms(@PathVariable String roomType) {
        return roomService.getSimilarRooms(roomType);
    }

  @GetMapping("/room/{id}")
public ResponseEntity<RoomResponse> getRoomById(@PathVariable Long id) {
    try {
        Room room = roomService.getRoomById(id);
        RoomResponse roomResponse = getRoomResponse(room);
        return ResponseEntity.ok(roomResponse);
    } catch (Exception e) {
        log.error("Error fetching room with id: {}", id, e);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }
}

}
