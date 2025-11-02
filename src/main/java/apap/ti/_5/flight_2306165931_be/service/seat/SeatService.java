package apap.ti._5.flight_2306165931_be.service.seat;

import apap.ti._5.flight_2306165931_be.restdto.response.SeatResponse;
import java.util.List;

public interface SeatService {
    List<SeatResponse> getAvailableSeatsByClassFlightId(Integer classFlightId);

    List<SeatResponse> getAllSeatsByClassFlightId(Integer classFlightId);
}