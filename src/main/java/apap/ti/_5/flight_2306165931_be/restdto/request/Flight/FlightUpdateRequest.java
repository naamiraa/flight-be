package apap.ti._5.flight_2306165931_be.restdto.request.Flight;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FlightUpdateRequest {

    @NotNull(message = "Departure time cannot be null")
    private LocalDateTime departureTime;

    @NotNull(message = "Arrival time cannot be null")
    private LocalDateTime arrivalTime;

    private String terminal;

    private String gate;

    @Min(value = 0, message = "Baggage allowance cannot be negative")
    private Integer baggageAllowance;

    private String facilities;

    @NotNull(message = "Class configuration cannot be null")
    private List<ClassFlightUpdateRequest> classes;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ClassFlightUpdateRequest {
        @NotNull(message = "Class type cannot be null")
        private String classType;

        @Min(value = 1, message = "Seat capacity must be at least 1")
        private Integer seatCapacity;

        @Min(value = 0, message = "Price cannot be negative")
        private Integer price;
    }
}
