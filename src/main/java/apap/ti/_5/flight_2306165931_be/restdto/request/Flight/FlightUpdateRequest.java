package apap.ti._5.flight_2306165931_be.restdto.request.Flight;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

import apap.ti._5.flight_2306165931_be.restdto.request.ClassFlight.ClassFlightUpdateRequest;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FlightUpdateRequest {

    @NotNull(message = "Departure time cannot be null")
    private LocalDateTime departureTime;

    @NotNull(message = "Arrival time cannot be null")
    private LocalDateTime arrivalTime;


    @NotNull(message = "Terminal is required")
    @Size(max = 10, message = "Terminal must not exceed 10 characters")
    private String terminal;

    @NotNull(message = "Gate is required")
    @Size(max = 10, message = "Gate must not exceed 10 characters")
    private String gate;

    @Min(value = 0, message = "Baggage allowance cannot be negative")
    private Integer baggageAllowance;

    private String facilities;

    @NotNull(message = "Class configuration cannot be null")
    private List<ClassFlightUpdateRequest> classes;
}
