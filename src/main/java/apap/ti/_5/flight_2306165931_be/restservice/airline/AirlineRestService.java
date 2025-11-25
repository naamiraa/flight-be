package apap.ti._5.flight_2306165931_be.restservice.airline;

import apap.ti._5.flight_2306165931_be.restdto.response.AirlineResponse;
import java.util.List;

public interface AirlineRestService {
    List<AirlineResponse> getAllAirlines();

    void deactivateAirline(String id);
}
