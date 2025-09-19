package com.hotel.hotel.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentResponse {
    private Long bookingId;   // link payment with booking
    private String orderId;
    private String currency;
    private Double amount;
    private String status;
    private String confirmationCode; // booking confirmation code
}
