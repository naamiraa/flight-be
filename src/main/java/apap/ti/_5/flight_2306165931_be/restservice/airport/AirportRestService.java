package apap.ti._5.flight_2306165931_be.restservice.airport; 

import apap.ti._5.flight_2306165931_be.restdto.response.AirportResponse;

import java.util.List;

public interface AirportRestService {

    List<AirportResponse> getAllAirports();

    AirportResponse getAirportByCode(String code);

}