package com.hotel.hotel.model;

import java.math.BigDecimal;
import java.sql.Blob;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.RandomStringUtils;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Room {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String roomType;

    @Column(nullable = false, length = 1000)  // ✅ allow longer room description
    private String roomDescription;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal roomPrice;

    // ✅ Will only be set true after payment success
    private boolean isBooked = false;

    @OneToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL, mappedBy = "room")
    private List<BookedRoom> bookings = new ArrayList<>();

    @Lob
    @Column(columnDefinition = "LONGBLOB")  // ✅ ensures large images can be stored
    private Blob photo;

    // ✅ Helper method to add a booking
    public void addBooking(BookedRoom booking) {
        if (bookings == null) {
            bookings = new ArrayList<>();
        }
        bookings.add(booking);
        booking.setRoom(this);

        // Generate a random booking confirmation code
        String bookingCode = RandomStringUtils.randomNumeric(8);
        booking.setBookingConfirmationCode(bookingCode);

        // ❌ Don't set isBooked = true here
        // Room should be marked as booked only after payment succeeds
    }

    // ✅ Mark room as booked after payment
    public void confirmBooking() {
        this.isBooked = true;
    }
}
