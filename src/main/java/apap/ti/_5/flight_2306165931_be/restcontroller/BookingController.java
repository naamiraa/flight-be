package apap.ti._5.flight_2306165931_be.restcontroller;

import apap.ti._5.flight_2306165931_be.restdto.request.Booking.BookingCreateRequest;
import apap.ti._5.flight_2306165931_be.restdto.request.Booking.BookingUpdateRequest;
import apap.ti._5.flight_2306165931_be.restdto.response.BaseResponseDTO;
import apap.ti._5.flight_2306165931_be.restdto.response.BookingResponse;
import apap.ti._5.flight_2306165931_be.restservice.booking.BookingRestServiceImpl;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;

import org.springframework.security.core.Authentication;


import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {
    
    private final BookingRestServiceImpl bookingService;
   

    // PBI-BE-F12: Get All Bookings
    @PreAuthorize("hasAnyAuthority('Customer', 'Superadmin', 'FlightAirline')")
    @GetMapping("/all")
    public ResponseEntity<BaseResponseDTO<List<BookingResponse>>> getAllBookings(
            @RequestParam(required = false) String flightNumber,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) Boolean isDeleted,
            @RequestParam(required = false) String search) {
        
        try {
            List<BookingResponse> bookings = bookingService.getAllBookings(
                flightNumber, status, email, isDeleted, search
            );
            
            return ResponseEntity.ok(new BaseResponseDTO<>(
                    HttpStatus.OK.value(),
                    bookings.isEmpty() ? "No bookings found" : "Success",
                    new Date(),
                    bookings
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




    // PBI-BE-F14: Detail Booking
    @PreAuthorize("hasAnyAuthority('Customer', 'Superadmin')")
    @GetMapping("/{id}")
    public ResponseEntity<BaseResponseDTO<BookingResponse>> getBookingById(@PathVariable String id) {
        try {
            BookingResponse booking = bookingService.getBookingById(id);
            return ResponseEntity.ok(new BaseResponseDTO<>(
                    HttpStatus.OK.value(),
                    "Success",
                    new Date(),
                    booking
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
    

    // PBI-BE-F13: Create Booking
    // FlightAirline TIDAK BOLEH booking tiket sendiri di PBI ini, cuma Customer & Superadmin
    @PreAuthorize("hasAnyAuthority('Customer', 'Superadmin')")
    @PostMapping("/create")
    public ResponseEntity<BaseResponseDTO<?>> createBooking( 
            @Valid @RequestBody BookingCreateRequest request,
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
            BookingResponse booking = bookingService.createBooking(request);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new BaseResponseDTO<BookingResponse>(
                            HttpStatus.CREATED.value(),
                            "Booking created successfully",
                            new Date(),
                            booking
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
        

    // PBI-BE-F16: Cancel Booking
    @PreAuthorize("hasAnyAuthority('Customer', 'Superadmin')")
    @PostMapping("/{id}/delete")
        public ResponseEntity<BaseResponseDTO<Void>> cancelBooking(@PathVariable("id") String id) {
            try {
                bookingService.cancelBooking(id);
                return ResponseEntity.ok(new BaseResponseDTO<>(
                        HttpStatus.OK.value(), 
                        "Booking cancelled successfully", 
                        new Date(), 
                        null));
            } catch (RuntimeException e) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(new BaseResponseDTO<>(
                                HttpStatus.BAD_REQUEST.value(), 
                                e.getMessage(), 
                                new Date(), 
                                null));
            }
    }




    // PBI-BE-F15: Update Booking
    @PreAuthorize("hasAnyAuthority('Customer', 'Superadmin')")
    @PutMapping("/{id}/update")
    public ResponseEntity<BaseResponseDTO<?>> updateBooking(
            @PathVariable("id") String id,
            @Valid @RequestBody BookingUpdateRequest request,
            BindingResult bindingResult) {

        if (bindingResult.hasFieldErrors()) {
            StringBuilder errorMessages = new StringBuilder();
            for (FieldError error : bindingResult.getFieldErrors()) {
                errorMessages.append(error.getDefaultMessage()).append("; ");
            }
            String message = errorMessages.substring(0, errorMessages.length() - 2);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new BaseResponseDTO<>(HttpStatus.BAD_REQUEST.value(), message, new Date(), null));
        }

        try {
            BookingResponse booking = bookingService.updateBooking(id, request);
            return ResponseEntity.ok(new BaseResponseDTO<>(
                    HttpStatus.OK.value(), 
                    "Booking updated successfully", 
                    new Date(), 
                    booking));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new BaseResponseDTO<>(
                            HttpStatus.BAD_REQUEST.value(), 
                            e.getMessage(), 
                            new Date(), 
                            null));
        }
    }


    // === INTERNAL CALLBACK ENDPOINT ===
    // Endpoint ini dipanggil oleh BillService ketika pembayaran lunas
    @PreAuthorize("permitAll()") 
    @PutMapping("/{bookingId}/payment-success")
    public ResponseEntity<BaseResponseDTO<String>> confirmPayment(@PathVariable String bookingId) {
        try {
            // Panggil service untuk update status booking jadi PAID
            bookingService.updateStatusToPaid(bookingId);
            
            return ResponseEntity.ok(new BaseResponseDTO<>(
                    HttpStatus.OK.value(),
                    "Booking payment status updated to PAID",
                    new Date(),
                    null
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new BaseResponseDTO<>(
                    HttpStatus.BAD_REQUEST.value(),
                    e.getMessage(),
                    new Date(),
                    null
            ));
        }
    }
}