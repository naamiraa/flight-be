package apap.ti._5.flight_2306165931_be.restcontroller;

import apap.ti._5.flight_2306165931_be.restdto.response.BaseResponseDTO;
import apap.ti._5.flight_2306165931_be.restdto.response.stats.BookingStatsResponse;
import apap.ti._5.flight_2306165931_be.restservice.booking.BookingRestService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Date;

@RestController
@RequestMapping("/api/statistics")
@RequiredArgsConstructor
public class StatisticsController {

    private final BookingRestService bookingService;


    // PBI-BE-F17: Booking Periodic Statistic
    // cust gabisa akses.
    @PreAuthorize("hasAnyAuthority('Superadmin', 'FlightAirline')")
    @GetMapping("/booking")
    public ResponseEntity<BaseResponseDTO<BookingStatsResponse>> getBookingStatistics(
            @RequestParam(required = false) Integer month,
            @RequestParam(required = false) Integer year) {
        
        try {
            BookingStatsResponse stats = bookingService.getBookingStats(month, year);
            return ResponseEntity.ok(new BaseResponseDTO<>(
                    HttpStatus.OK.value(), 
                    "Success", 
                    new Date(), 
                    stats));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new BaseResponseDTO<>(
                            HttpStatus.INTERNAL_SERVER_ERROR.value(), 
                            e.getMessage(), 
                            new Date(), 
                            null));
        }
    }
}
