package apap.ti._5.flight_2306165931_be.restdto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookingResponse {
    
    private String id;
    private String flightId;
    private String flightNumber;
    private String originAirportCode;
    private String destinationAirportCode;

    private String classType;
    private String contactEmail;
    private String contactPhone;

    private String airlineName;
    private String aircraftType;

    private Integer passengerCount;
    private String status;
    private BigDecimal totalPrice;
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime departureTime;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime arrivalTime;
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime createdAt;
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime updatedAt;
    
    private List<PassengerDTO> passengers;


    private String terminal;
    private String gate;
    private Integer baggageAllowance;
    private String flightStatus;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class PassengerDTO {
        private String id;
        private String fullName;
        
        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate birthDate;
        
        private String gender;
        private String idPassport;
        private String seatCode;
    }

    private String flightWarning;
}