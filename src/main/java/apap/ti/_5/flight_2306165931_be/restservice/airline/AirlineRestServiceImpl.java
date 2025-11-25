package apap.ti._5.flight_2306165931_be.restservice.airline;

import apap.ti._5.flight_2306165931_be.model.Airline;
import apap.ti._5.flight_2306165931_be.repository.AirlineRepository;
import apap.ti._5.flight_2306165931_be.restdto.response.AirlineResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AirlineRestServiceImpl implements AirlineRestService {

    private final AirlineRepository airlineRepository;

    @Override
    public List<AirlineResponse> getAllAirlines() {
        List<Airline> airlines = airlineRepository.findAll();

        airlines.forEach(airline -> {
            if (Boolean.TRUE.equals(airline.getIsDeleted())) {
                airline.getAirplanes().forEach(plane -> {
                    plane.setIsDeleted(true);
                });
            }
        });

        airlineRepository.saveAll(airlines);

        return airlines.stream()
                .map(airline -> new AirlineResponse(
                        airline.getId(),
                        airline.getName(),
                        airline.getCountry()
                ))
                .toList();
    }

    public void deactivateAirline(String id) {
        Airline airline = airlineRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Airline tidak ditemukan"));

        airline.setIsDeleted(true);
        airlineRepository.save(airline);
    }


}
