package apap.ti._5.flight_2306165931_be.restdto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AirportResponse {
    private String fs;
    private String iata;
    private String icao;
    private String name;
    private String city;
    private String cityCode;
    private String countryCode;
    private String countryName;
    private String regionName;
    private String timeZoneRegionName;
    private String localTime;
    private Double utcOffsetHours;
    private Double latitude;
    private Double longitude;
    private Integer elevationFeet;
    private String classification;
    private Boolean active;
}
