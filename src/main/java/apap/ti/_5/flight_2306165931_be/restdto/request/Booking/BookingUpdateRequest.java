package apap.ti._5.flight_2306165931_be.restdto.request.Booking;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.util.List;

@Data
public class BookingUpdateRequest {
    
    @NotNull(message = "Class Flight ID is required")
    private Integer classFlightId;
    
    @NotBlank(message = "Contact email is required")
    @Email(message = "Invalid email format")
    private String contactEmail;
    
    @NotBlank(message = "Contact phone is required")
    @Pattern(regexp = "^\\+?[0-9]{10,15}$", message = "Invalid phone number format")
    private String contactPhone;
    
    @NotEmpty(message = "Passengers list cannot be empty")
    @Size(max = 10, message = "Maximum 10 passengers per booking")
    @Valid
    private List<PassengerBookingRequest> passengers; 
}
