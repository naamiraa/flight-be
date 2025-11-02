package apap.ti._5.flight_2306165931_be.restdto.request.Passenger;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import java.time.LocalDate;
import lombok.Data;

@Data
public class PassengerCreateRequest {
    @NotBlank(message = "Full name is required")
    private String fullName;

    @NotNull(message = "Birth date is required")
    @Past(message = "Birth date must be in the past")
    private LocalDate birthDate;

    @NotNull(message = "Gender is required")
    private Integer gender; // 1: Male, 2: Female, 3: Other

    @NotBlank(message = "ID/Passport is required")
    private String idPassport;
}