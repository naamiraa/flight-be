package apap.ti._5.flight_2306165931_be.restcontroller;

import apap.ti._5.flight_2306165931_be.restdto.response.AirlineResponse;
import apap.ti._5.flight_2306165931_be.restdto.response.BaseResponseDTO;
import apap.ti._5.flight_2306165931_be.restservice.airline.AirlineRestService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/airlines")
@RequiredArgsConstructor
public class AirlineController {

    private final AirlineRestService airlineService;

    // // PBI-BE-F3: Get Total Airlines (Superadmin, Flight Airline)
    // @PreAuthorize("hasAnyAuthority('Superadmin', 'FlightAirline')")
    @GetMapping("/all")
    public ResponseEntity<BaseResponseDTO<List<AirlineResponse>>> getAllAirlines() {
        List<AirlineResponse> data = airlineService.getAllAirlines();

        return ResponseEntity.ok(new BaseResponseDTO<>(
                HttpStatus.OK.value(),
                data.isEmpty() ? "No Airline Found" : "Success",
                new Date(),
                data
        ));
    }


    @PutMapping("/{id}/deactivate")
    public ResponseEntity<?> deactivateAirline(@PathVariable String id) {
        airlineService.deactivateAirline(id);
        return ResponseEntity.ok("Airline berhasil dinonaktifkan");
    }

}
