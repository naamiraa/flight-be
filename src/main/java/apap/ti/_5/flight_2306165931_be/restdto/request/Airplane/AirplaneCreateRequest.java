package apap.ti._5.flight_2306165931_be.restdto.request.Airplane;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AirplaneCreateRequest {
    
    @NotBlank(message = "Airline ID is required")
    private String airlineId;
    
    @NotBlank(message = "Aircraft model is required")
    @Size(min = 3, max = 100, message = "Model must be between 3 and 100 characters")
    private String model;
    
    @NotNull(message = "Seat capacity is required")
    @Min(value = 1, message = "Seat capacity must be greater than 0")
    @Max(value = 1000, message = "Seat capacity must not exceed 1000")
    private Integer seatCapacity;
    
    @NotNull(message = "Manufacture year is required")
    @Min(value = 1900, message = "Manufacture year must be 1900 or later")
    @Max(value = 2025, message = "Manufacture year cannot be in the future")
    private Integer manufactureYear;
}