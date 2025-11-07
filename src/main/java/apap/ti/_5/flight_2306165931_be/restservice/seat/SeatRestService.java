package apap.ti._5.flight_2306165931_be.restservice.seat;

import apap.ti._5.flight_2306165931_be.restdto.response.SeatResponse;
import java.util.List;

public interface SeatRestService {
    List<SeatResponse> getAvailableSeatsByClassFlightId(Integer classFlightId);

    List<SeatResponse> getAllSeatsByClassFlightId(Integer classFlightId);
}