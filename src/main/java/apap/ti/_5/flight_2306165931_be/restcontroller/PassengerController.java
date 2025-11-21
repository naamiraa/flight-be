package apap.ti._5.flight_2306165931_be.restcontroller;

import apap.ti._5.flight_2306165931_be.restdto.request.Passenger.PassengerCreateRequest;
import apap.ti._5.flight_2306165931_be.restdto.response.BaseResponseDTO;
import apap.ti._5.flight_2306165931_be.restdto.response.PassengerResponseDTO;
import apap.ti._5.flight_2306165931_be.restservice.passenger.PassengerRestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;

import org.springframework.security.access.prepost.PreAuthorize; 

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/passengers")
@RequiredArgsConstructor
public class PassengerController {

    private final PassengerRestService passengerService;

    // Create Passenger: Customer butuh ini buat nambahin orang yg mau diajak terbang
    @PreAuthorize("hasAnyAuthority('Customer', 'Superadmin')")
    @PostMapping("/create")
        public ResponseEntity<BaseResponseDTO<?>> createPassenger(
                @Valid @RequestBody PassengerCreateRequest request,
                BindingResult bindingResult) {
            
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
                PassengerResponseDTO passenger = passengerService.createPassenger(request);
                return ResponseEntity.status(HttpStatus.CREATED)
                        .body(new BaseResponseDTO<>(HttpStatus.CREATED.value(), "Passenger created", new Date(), passenger));
            } catch (Exception e) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(new BaseResponseDTO<>(HttpStatus.BAD_REQUEST.value(), e.getMessage(), new Date(), null));
            }
        }



        // Get All Passengers: Khusus Admin/Airline.
        @PreAuthorize("hasAnyAuthority('Superadmin', 'FlightAirline', 'Customer')")
        @GetMapping("/all")
        public ResponseEntity<BaseResponseDTO<List<PassengerResponseDTO>>> getAllPassengers(
                @RequestParam(required = false) String search) {
            try {
                List<PassengerResponseDTO> passengers = passengerService.getAllPassengers(search);
                return ResponseEntity.ok(
                        new BaseResponseDTO<>(HttpStatus.OK.value(), 
                        passengers.isEmpty() ? "No passengers found" : "Success", 
                        new Date(), 
                        passengers));
            } catch (Exception e) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body(new BaseResponseDTO<>(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage(), new Date(), null));
            }
    }
}