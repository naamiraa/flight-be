package apap.ti._5.flight_2306165931_be.restdto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SeatResponse {
    private Integer id;       
    
    private String seatCode;
    private Boolean isBooked;
    private Integer classFlightId;
}