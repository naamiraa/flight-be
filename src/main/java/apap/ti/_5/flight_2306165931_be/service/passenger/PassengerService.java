package apap.ti._5.flight_2306165931_be.service.passenger;

import apap.ti._5.flight_2306165931_be.restdto.request.Passenger.PassengerCreateRequest;
import apap.ti._5.flight_2306165931_be.restdto.response.PassengerResponseDTO;
import java.util.List;

public interface PassengerService {
    PassengerResponseDTO createPassenger(PassengerCreateRequest request);
    List<PassengerResponseDTO> getAllPassengers(String search);
}