package apap.ti._5.flight_2306165931_be.restdto.external.loyalty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AddLoyaltyPointsRequestDTO {
    private String customerId;
    private Integer points;
}