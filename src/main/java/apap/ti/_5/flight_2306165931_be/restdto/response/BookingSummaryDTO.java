package apap.ti._5.flight_2306165931_be.restdto.response;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookingSummaryDTO {
    private String id;
    private String classType;
    private String contactEmail;
    private String status;
    private Integer passengerCount;
    private List<PassengerResponseDTO> passengers;
}