package apap.ti._5.flight_2306165931_be.Controller;

import apap.ti._5.flight_2306165931_be.Service.FlightService;
import apap.ti._5.flight_2306165931_be.restdto.request.Flight.FlightCreateRequest;
import apap.ti._5.flight_2306165931_be.restdto.response.BaseResponseDTO;
import apap.ti._5.flight_2306165931_be.restdto.response.FlightResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/flights")
@RequiredArgsConstructor
public class FlightController {
    
    private final FlightService flightService;
    
    @GetMapping("/all")
    public ResponseEntity<BaseResponseDTO<List<FlightResponse>>> getAllFlights(
            @RequestParam(required = false) String origin,
            @RequestParam(required = false) String destination,
            @RequestParam(required = false) String airlineId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Boolean isDeleted,
            @RequestParam(required = false) String search) {
        
        try {
            List<FlightResponse> flights = flightService.getAllFlights(
                origin, destination, airlineId, status, isDeleted, search
            );
            
            return ResponseEntity.ok(new BaseResponseDTO<>(
                    HttpStatus.OK.value(),
                    flights.isEmpty() ? "No flights found" : "Success",
                    new Date(),
                    flights
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new BaseResponseDTO<>(
                            HttpStatus.INTERNAL_SERVER_ERROR.value(),
                            e.getMessage(),
                            new Date(),
                            null
                    ));
        }
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<BaseResponseDTO<FlightResponse>> getFlightById(@PathVariable String id) {
        try {
            FlightResponse flight = flightService.getFlightById(id);
            return ResponseEntity.ok(new BaseResponseDTO<>(
                    HttpStatus.OK.value(),
                    "Success",
                    new Date(),
                    flight
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new BaseResponseDTO<>(
                            HttpStatus.NOT_FOUND.value(),
                            e.getMessage(),
                            new Date(),
                            null
                    ));
        }
    }



    @PostMapping("/create")
    public ResponseEntity<BaseResponseDTO<FlightResponse>> createFlight(
            @Valid @RequestBody FlightCreateRequest request) {
        try {
            FlightResponse flight = flightService.createFlight(request);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new BaseResponseDTO<>(
                            HttpStatus.CREATED.value(),
                            "Flight created successfully!",
                            new Date(),
                            flight
                    ));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new BaseResponseDTO<>(
                            HttpStatus.BAD_REQUEST.value(),
                            e.getMessage(),
                            new Date(),
                            null
                    ));
        }
    }




        // Menampilkan data flight untuk form update
    @GetMapping("/{id}/update")
    public ResponseEntity<BaseResponseDTO<FlightResponse>> getFlightForUpdate(@PathVariable String id) {
        try {
            FlightResponse flight = flightService.getFlightById(id);
            return ResponseEntity.ok(new BaseResponseDTO<>(
                    HttpStatus.OK.value(),
                    "Success",
                    new Date(),
                    flight
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new BaseResponseDTO<>(
                            HttpStatus.NOT_FOUND.value(),
                            e.getMessage(),
                            new Date(),
                            null
                    ));
        }
    }

    // Menyimpan update flight
    @PutMapping("/{id}/update")
    public ResponseEntity<BaseResponseDTO<FlightResponse>> updateFlight(
            @PathVariable String id,
            @Valid @RequestBody FlightCreateRequest request
    ) {
        try {
            FlightResponse updatedFlight = flightService.updateFlight(id, request);
            return ResponseEntity.ok(new BaseResponseDTO<>(
                    HttpStatus.OK.value(),
                    "Flight updated successfully",
                    new Date(),
                    updatedFlight
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new BaseResponseDTO<>(
                            HttpStatus.BAD_REQUEST.value(),
                            e.getMessage(),
                            new Date(),
                            null
                    ));
        }
    }
}