package apap.ti._5.flight_2306165931_be.service.classflight;

import apap.ti._5.flight_2306165931_be.restdto.response.ClassFlightResponseDTO;
import java.util.List;

public interface ClassFlightService {
    List<ClassFlightResponseDTO> getClassesByFlightId(String flightId);
}