package apap.ti._5.flight_2306165931_be.restservice.airline;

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
        return airlineRepository.findAll().stream()
                .map(airline -> new AirlineResponse(
                        airline.getId(),
                        airline.getName(),
                        airline.getCountry()
                ))
                .toList();
    }
}
