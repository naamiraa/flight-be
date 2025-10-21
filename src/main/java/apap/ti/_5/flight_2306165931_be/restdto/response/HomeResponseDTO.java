package apap.ti._5.flight_2306165931_be.restdto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HomeResponseDTO {
    
    private Long activeFlightsToday;
    private Long bookingsToday;
    private Long totalAirlines;
    private String lastUpdated;
}