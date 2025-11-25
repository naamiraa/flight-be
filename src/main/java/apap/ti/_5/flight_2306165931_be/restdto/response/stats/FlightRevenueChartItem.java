package apap.ti._5.flight_2306165931_be.restdto.response.stats;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FlightRevenueChartItem {
    private String flightId;
    private BigDecimal totalRevenue;
    private String airlineName;
    private String originAirportCode;
    private String destinationAirportCode;
    private int totalBookings;
}
