// package com.hotel.hotel.controller;

// import com.hotel.hotel.model.BookedRoom;
// import com.hotel.hotel.response.PaymentResponse;
// import com.hotel.hotel.service.BookingService;
// import com.hotel.hotel.service.PaymentService;
// import org.springframework.http.ResponseEntity;
// import org.springframework.web.bind.annotation.*;

// import java.util.HashMap;
// import java.util.Map;

// @CrossOrigin(origins = "http://localhost:5173")
// @RestController
// @RequestMapping("/api/payment") // ✅ dedicated path for payments
// public class PaymentController {

//     private final PaymentService paymentService;
//     private final BookingService bookingService;

//     // ✅ Public Razorpay Key (safe to expose)
//     private final String razorpayKey = "rzp_test_RAt1cAkD0OhCeg";

//     public PaymentController(PaymentService paymentService, BookingService bookingService) {
//         this.paymentService = paymentService;
//         this.bookingService = bookingService;
//     }

//     /**
//      * ✅ STEP 1: Create Razorpay Order + Temp Booking
//      */
//     @PostMapping("/create-order/{roomId}")
//     public ResponseEntity<?> createOrder(@PathVariable Long roomId, @RequestBody BookedRoom bookingRequest) {
//         try {
//             // Save booking with PENDING_PAYMENT + Razorpay order
//             PaymentResponse response = bookingService.initiatePayment(roomId, bookingRequest);

//             Map<String, Object> responseData = new HashMap<>();
//             responseData.put("bookingId", response.getBookingId());
//             responseData.put("orderId", response.getOrderId());
//             responseData.put("amount", response.getAmount());
//             responseData.put("currency", response.getCurrency());
//             responseData.put("status", response.getStatus());
//             responseData.put("key", razorpayKey); // Public key for frontend checkout

//             return ResponseEntity.ok(responseData);

//         } catch (Exception e) {
//             Map<String, String> error = new HashMap<>();
//             error.put("message", "Error while creating Razorpay order: " + e.getMessage());
//             return ResponseEntity.status(500).body(error);
//         }
//     }

//     /**
//      * ✅ STEP 2: Capture Razorpay Payment + Confirm Booking
//      */
//     @PostMapping("/capture")
//     public ResponseEntity<?> capturePayment(
//             @RequestParam String orderId,
//             @RequestParam String paymentId,
//             @RequestParam String signature
//     ) {
//         try {
//             // Verify signature + mark payment success + confirm booking
//             String confirmationCode = paymentService.capturePayment(orderId, paymentId, signature);

//             Map<String, Object> response = new HashMap<>();
//             response.put("message", "Payment successful and booking confirmed.");
//             response.put("confirmationCode", confirmationCode);

//             return ResponseEntity.ok(response);

//         } catch (Exception e) {
//             Map<String, String> error = new HashMap<>();
//             error.put("message", "Error while capturing Razorpay payment: " + e.getMessage());
//             return ResponseEntity.internalServerError().body(error);
//         }
//     }
// }
package com.hotel.hotel.controller;

import com.hotel.hotel.model.BookedRoom;
import com.hotel.hotel.response.PaymentResponse;
import com.hotel.hotel.service.BookingService;
import com.hotel.hotel.service.PaymentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/payment") // Dedicated path for payment operations
public class PaymentController {

    private final PaymentService paymentService;
    private final BookingService bookingService;

    // Public Razorpay Key (safe to expose)
    private final String razorpayKey = "rzp_test_RAt1cAkD0OhCeg";

    public PaymentController(PaymentService paymentService, BookingService bookingService) {
        this.paymentService = paymentService;
        this.bookingService = bookingService;
    }

    /**
     * STEP 1: Create Razorpay Order & Temp Booking
     */
    @PostMapping("/create-order/{roomId}")
    public ResponseEntity<?> createOrder(@PathVariable Long roomId, @RequestBody BookedRoom bookingRequest) {
        try {
            // Save booking in PENDING_PAYMENT state + generate Razorpay order
            PaymentResponse paymentResponse = bookingService.initiatePayment(roomId, bookingRequest);

            Map<String, Object> response = new HashMap<>();
            response.put("bookingId", paymentResponse.getBookingId());
            response.put("orderId", paymentResponse.getOrderId());
            response.put("amount", paymentResponse.getAmount());
            response.put("currency", paymentResponse.getCurrency());
            response.put("status", paymentResponse.getStatus());
            response.put("key", razorpayKey); // frontend uses this for Razorpay Checkout

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Error while creating Razorpay order: " + e.getMessage());
            return ResponseEntity.status(500).body(error);
        }
    }

    /**
     * STEP 2: Capture Razorpay Payment & Confirm Booking
     */
    @PostMapping("/capture")
    public ResponseEntity<?> capturePayment(
            @RequestParam String orderId,
            @RequestParam String paymentId,
            @RequestParam String signature
    ) {
        Map<String, Object> response = new HashMap<>();
        try {
            // Verify signature, mark payment SUCCESS, and confirm booking
            String confirmationCode = paymentService.capturePayment(orderId, paymentId, signature);

            response.put("message", "Payment successful and booking confirmed!");
            response.put("confirmationCode", confirmationCode);
            response.put("status", "SUCCESS");

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("message", "Payment verification failed: " + e.getMessage());
            response.put("status", "FAILED");
            return ResponseEntity.status(400).body(response);
        }
    }
}
