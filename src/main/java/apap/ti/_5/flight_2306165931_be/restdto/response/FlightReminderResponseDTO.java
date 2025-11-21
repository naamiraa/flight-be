package apap.ti._5.flight_2306165931_be.restdto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class FlightReminderResponseDTO {
    private String flightNumber;
    private String airline;
    private String origin;
    private String destination;
    private LocalDateTime departureTime;
    private String remainingTime; // Contoh: "2 hours 15 mins"
    private String status;
    private Long totalPaidBookings;
    private Long totalUnpaidBookings;
}