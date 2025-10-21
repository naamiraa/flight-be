package apap.ti._5.flight_2306165931_be.restdto.response;


import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AirplaneResponse {
    
    private String id;
    private String airlineId;
    private String airlineName;
    private String model;
    private Integer seatCapacity;
    private Integer manufactureYear;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private Boolean isDeleted;
}
