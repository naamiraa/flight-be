package apap.ti._5.flight_2306165931_be.restcontroller;

import apap.ti._5.flight_2306165931_be.restdto.response.BaseResponseDTO;
import apap.ti._5.flight_2306165931_be.restdto.response.SeatResponse;
import apap.ti._5.flight_2306165931_be.restservice.seat.SeatRestService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.security.access.prepost.PreAuthorize; 

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/seats") 
@RequiredArgsConstructor
public class SeatController {

    private final SeatRestService seatService;


    // Cek kursi kosong: Semua role butuh
    @PreAuthorize("hasAnyAuthority('Customer', 'Superadmin', 'FlightAirline')")
    @GetMapping("/available/{classFlightId}") 
    public ResponseEntity<BaseResponseDTO<List<SeatResponse>>> getAvailableSeats(
            @PathVariable("classFlightId") Integer classFlightId) {
        
        try {
            List<SeatResponse> availableSeats = seatService.getAvailableSeatsByClassFlightId(classFlightId);
            
            return ResponseEntity.ok(new BaseResponseDTO<>(
                    HttpStatus.OK.value(),
                    availableSeats.isEmpty() ? "No available seats found" : "Success",
                    new Date(),
                    availableSeats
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




    // Cek semua kursi (termasuk yang booked): Semua role butuh buat nampilin Seat Map (yg booked warna merah/disable)
    @PreAuthorize("hasAnyAuthority('Customer', 'Superadmin', 'FlightAirline')")
    @GetMapping("/all/{classFlightId}") 
    public ResponseEntity<BaseResponseDTO<List<SeatResponse>>> getAllSeatsByClass(
            @PathVariable("classFlightId") Integer classFlightId) {
        
        try {
            List<SeatResponse> allSeats = seatService.getAllSeatsByClassFlightId(classFlightId);
            
            return ResponseEntity.ok(new BaseResponseDTO<>(
                    HttpStatus.OK.value(),
                    allSeats.isEmpty() ? "No seats found for this class" : "Success",
                    new Date(),
                    allSeats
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