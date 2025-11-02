package apap.ti._5.flight_2306165931_be.restcontroller; 

import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;

import apap.ti._5.flight_2306165931_be.restdto.request.Flight.FlightCreateRequest;
import apap.ti._5.flight_2306165931_be.restdto.response.BaseResponseDTO;
import apap.ti._5.flight_2306165931_be.restdto.response.ClassFlightResponseDTO;
import apap.ti._5.flight_2306165931_be.restdto.response.FlightDetailResponse;
import apap.ti._5.flight_2306165931_be.restdto.response.FlightResponse;
import apap.ti._5.flight_2306165931_be.service.classflight.ClassFlightService;
import apap.ti._5.flight_2306165931_be.service.flight.FlightService;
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
    private final ClassFlightService classFlightService;

    @GetMapping("/all")
    public ResponseEntity<BaseResponseDTO<List<FlightResponse>>> getAllFlights(
            @RequestParam(required = false) String origin,
            @RequestParam(required = false) String destination,
            @RequestParam(required = false) String airlineId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Boolean isDeleted,
            @RequestParam(required = false) String search
    ) {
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
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new BaseResponseDTO<>(
                    HttpStatus.INTERNAL_SERVER_ERROR.value(),
                    e.getMessage(),
                    new Date(),
                    null
            ));
        }
    }

    // // --- getFlightById ---
    // @GetMapping("/{id}")
    // public ResponseEntity<BaseResponseDTO<FlightResponse>> getFlightById(@PathVariable String id) {
    //     try {
    //         FlightResponse flight = flightService.getFlightById(id);
    //         return ResponseEntity.ok(new BaseResponseDTO<>(HttpStatus.OK.value(), "Success", new Date(), flight));
    //     } catch (RuntimeException e) {
    //         return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new BaseResponseDTO<>(HttpStatus.NOT_FOUND.value(), e.getMessage(), new Date(), null));
    //     }
    // }



    @GetMapping("/{id}")
    public ResponseEntity<BaseResponseDTO<FlightDetailResponse>> getFlightDetail(@PathVariable String id) {
        try {
            FlightDetailResponse flight = flightService.getFlightDetail(id);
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





    // --- createFlight  ---
    @PostMapping("/create")
    public ResponseEntity<BaseResponseDTO<?>> createFlight( 
            @Valid @RequestBody FlightCreateRequest request,
            BindingResult bindingResult 
    ) {
        if (bindingResult.hasFieldErrors()) {
            StringBuilder errorMessages = new StringBuilder();
            List<FieldError> errors = bindingResult.getFieldErrors();
            for (FieldError error : errors) {
                errorMessages.append(error.getDefaultMessage()).append("; ");
            }
            String message = errorMessages.substring(0, errorMessages.length() - 2);

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new BaseResponseDTO<>(
                    HttpStatus.BAD_REQUEST.value(),
                    message, 
                    new Date(),
                    null
            ));
        }
        try {
            FlightResponse flight = flightService.createFlight(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(new BaseResponseDTO<>(
                    HttpStatus.CREATED.value(),
                    "Flight created successfully!",
                    new Date(),
                    flight
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new BaseResponseDTO<>(
                    HttpStatus.BAD_REQUEST.value(),
                    e.getMessage(), 
                    new Date(),
                    null
            ));
        }
    }

    // --- getFlightForUpdate ---
    @GetMapping("/{id}/update")
    public ResponseEntity<BaseResponseDTO<FlightResponse>> getFlightForUpdate(@PathVariable String id) {
       try {
            FlightResponse flight = flightService.getFlightById(id);
            return ResponseEntity.ok(new BaseResponseDTO<>(HttpStatus.OK.value(), "Success", new Date(), flight));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new BaseResponseDTO<>(HttpStatus.NOT_FOUND.value(), e.getMessage(), new Date(), null));
        }
    }

    // --- updateFlight ---
    @PutMapping("/{id}/update")
    public ResponseEntity<BaseResponseDTO<?>> updateFlight( 
            @PathVariable String id,
            @Valid @RequestBody FlightCreateRequest request, 
            BindingResult bindingResult
    ) {
        if (bindingResult.hasFieldErrors()) {
            StringBuilder errorMessages = new StringBuilder();
            List<FieldError> errors = bindingResult.getFieldErrors();
            for (FieldError error : errors) {
                errorMessages.append(error.getDefaultMessage()).append("; ");
            }
            String message = errorMessages.substring(0, errorMessages.length() - 2);

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new BaseResponseDTO<>(
                    HttpStatus.BAD_REQUEST.value(),
                    message,
                    new Date(),
                    null
            ));
        }

        try {
            FlightResponse updatedFlight = flightService.updateFlight(id, request);
            return ResponseEntity.ok(new BaseResponseDTO<>(
                    HttpStatus.OK.value(),
                    "Flight updated successfully",
                    new Date(),
                    updatedFlight
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new BaseResponseDTO<>(
                    HttpStatus.BAD_REQUEST.value(),
                    e.getMessage(),
                    new Date(),
                    null
            ));
        }
    }




    @PostMapping("/{id}/delete")
    public ResponseEntity<BaseResponseDTO<Void>> cancelFlight(@PathVariable String id) {
        try {
            flightService.cancelFlight(id);
            return ResponseEntity.ok(new BaseResponseDTO<>(
                    HttpStatus.OK.value(),
                    "Flight cancelled successfully",
                    new Date(),
                    null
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








    @GetMapping("/{flightId}/classes")
    public ResponseEntity<BaseResponseDTO<List<ClassFlightResponseDTO>>> getClassesForFlight(
            @PathVariable("flightId") String flightId) {
        
        try {
            List<ClassFlightResponseDTO> classes = classFlightService.getClassesByFlightId(flightId);
            
            return ResponseEntity.ok(new BaseResponseDTO<>(
                    HttpStatus.OK.value(),
                    classes.isEmpty() ? "No classes found for this flight" : "Success",
                    new Date(),
                    classes
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new BaseResponseDTO<>(
                            HttpStatus.NOT_FOUND.value(),
                            e.getMessage(),
                            new Date(),
                            null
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
}