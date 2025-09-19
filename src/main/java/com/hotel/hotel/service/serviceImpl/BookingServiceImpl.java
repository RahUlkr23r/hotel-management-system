package com.hotel.hotel.service.serviceImpl;

import java.time.LocalDate;
import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hotel.hotel.exception.InvalidBookingRequestException;
import com.hotel.hotel.exception.ResourceNotFoundException;
import com.hotel.hotel.model.BookedRoom;
import com.hotel.hotel.model.Room;
import com.hotel.hotel.repository.BookingRepository;
import com.hotel.hotel.repository.RoomRepository;
import com.hotel.hotel.response.PaymentRequest;
import com.hotel.hotel.response.PaymentResponse;
import com.hotel.hotel.service.BookingService;
import com.hotel.hotel.service.PaymentService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;
    private final PaymentService paymentService;

    @Override
    public List<BookedRoom> getAllBookingsByRoomId(Long roomId) {
        return bookingRepository.findByRoomId(roomId);
    }

    @Override
    public BookedRoom findByBookingConfirmationCode(String confirmationCode) {
        return bookingRepository.findByBookingConfirmationCode(confirmationCode)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with confirmation code: " + confirmationCode));
    }

    @Override
    public List<BookedRoom> getAllBookings() {
        return bookingRepository.findAll();
    }

    @Override
    @Transactional
    public void cancelBooking(Long bookingId) {
        BookedRoom booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + bookingId));

        booking.setStatus("CANCELLED");
        bookingRepository.save(booking);
    }

    /**
     * ✅ STEP 1: Initiate payment with Razorpay (NO booking saved yet)
     */
 @Override
public PaymentResponse initiatePayment(Long roomId, BookedRoom bookingRequest) {
    Room room = roomRepository.findById(roomId)
            .orElseThrow(() -> new ResourceNotFoundException("Room not found with id: " + roomId));

    if (!isRoomAvailable(roomId, bookingRequest.getCheckInDate(), bookingRequest.getCheckOutDate())) {
        throw new InvalidBookingRequestException("Room is already booked for the selected dates.");
    }

    bookingRequest.setRoom(room);
    bookingRequest.setTotalNumOfGuests(bookingRequest.getNumOfAdults() + bookingRequest.getNumOfChildren());
    bookingRequest.setStatus("PENDING_PAYMENT");

    BookedRoom savedBooking = bookingRepository.save(bookingRequest);

    try {
        PaymentRequest paymentRequest = PaymentRequest.builder()
                .bookingId(savedBooking.getBookingId()) // ✅ real booking ID
                .amount(room.getRoomPrice().doubleValue())
                .currency("INR")
                .build();

        return paymentService.createOrder(paymentRequest);

    } catch (Exception e) {
        throw new RuntimeException("Failed to initiate payment: " + e.getMessage());
    }
}


    /**
     * ✅ STEP 2: Save booking after successful payment
     */
    @Override
    @Transactional
    public String confirmBooking(Long roomId, BookedRoom bookingRequest, String razorpayOrderId) {
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found with id: " + roomId));

        if (!isRoomAvailable(roomId, bookingRequest.getCheckInDate(), bookingRequest.getCheckOutDate())) {
            throw new InvalidBookingRequestException("Room is already booked for the selected dates.");
        }

        // assign booking details
        bookingRequest.setRoom(room);
        bookingRequest.setTotalNumOfGuests(
                bookingRequest.getNumOfAdults() + bookingRequest.getNumOfChildren()
        );
        bookingRequest.setStatus("BOOKED"); // since payment is already successful
        bookingRequest.setBookingConfirmationCode(generateConfirmationCode(bookingRequest));
        bookingRequest.setRazorpayOrderId(razorpayOrderId);

        BookedRoom savedBooking = bookingRepository.save(bookingRequest);

        return savedBooking.getBookingConfirmationCode();
    }

    @Override
public boolean isRoomAvailable(Long roomId, LocalDate checkIn, LocalDate checkOut) {
    LocalDate today = LocalDate.now();
    List<BookedRoom> bookings = bookingRepository.findByRoomId(roomId);

    for (BookedRoom booking : bookings) {
        // Only consider active bookings
        if ("BOOKED".equals(booking.getStatus()) || "PENDING_PAYMENT".equals(booking.getStatus())) {

            // ✅ Ignore past bookings
            if (booking.getCheckOutDate().isBefore(today)) {
                continue;
            }

            LocalDate existingCheckIn = booking.getCheckInDate();
            LocalDate existingCheckOut = booking.getCheckOutDate();

            boolean overlaps = !(checkOut.isEqual(existingCheckIn) || checkOut.isBefore(existingCheckIn) ||
                    checkIn.isEqual(existingCheckOut) || checkIn.isAfter(existingCheckOut));

            if (overlaps) {
                return false;
            }
        }
    }
    return true;
}


    // ✅ Daily job: release rooms after checkout
    @Scheduled(cron = "0 0 0 * * ?")
    @Transactional
    public void updateBookingStatuses() {
        LocalDate today = LocalDate.now();
        List<BookedRoom> bookings = bookingRepository.findAll();

        for (BookedRoom booking : bookings) {
            if (booking.getCheckOutDate().isBefore(today) && "BOOKED".equals(booking.getStatus())) {
                booking.setStatus("CHECKED_OUT");
                bookingRepository.save(booking);

                Room room = booking.getRoom();

                // check if this room still has any active bookings
                boolean stillBooked = room.getBookings().stream()
                        .anyMatch(b -> "BOOKED".equals(b.getStatus()) &&
                                b.getCheckOutDate().isAfter(today));

                if (!stillBooked) {
                    room.setBooked(false); // ✅ make room available again
                    roomRepository.save(room);
                }
            }
        }
    }

    private String generateConfirmationCode(BookedRoom booking) {
        return "CONF-" + booking.getRoom().getId() + "-" + System.currentTimeMillis();
    }
}
