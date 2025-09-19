package com.hotel.hotel.response;

import java.math.BigDecimal;
import java.util.Base64;
import java.util.List;

import com.hotel.hotel.model.Room;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoomResponse {

    private Long id;
    private String roomType;
    private BigDecimal roomPrice;
    private boolean isBooked;
    private String photo; // Base64 string
    private List<BookingResponse> bookings;
    private String roomDescription;

    public static RoomResponse fromEntity(Room room, byte[] photoBytes, List<BookingResponse> bookingResponses) {
        return RoomResponse.builder()
                .id(room.getId())
                .roomType(room.getRoomType())
                .roomPrice(room.getRoomPrice())
                .isBooked(room.isBooked())
                .photo(photoBytes != null ? Base64.getEncoder().encodeToString(photoBytes) : null)
                // 🚨 bookingResponses must also use the updated BookingResponse (without bookingId)
                .bookings(bookingResponses)
                .roomDescription(room.getRoomDescription())
                .build();
    }
}
