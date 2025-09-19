package com.hotel.hotel.service;

import java.time.LocalDate;
import java.util.List;
import com.hotel.hotel.model.BookedRoom;
import com.hotel.hotel.response.PaymentResponse;

public interface BookingService {
    
    List<BookedRoom> getAllBookingsByRoomId(Long roomId);

    BookedRoom findByBookingConfirmationCode(String confirmationCode);

    List<BookedRoom> getAllBookings();

    void cancelBooking(Long bookingId);

    // Step 1: Create Razorpay order before booking
    PaymentResponse initiatePayment(Long roomId, BookedRoom bookingRequest);

    // Step 2: Save booking after payment success
    String confirmBooking(Long roomId, BookedRoom bookingRequest, String razorpayPaymentId);

    boolean isRoomAvailable(Long roomId, LocalDate checkIn, LocalDate checkOut);
}
