package apap.ti._5.flight_2306165931_be.restdto.response;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FlightDetailResponse {
    
    private String id;
    private String airlineId;
    private String airlineName;
    private String airplaneId;
    private String airplaneModel;
    private Integer airplaneSeatCapacity;
    private Integer airplaneManufactureYear;

    private String originAirportCode;
    private String originAirportName;
    private String originCity;
    private String originCountry;

    private String destinationAirportCode;
    private String destinationAirportName;
    private String destinationCity;
    private String destinationCountry;
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime departureTime;
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime arrivalTime;
    
    private String duration;
    private String terminal;
    private String gate;
    private Integer baggageAllowance;
    private String facilities;
    private String status;
    private Boolean isDeleted;
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime createdAt;
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime updatedAt;
    
    private List<ClassFlightDetailDTO> classes;
    private List<BookingSummaryDTO> bookings;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ClassFlightDetailDTO {
        private Integer id;
        private String classType;
        private Integer seatCapacity;
        private Integer availableSeats;
        private Integer bookedSeats;
        private Double occupancyRate;
        private BigDecimal price;
        private List<SeatDTO> seats;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SeatDTO {
        private Integer id;
        private String seatCode;
        private Boolean isBooked;
        private String passengerName;
    }
}
