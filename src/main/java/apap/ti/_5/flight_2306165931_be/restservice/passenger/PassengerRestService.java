package apap.ti._5.flight_2306165931_be.restservice.passenger;

import apap.ti._5.flight_2306165931_be.restdto.request.Passenger.PassengerCreateRequest;
import apap.ti._5.flight_2306165931_be.restdto.response.PassengerResponseDTO;
import java.util.List;

public interface PassengerRestService {
    PassengerResponseDTO createPassenger(PassengerCreateRequest request);
    List<PassengerResponseDTO> getAllPassengers(String search);
}