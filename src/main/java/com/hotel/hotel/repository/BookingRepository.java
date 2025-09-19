package com.hotel.hotel.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;


import com.hotel.hotel.model.BookedRoom;

public interface BookingRepository extends JpaRepository<BookedRoom, Long> {

    // Find all bookings for a specific room
    List<BookedRoom> findByRoomId(Long roomId);

    // Find a booking by its confirmation code
    Optional<BookedRoom> findByBookingConfirmationCode(String confirmationCode);



    List<BookedRoom> findByActiveTrueAndCheckOutDabooteBefore(LocalDate date);
}


