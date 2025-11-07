package apap.ti._5.flight_2306165931_be.restservice.seat;

import apap.ti._5.flight_2306165931_be.model.Seat;
import apap.ti._5.flight_2306165931_be.repository.SeatRepository;
import apap.ti._5.flight_2306165931_be.restdto.response.SeatResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SeatRestServiceImpl implements SeatRestService {

    private final SeatRepository seatRepository;

    @Override
    public List<SeatResponse> getAvailableSeatsByClassFlightId(Integer classFlightId) {
        // nyari kursi yg:
        // 1. Milik classFlightId yang sesuai
        // 2. Status isBooked == false
        List<Seat> availableSeats = seatRepository.findByClassFlight_IdAndIsBookedFalse(classFlightId);

        return availableSeats.stream()
                .map(this::mapToSeatResponseDTO)
                .collect(Collectors.toList());
    }


    @Override
    public List<SeatResponse> getAllSeatsByClassFlightId(Integer classFlightId) {
        List<Seat> allSeats = seatRepository.findByClassFlight_Id(classFlightId);

        return allSeats.stream()
                .map(this::mapToSeatResponseDTO) 
                .collect(Collectors.toList());
    }

    private SeatResponse mapToSeatResponseDTO(Seat seat) {
        return SeatResponse.builder()
                .id(seat.getId())
                .seatCode(seat.getSeatCode())
                .isBooked(seat.getIsBooked()) // false
                .classFlightId(seat.getClassFlight().getId())
                .build();
    }
}