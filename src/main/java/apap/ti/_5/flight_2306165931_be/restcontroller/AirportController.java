package apap.ti._5.flight_2306165931_be.restcontroller;

import apap.ti._5.flight_2306165931_be.restdto.response.AirportResponse;
import apap.ti._5.flight_2306165931_be.restservice.airport.AirportRestService;
import lombok.RequiredArgsConstructor;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/airports")
@RequiredArgsConstructor
public class AirportController {

    private final AirportRestService airportService;

    // Bandara dibutuhkan oleh Customer (cari tiket) dan Admin (bikin rute)
    @PreAuthorize("hasAnyAuthority('Customer', 'Superadmin', 'FlightAirline')")
    @GetMapping
    public List<AirportResponse> getAllAirports() {
        return airportService.getAllAirports();
    }

    @PreAuthorize("hasAnyAuthority('Customer', 'Superadmin', 'FlightAirline')")
    @GetMapping("/{code}")
    public AirportResponse getAirportByCode(@PathVariable String code) {
        return airportService.getAirportByCode(code);
    }
}
