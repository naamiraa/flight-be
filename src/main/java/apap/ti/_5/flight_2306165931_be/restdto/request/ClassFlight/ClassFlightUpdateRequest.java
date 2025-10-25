package apap.ti._5.flight_2306165931_be.restdto.request.ClassFlight;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClassFlightUpdateRequest { 

    @NotBlank(message = "Class type cannot be empty") 
    private String classType;

    @NotNull(message = "Seat capacity is required")
    @Min(value = 1, message = "Seat capacity must be greater than 0") 
    private Integer seatCapacity;

    @NotNull(message = "Price is required")
    @Min(value = 1, message = "Price must be greater than 0") 
    private BigDecimal price;
}