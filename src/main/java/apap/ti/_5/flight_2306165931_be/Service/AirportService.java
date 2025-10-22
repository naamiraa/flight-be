package apap.ti._5.flight_2306165931_be.Service;

import apap.ti._5.flight_2306165931_be.restdto.response.AirportResponse;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AirportService {
    
    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    // Cache untuk menyimpan data airport
    private Map<String, AirportResponse> airportCache = new HashMap<>();
    
    public AirportResponse getAirportByCode(String code) {
        // Check cache first
        if (airportCache.containsKey(code)) {
            return airportCache.get(code);
        }
        
        try {
            // Call external API
            String url = "https://api.flightstats.com/flex/airports/rest/v1/json/iata/" + code;
            String response = restTemplate.getForObject(url, String.class);
            
            // Parse response
            JsonNode root = objectMapper.readTree(response);
            JsonNode airportNode = root.get("airport");
            
            if (airportNode != null) {
                AirportResponse airport = objectMapper.treeToValue(airportNode, AirportResponse.class);
                airportCache.put(code, airport);
                return airport;
            }
        } catch (Exception e) {
            // If API fails, return default data
            return getDefaultAirport(code);
        }
        
        return getDefaultAirport(code);
    }
    
    private AirportResponse getDefaultAirport(String code) {
        // Fallback data for common airports
        Map<String, AirportResponse> defaults = new HashMap<>();
        
        defaults.put("CGK", AirportResponse.builder()
            .iata("CGK")
            .name("Soekarno-Hatta International Airport")
            .city("Jakarta")
            .countryCode("ID")
            .countryName("Indonesia")
            .build());
            
        defaults.put("SIN", AirportResponse.builder()
            .iata("SIN")
            .name("Singapore Changi Airport")
            .city("Singapore")
            .countryCode("SG")
            .countryName("Singapore")
            .build());
            
        defaults.put("DPS", AirportResponse.builder()
            .iata("DPS")
            .name("Ngurah Rai International Airport")
            .city("Denpasar")
            .countryCode("ID")
            .countryName("Indonesia")
            .build());
        
        return defaults.getOrDefault(code, AirportResponse.builder()
            .iata(code)
            .name("Unknown Airport")
            .city("Unknown")
            .countryCode("--")
            .countryName("Unknown")
            .build());
    }
}