package apap.ti._5.flight_2306165931_be.service.flight;

import apap.ti._5.flight_2306165931_be.restdto.request.Flight.FlightCreateRequest;
import apap.ti._5.flight_2306165931_be.restdto.response.FlightDetailResponse;
import apap.ti._5.flight_2306165931_be.restdto.response.FlightResponse;

import java.util.List;

public interface FlightService {

    List<FlightResponse> getAllFlights(
            String origin,
            String destination,
            String airlineId,
            Integer status,
            Boolean isDeleted,
            String search);

    FlightResponse getFlightById(String id);

   
    FlightResponse createFlight(FlightCreateRequest request);

   
    FlightResponse updateFlight(String flightId, FlightCreateRequest request);


    FlightDetailResponse getFlightDetail(String id);

    void cancelFlight(String flightId);

}