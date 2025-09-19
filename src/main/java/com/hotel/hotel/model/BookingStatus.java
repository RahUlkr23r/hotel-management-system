package com.hotel.hotel.model;

public enum BookingStatus {
     PENDING,   // Order created but not paid
    CONFIRMED, // Payment verified
    CANCELLED,
    CHECKED_IN,    // guest has checked in
    CHECKED_OUT,
     PAYMENT_FAILED   // payment failed
}
    