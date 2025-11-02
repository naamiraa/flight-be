package apap.ti._5.flight_2306165931_be.restdto.request.Booking;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PassengerBookingRequest {
    @NotNull(message = "Passenger ID is required")
    private String passengerId;

    @NotBlank(message = "Seat code is required")
    private String seatCode;
}