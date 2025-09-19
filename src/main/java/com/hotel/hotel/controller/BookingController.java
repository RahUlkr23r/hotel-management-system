package com.hotel.hotel.controller;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.hotel.hotel.exception.InvalidBookingRequestException;
import com.hotel.hotel.exception.ResourceNotFoundException;
import com.hotel.hotel.model.BookedRoom;
import com.hotel.hotel.model.Room;
import com.hotel.hotel.response.BookingResponse;
import com.hotel.hotel.response.PaymentResponse;
import com.hotel.hotel.response.RoomResponse;
import com.hotel.hotel.service.BookingService;
import com.hotel.hotel.service.PaymentService;
import com.hotel.hotel.service.RoomService;

@RestController
@RequestMapping("/api/booking")
public class BookingController {

    private final BookingService bookingService;
    private final RoomService roomService;
    private final PaymentService paymentService;

    public BookingController(BookingService bookingService, RoomService roomService, PaymentService paymentService) {
        this.bookingService = bookingService;
        this.roomService = roomService;
        this.paymentService = paymentService;
    }

    // ✅ Get all bookings
    @GetMapping("/all-bookings")
    public ResponseEntity<List<BookingResponse>> getAllBookings() {
        List<BookedRoom> bookings = bookingService.getAllBookings();
        List<BookingResponse> bookingResponses = new ArrayList<>();
        for (BookedRoom booking : bookings) {
            bookingResponses.add(getBookingResponse(booking));
        }
        return ResponseEntity.ok(bookingResponses);
    }

    // ✅ Get booking by confirmation code
    @GetMapping("/{confirmationCode}")
    public ResponseEntity<?> getBookingByConfirmationCode(@PathVariable String confirmationCode) {
        try {
            BookedRoom booking = bookingService.findByBookingConfirmationCode(confirmationCode);
            return ResponseEntity.ok(getBookingResponse(booking));
        } catch (ResourceNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
        }
    }

    // ✅ Get all bookings for a specific room
    @GetMapping("/room/{roomId}")
    public ResponseEntity<List<BookingResponse>> getAllBookingsByRoomId(@PathVariable Long roomId) {
        List<BookedRoom> bookings = bookingService.getAllBookingsByRoomId(roomId);
        List<BookingResponse> bookingResponses = new ArrayList<>();
        for (BookedRoom booking : bookings) {
            bookingResponses.add(getBookingResponse(booking));
        }
        return ResponseEntity.ok(bookingResponses);
    }

    /**
     * ✅ STEP 1: Initiate Razorpay payment
     */
    @PostMapping("/initiate-payment/{roomId}")
    public ResponseEntity<?> initiatePayment(@PathVariable Long roomId, @RequestBody BookedRoom bookingRequest) {
        try {
            PaymentResponse paymentResponse = bookingService.initiatePayment(roomId, bookingRequest);
            return ResponseEntity.ok(paymentResponse);
        } catch (InvalidBookingRequestException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Payment initiation failed: " + e.getMessage());
        }
    }

    /**
     * ✅ STEP 2: Confirm booking after successful Razorpay payment
     */
    @PostMapping("/confirm-payment")
    public ResponseEntity<?> confirmPayment(
            @RequestParam String razorpayOrderId,
            @RequestParam String razorpayPaymentId,
            @RequestParam String razorpaySignature) {

        try {
            String message = paymentService.capturePayment(razorpayOrderId, razorpayPaymentId, razorpaySignature);
            return ResponseEntity.ok(message);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Booking confirmation failed: " + e.getMessage());
        }
    }

    // ✅ Check availability
    @GetMapping("/check-availability")
    public ResponseEntity<Boolean> checkAvailability(
            @RequestParam Long roomId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkIn,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOut) {

        boolean available = bookingService.isRoomAvailable(roomId, checkIn, checkOut);
        return ResponseEntity.ok(available);
    }

    // ✅ Cancel booking
    @DeleteMapping("/cancel/{bookingId}")
    public ResponseEntity<?> cancelBooking(@PathVariable Long bookingId) {
        try {
            bookingService.cancelBooking(bookingId);
            return ResponseEntity.ok("Booking cancelled successfully.");
        } catch (ResourceNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
        }
    }

    // ✅ Helper: Convert BookedRoom → BookingResponse
    private BookingResponse getBookingResponse(BookedRoom booking) {
        Room theRoom = roomService.getRoomById(booking.getRoom().getId());
        if (theRoom == null) {
            throw new ResourceNotFoundException("Room not found");
        }

        RoomResponse roomResponse = new RoomResponse(
                theRoom.getId(),
                theRoom.getRoomType(),
                theRoom.getRoomPrice(),
                theRoom.isBooked(),
                theRoom.getRoomDescription(),
                null,
                null
        );

        return BookingResponse.builder()
                .id(booking.getBookingId())
                .checkInDate(booking.getCheckInDate())
                .checkOutDate(booking.getCheckOutDate())
                .guestFullName(booking.getGuestFullName())
                .guestEmail(booking.getGuestEmail())
                .numOfAdults(booking.getNumOfAdults())
                .numOfChildren(booking.getNumOfChildren())
                .totalNumOfGuest(booking.getTotalNumOfGuests())
                .bookingConfirmationCode(booking.getBookingConfirmationCode())
                .room(roomResponse)
                .build();
    }
}
