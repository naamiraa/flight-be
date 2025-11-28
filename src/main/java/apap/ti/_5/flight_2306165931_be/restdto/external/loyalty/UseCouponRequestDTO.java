package apap.ti._5.flight_2306165931_be.restdto.external.loyalty; // Sesuaikan package kamu

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UseCouponRequestDTO {
    private String customerId;
    private String couponCode;
}