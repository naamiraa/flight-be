package apap.ti._5.flight_2306165931_be.restdto.response;

import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PassengerResponseDTO {
    private String id; 
    private String fullName;
    private LocalDate birthDate;
    private String gender;
    private String idPassport;
    private String seatCode;
}