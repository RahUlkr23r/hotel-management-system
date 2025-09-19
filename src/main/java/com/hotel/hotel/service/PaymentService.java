package com.hotel.hotel.service;

import com.hotel.hotel.model.BookedRoom;
import com.hotel.hotel.model.Payment;
import com.hotel.hotel.repository.BookingRepository;
import com.hotel.hotel.repository.PaymentRepository;
import com.hotel.hotel.response.PaymentRequest;
import com.hotel.hotel.response.PaymentResponse;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.Utils;
import org.json.JSONObject;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;

    private final String razorpayKey = "rzp_test_RAt1cAkD0OhCeg";
    private final String razorpaySecret = "nsPESgBYcPvjWqXX5dyEEzlc";

    public PaymentService(PaymentRepository paymentRepository, BookingRepository bookingRepository) {
        this.paymentRepository = paymentRepository;
        this.bookingRepository = bookingRepository;
    }

    /**
     * Create Razorpay order and save Payment entity in DB
     */
    public PaymentResponse createOrder(PaymentRequest request) throws Exception {
        RazorpayClient client = new RazorpayClient(razorpayKey, razorpaySecret);

        JSONObject options = new JSONObject();
        options.put("amount", request.getAmount() * 100); // paise
        options.put("currency", request.getCurrency());
        options.put("receipt", "txn_" + System.currentTimeMillis());

        Order order = client.orders.create(options);

        // ✅ fetch booking (must exist in PENDING_PAYMENT)
        BookedRoom booking = bookingRepository.findById(request.getBookingId())
                .orElseThrow(() -> new RuntimeException("Booking not found with ID: " + request.getBookingId()));

        // ✅ Save Payment in DB
        Payment payment = Payment.builder()
                .razorpayOrderId(order.get("id"))
                .amount(request.getAmount())
                .currency(request.getCurrency())
                .status("CREATED")
                .createdAt(LocalDateTime.now())
                .booking(booking)
                .build();

        paymentRepository.save(payment);

        return PaymentResponse.builder()
                .orderId(order.get("id"))
                .currency(order.get("currency"))
                .amount(((Number) order.get("amount")).doubleValue() / 100.0) // back to INR
                .status("CREATED")
                .bookingId(booking.getBookingId()) // ✅ return bookingId also
                .build();
    }

    /**
     * Verify Razorpay signature and update Payment + Booking entities
     */
  /**
 * Verify Razorpay signature and update Payment + Booking entities
 */
public String capturePayment(String razorpayOrderId, String razorpayPaymentId, String signature) {
    Payment payment = paymentRepository.findByRazorpayOrderId(razorpayOrderId);
    if (payment == null) {
        throw new RuntimeException("Payment not found with OrderId: " + razorpayOrderId);
    }

    try {
        // ✅ Verify Razorpay signature
        String payload = razorpayOrderId + "|" + razorpayPaymentId;
        boolean isValid = Utils.verifySignature(payload, signature, razorpaySecret);

        if (!isValid) {
            payment.setStatus("FAILED");
            paymentRepository.save(payment);

            // also mark booking as failed
            BookedRoom failedBooking = payment.getBooking();
            failedBooking.setPaymentStatus("FAILED");
            failedBooking.setStatus("PENDING_PAYMENT"); // still pending
            bookingRepository.save(failedBooking);

            throw new RuntimeException("Invalid payment signature!");
        }

        // ✅ Update payment as successful
        payment.setRazorpayPaymentId(razorpayPaymentId);
        payment.setRazorpaySignature(signature);
        payment.setStatus("SUCCESS");
        paymentRepository.save(payment);

        // ✅ Also mark the booking as BOOKED
        BookedRoom booking = payment.getBooking();
        booking.setStatus("BOOKED");
        booking.setPaymentStatus("SUCCESS"); // <--- FIXED
        booking.setRazorpayOrderId(razorpayOrderId);
        booking.setRazorpayPaymentId(razorpayPaymentId);
        booking.setBookingConfirmationCode(booking.getBookingConfirmationCode());
        // DO NOT regenerate confirmation code, keep the original
        bookingRepository.save(booking);

        return "Payment Successful & Booking Confirmed! ConfirmationCode = " 
                + booking.getBookingConfirmationCode();
    } catch (Exception e) {
        throw new RuntimeException("Payment verification failed: " + e.getMessage());
    }
}



}
