package apap.ti._5.flight_2306165931_be.restservice.airport; 

import apap.ti._5.flight_2306165931_be.restdto.response.AirportListResponse;
import apap.ti._5.flight_2306165931_be.restdto.response.AirportResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.List;

@Service 

public class AirportRestServiceImpl implements AirportRestService { 

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override 
    public List<AirportResponse> getAllAirports() {
        try {
            InputStream inputStream = AirportRestServiceImpl.class.getClassLoader().getResourceAsStream("static/airports.json");
            if (inputStream == null) {
                System.err.println("ERROR: File airports.json not found in classpath under static/");
                throw new RuntimeException("Configuration file airports.json not found.");
            }

            AirportListResponse airportList = objectMapper.readValue(inputStream, AirportListResponse.class);

            System.out.println("Successfully loaded " + airportList.getAirports().size() + " airports from local file.");

            return airportList.getAirports();

        } catch (Exception e) {
            System.err.println("ERROR loading airports.json: " + e.getMessage());
            e.printStackTrace(); 
            return List.of(); 
        }
    }

    @Override
    public AirportResponse getAirportByCode(String code) {
        if (code == null || code.isBlank()) {
            return null;
        }
        List<AirportResponse> all = this.getAllAirports();
        return all.stream()
                .filter(a ->
                        (a.getIata() != null && a.getIata().equalsIgnoreCase(code)) ||
                        (a.getFs() != null && a.getFs().equalsIgnoreCase(code)) ||
                        (a.getIcao() != null && a.getIcao().equalsIgnoreCase(code))
                )
                .findFirst()
                .orElse(null);
    }
}