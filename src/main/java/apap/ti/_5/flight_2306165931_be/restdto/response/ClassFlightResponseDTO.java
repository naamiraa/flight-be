package apap.ti._5.flight_2306165931_be.restdto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ClassFlightResponseDTO {
    private Integer id;
    private String classType;
    private Integer seatCapacity;
    private Integer availableSeats;
    private BigDecimal price;
}