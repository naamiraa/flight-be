package apap.ti._5.flight_2306165931_be.restdto.request.Flight;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FlightCreateRequest {
    
    @NotBlank(message = "Airline ID is required")
    private String airlineId;
    
    @NotBlank(message = "Airplane ID is required")
    private String airplaneId;
    
    @NotBlank(message = "Origin airport code is required")
    @Size(min = 3, max = 5, message = "Airport code must be 3-5 characters")
    private String originAirportCode;
    
    @NotBlank(message = "Destination airport code is required")
    @Size(min = 3, max = 5, message = "Airport code must be 3-5 characters")
    private String destinationAirportCode;
    
    @NotNull(message = "Departure time is required")
    private LocalDateTime departureTime;
    
    @NotNull(message = "Arrival time is required")
    private LocalDateTime arrivalTime;
    
    @NotBlank(message = "Terminal is required")
    @Size(max = 10, message = "Terminal must not exceed 10 characters")
    private String terminal;
    
    @NotBlank(message = "Gate is required")
    @Size(max = 10, message = "Gate must not exceed 10 characters")
    private String gate;
    
    @NotNull(message = "Baggage allowance is required")
    @Min(value = 0, message = "Baggage allowance must be at least 0")
    private Integer baggageAllowance;
    
    private String facilities;
    
    @NotEmpty(message = "At least one class configuration is required")
    private List<ClassFlightRequest> classes;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ClassFlightRequest {
        
        @NotBlank(message = "Class type is required")
        private String classType;
        
        @NotNull(message = "Seat capacity is required")
        @Min(value = 1, message = "Seat capacity must be at least 1")
        private Integer seatCapacity;
        
        @NotNull(message = "Price is required")
        @DecimalMin(value = "0.01", message = "Price must be greater than 0")
        private BigDecimal price;
    }
}