package apap.ti._5.flight_2306165931_be.restdto.request.Airplane;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AirplaneUpdateRequest {

    // @NotBlank(message = "Registration number cannot be empty")
    @Size(min = 3, max = 50, message = "Registration number must be between 3 and 50 characters")
    private String id;

    @NotBlank(message = "Airline ID cannot be empty")
    private String airlineId;

    
    @NotBlank(message = "Model cannot be empty")
    @Size(min = 3, max = 100, message = "Model must be between 3 and 100 characters")
    private String model;

    @NotNull(message = "Seat capacity is required")
    @Min(value = 1, message = "Seat capacity must be at least 1")
    private Integer seatCapacity;
    
    @NotNull(message = "Manufacture year is required")
    @Min(value = 1900, message = "Manufacture year must be 1900 or later")
    @Max(value = 2025, message = "Manufacture year cannot be in the future")
    private Integer manufactureYear;
}
