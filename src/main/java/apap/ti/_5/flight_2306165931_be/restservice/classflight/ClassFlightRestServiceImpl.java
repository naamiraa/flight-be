package apap.ti._5.flight_2306165931_be.restservice.classflight;

import apap.ti._5.flight_2306165931_be.model.ClassFlight;
import apap.ti._5.flight_2306165931_be.model.Flight;
import apap.ti._5.flight_2306165931_be.repository.ClassFlightRepository;
import apap.ti._5.flight_2306165931_be.repository.FlightRepository;
import apap.ti._5.flight_2306165931_be.restdto.response.ClassFlightResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ClassFlightRestServiceImpl implements ClassFlightRestService {

    private final ClassFlightRepository classFlightRepository;
    private final FlightRepository flightRepository; 

    @Override
    public List<ClassFlightResponseDTO> getClassesByFlightId(String flightId) {
        Flight flight = flightRepository.findById(flightId)
                .orElseThrow(() -> new RuntimeException("Flight not found: " + flightId));
        
       
        List<ClassFlight> classFlights = classFlightRepository.findByFlight_Id(flightId);

        return classFlights.stream()
                .map(this::mapToClassFlightResponseDTO)
                .collect(Collectors.toList());
    }

    private ClassFlightResponseDTO mapToClassFlightResponseDTO(ClassFlight classFlight) {
        return ClassFlightResponseDTO.builder()
                .id(classFlight.getId())
                .classType(classFlight.getClassType())
                .seatCapacity(classFlight.getSeatCapacity())
                .availableSeats(classFlight.getAvailableSeats())
                .price(classFlight.getPrice())
                .build();
    }
}