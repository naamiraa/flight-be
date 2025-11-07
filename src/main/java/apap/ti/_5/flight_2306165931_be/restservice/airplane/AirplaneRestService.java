package apap.ti._5.flight_2306165931_be.restservice.airplane; 

import apap.ti._5.flight_2306165931_be.restdto.request.Airplane.AirplaneCreateRequest;
import apap.ti._5.flight_2306165931_be.restdto.request.Airplane.AirplaneUpdateRequest;
import apap.ti._5.flight_2306165931_be.restdto.response.AirplaneResponse;

import java.util.List;

public interface AirplaneRestService {

    List<AirplaneResponse> getAllAirplanes(String airlineId, String model, Integer manufactureYear, Boolean isDeleted);

    AirplaneResponse getAirplaneById(String id);

    AirplaneResponse createAirplane(AirplaneCreateRequest dto);

    AirplaneResponse updateAirplane(AirplaneUpdateRequest dto);

    void deleteAirplane(String id);

    void activateAirplane(String id);

}