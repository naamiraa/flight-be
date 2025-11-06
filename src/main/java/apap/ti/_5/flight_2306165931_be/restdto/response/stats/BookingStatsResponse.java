package apap.ti._5.flight_2306165931_be.restdto.response.stats;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BookingStatsResponse {
    private String period;
    private int totalBookings;
    private BigDecimal totalRevenue;
    private String topPerformingFlight; 
    private List<FlightRevenueChartItem> revenueChartData;
}
