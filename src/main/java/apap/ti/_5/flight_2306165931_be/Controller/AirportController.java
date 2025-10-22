package apap.ti._5.flight_2306165931_be.Controller;

import apap.ti._5.flight_2306165931_be.Service.AirportService;
import apap.ti._5.flight_2306165931_be.restdto.response.AirportResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/airports")
@RequiredArgsConstructor
public class AirportController {

    private final AirportService airportService;

    @GetMapping
    public List<AirportResponse> getAllAirports() {
        return airportService.getAllAirports();
    }

    @GetMapping("/{code}")
    public AirportResponse getAirportByCode(@PathVariable String code) {
        return airportService.getAirportByCode(code);
    }
}
