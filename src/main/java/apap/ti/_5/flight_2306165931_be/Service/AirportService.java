package apap.ti._5.flight_2306165931_be.Service;

import apap.ti._5.flight_2306165931_be.restdto.response.AirportListResponse;
import apap.ti._5.flight_2306165931_be.restdto.response.AirportResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AirportService {

    private final ObjectMapper objectMapper = new ObjectMapper();

    public List<AirportResponse> getAllAirports() {
        try {
            // R file lokal dari resources/static/airports.json
            InputStream inputStream = getClass().getResourceAsStream("/static/airports.json");
            if (inputStream == null) {
                throw new RuntimeException("File airports.json tidak ditemukan di /static/");
            }

            AirportListResponse airportList = objectMapper.readValue(inputStream, AirportListResponse.class);

            System.out.println("Berhasil load " + airportList.getAirports().size() + " bandara dari file lokal.");

            return airportList.getAirports();

        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }
    }

    public AirportResponse getAirportByCode(String code) {
        if (code == null || code.isBlank()) return null;

        List<AirportResponse> all = getAllAirports();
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
