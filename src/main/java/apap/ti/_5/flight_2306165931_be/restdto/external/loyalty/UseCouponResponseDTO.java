package apap.ti._5.flight_2306165931_be.restdto.external.loyalty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UseCouponResponseDTO {
    private String couponCode;
    private String couponName;
    private Integer percentOff;
    private Boolean isValid;
    private String message;
}