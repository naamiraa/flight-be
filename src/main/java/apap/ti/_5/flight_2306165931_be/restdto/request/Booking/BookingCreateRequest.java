package apap.ti._5.flight_2306165931_be.restdto.request.Booking;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookingCreateRequest {
    
    @NotBlank(message = "Flight ID is required")
    private String flightId;
    
    @NotNull(message = "Class Flight ID is required")
    private Integer classFlightId;
    
    @NotBlank(message = "Contact email is required")
    @Email(message = "Invalid email format")
    private String contactEmail;
    
    @NotBlank(message = "Contact phone is required")
    @Pattern(regexp = "^\\+?[0-9]{10,15}$", message = "Invalid phone number format")
    private String contactPhone;
    
    // @NotNull(message = "Passenger count is required")
    // @Min(value = 1, message = "At least 1 passenger required")
    // @Max(value = 10, message = "Maximum 10 passengers per booking")
    // private Integer passengerCount;
    
    @NotEmpty(message = "Passengers list cannot be empty")
    @Size(max = 10, message = "Maximum 10 passengers per booking")
    @Valid
    // private List<PassengerRequest> passengers; ini ubah jd dropdwon
    private List<PassengerBookingRequest> passengers;
    


    // comment buat ubh ke dropdown
    // @Data
    // @NoArgsConstructor
    // @AllArgsConstructor
    // public static class PassengerRequest {
        
    //     @NotBlank(message = "Full name is required")
    //     private String fullName;
        
    //     @NotNull(message = "Birth date is required")
    //     @Past(message = "Birth date must be in the past")
    //     private LocalDate birthDate;
        
    //     @NotNull(message = "Gender is required")
    //     @Min(value = 1, message = "Gender must be 1 (Male), 2 (Female), or 3 (Other)")
    //     @Max(value = 3, message = "Gender must be 1 (Male), 2 (Female), or 3 (Other)")
    //     private Integer gender;
        
    //     @NotBlank(message = "ID/Passport is required")
    //     private String idPassport;
        
    //     @NotBlank(message = "Seat code is required for each passenger")
    //     private String seatCode; 
    // }
}