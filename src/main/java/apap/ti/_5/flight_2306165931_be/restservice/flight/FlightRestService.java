package apap.ti._5.flight_2306165931_be.restservice.flight;

import apap.ti._5.flight_2306165931_be.restdto.request.Flight.FlightCreateRequest;
import apap.ti._5.flight_2306165931_be.restdto.request.Flight.FlightUpdateRequest;
import apap.ti._5.flight_2306165931_be.restdto.response.FlightDetailResponse;
import apap.ti._5.flight_2306165931_be.restdto.response.FlightReminderResponseDTO;
import apap.ti._5.flight_2306165931_be.restdto.response.FlightResponse;

import java.util.List;

public interface FlightRestService {

    List<FlightResponse> getAllFlights(String origin, String destination, 
                                    java.time.LocalDateTime departureTime_gte,
                                    String airlineId, Integer status, 
                                    Boolean isDeleted, String search);

    FlightResponse getFlightById(String id);

   
    FlightResponse createFlight(FlightCreateRequest request);

   
    FlightResponse updateFlight(String flightId, FlightUpdateRequest request);

    


    FlightDetailResponse getFlightDetail(String id);

    void cancelFlight(String flightId);


    List<FlightReminderResponseDTO> getFlightReminders(Integer interval, String userRole, String userEmail);

}