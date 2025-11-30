package apap.ti._5.flight_2306165931_be.restcontroller;

import apap.ti._5.flight_2306165931_be.restdto.request.Booking.BookingCreateRequest;
import apap.ti._5.flight_2306165931_be.restdto.request.Booking.BookingUpdateRequest;
import apap.ti._5.flight_2306165931_be.restdto.response.BaseResponseDTO;
import apap.ti._5.flight_2306165931_be.restdto.response.BookingResponse;
import apap.ti._5.flight_2306165931_be.restservice.booking.BookingRestServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingControllerTest {

    @Mock
    private BookingRestServiceImpl bookingService;

    @Mock
    private BindingResult bindingResult;

    @InjectMocks
    private BookingController bookingController;

    private BookingResponse bookingResponse;
    private List<BookingResponse> bookingList;
    private BookingCreateRequest createRequest;
    private BookingUpdateRequest updateRequest;

    @BeforeEach
    void setUp() {
        bookingResponse = BookingResponse.builder()
                .id("booking-1")
                .flightId("flight-1")
                .flightNumber("GA-123")
                .originAirportCode("CGK")
                .destinationAirportCode("DPS")
                .classType("ECONOMY")
                .contactEmail("test@example.com")
                .contactPhone("081234567890")
                .passengerCount(2)
                .status("PENDING")
                .totalPrice(BigDecimal.valueOf(2000000))
                .departureTime(LocalDateTime.now())
                .arrivalTime(LocalDateTime.now().plusHours(2))
                .createdAt(LocalDateTime.now())
                .build();

        bookingList = Arrays.asList(bookingResponse);

        createRequest = new BookingCreateRequest();
        updateRequest = new BookingUpdateRequest();
    }

    @Test
    void testGetAllBookings_Success_DataFound() {
        // Arrange
        when(bookingService.getAllBookings(null, null, null, null, null))
                .thenReturn(bookingList);

        // Act
        ResponseEntity<BaseResponseDTO<List<BookingResponse>>> response = 
                bookingController.getAllBookings(null, null, null, null, null);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Success", response.getBody().getMessage());
        assertEquals(1, response.getBody().getData().size());
        
        verify(bookingService, times(1)).getAllBookings(null, null, null, null, null);
    }

    @Test
    void testGetAllBookings_Success_NoDataFound() {
        // Arrange
        when(bookingService.getAllBookings(null, null, null, null, null))
                .thenReturn(Collections.emptyList());

        // Act
        ResponseEntity<BaseResponseDTO<List<BookingResponse>>> response = 
                bookingController.getAllBookings(null, null, null, null, null);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("No bookings found", response.getBody().getMessage());
        assertTrue(response.getBody().getData().isEmpty());
        
        verify(bookingService, times(1)).getAllBookings(null, null, null, null, null);
    }

    @Test
    void testGetAllBookings_ServiceFailure() {
        // Arrange
        when(bookingService.getAllBookings(null, null, null, null, null))
                .thenThrow(new RuntimeException("Database error"));

        // Act
        ResponseEntity<BaseResponseDTO<List<BookingResponse>>> response = 
                bookingController.getAllBookings(null, null, null, null, null);

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("Database error", response.getBody().getMessage());
        
        verify(bookingService, times(1)).getAllBookings(null, null, null, null, null);
    }

    @Test
    void testGetBookingById_Success() {
        // Arrange
        when(bookingService.getBookingById("booking-1")).thenReturn(bookingResponse);

        // Act
        ResponseEntity<BaseResponseDTO<BookingResponse>> response = 
                bookingController.getBookingById("booking-1");

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Success", response.getBody().getMessage());
        
        verify(bookingService, times(1)).getBookingById("booking-1");
    }

    @Test
    void testGetBookingById_NotFound() {
        // Arrange
        when(bookingService.getBookingById("invalid-id"))
                .thenThrow(new RuntimeException("Booking not found"));

        // Act
        ResponseEntity<BaseResponseDTO<BookingResponse>> response = 
                bookingController.getBookingById("invalid-id");

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Booking not found", response.getBody().getMessage());
        
        verify(bookingService, times(1)).getBookingById("invalid-id");
    }

    @Test
    void testCreateBooking_Success() {
        // Arrange
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(bookingService.createBooking(any(BookingCreateRequest.class)))
                .thenReturn(bookingResponse);

        // Act
        ResponseEntity<BaseResponseDTO<?>> response = 
                bookingController.createBooking(createRequest, bindingResult);

        // Assert
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals("Booking created successfully", response.getBody().getMessage());
        
        verify(bookingService, times(1)).createBooking(any(BookingCreateRequest.class));
    }

    @Test
    void testCreateBooking_ValidationFailure() {
        // Arrange
        FieldError error = new FieldError("booking", "flightId", "Flight ID is required");
        when(bindingResult.hasFieldErrors()).thenReturn(true);
        when(bindingResult.getFieldErrors()).thenReturn(Collections.singletonList(error));

        // Act
        ResponseEntity<BaseResponseDTO<?>> response = 
                bookingController.createBooking(createRequest, bindingResult);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(response.getBody().getMessage().contains("Flight ID is required"));
        
        verify(bookingService, never()).createBooking(any(BookingCreateRequest.class));
    }

    @Test
    void testCreateBooking_ServiceFailure() {
        // Arrange
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(bookingService.createBooking(any(BookingCreateRequest.class)))
                .thenThrow(new RuntimeException("Flight is full"));

        // Act
        ResponseEntity<BaseResponseDTO<?>> response = 
                bookingController.createBooking(createRequest, bindingResult);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Flight is full", response.getBody().getMessage());
        
        verify(bookingService, times(1)).createBooking(any(BookingCreateRequest.class));
    }

    @Test
    void testCancelBooking_Success() {
        // Arrange
        doNothing().when(bookingService).cancelBooking("booking-1");

        // Act
        ResponseEntity<BaseResponseDTO<Void>> response = 
                bookingController.cancelBooking("booking-1");

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Booking cancelled successfully", response.getBody().getMessage());
        
        verify(bookingService, times(1)).cancelBooking("booking-1");
    }

    @Test
    void testCancelBooking_Failure() {
        // Arrange
        doThrow(new RuntimeException("Booking already cancelled"))
                .when(bookingService).cancelBooking("booking-1");

        // Act
        ResponseEntity<BaseResponseDTO<Void>> response = 
                bookingController.cancelBooking("booking-1");

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Booking already cancelled", response.getBody().getMessage());
        
        verify(bookingService, times(1)).cancelBooking("booking-1");
    }

    @Test
    void testUpdateBooking_Success() {
        // Arrange
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(bookingService.updateBooking(anyString(), any(BookingUpdateRequest.class)))
                .thenReturn(bookingResponse);

        // Act
        ResponseEntity<BaseResponseDTO<?>> response = 
                bookingController.updateBooking("booking-1", updateRequest, bindingResult);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Booking updated successfully", response.getBody().getMessage());
        
        verify(bookingService, times(1)).updateBooking(anyString(), any(BookingUpdateRequest.class));
    }

    @Test
    void testUpdateBooking_ServiceFailure() {
        // Arrange
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(bookingService.updateBooking(anyString(), any(BookingUpdateRequest.class)))
                .thenThrow(new RuntimeException("Booking not found"));

        // Act
        ResponseEntity<BaseResponseDTO<?>> response = 
                bookingController.updateBooking("invalid-id", updateRequest, bindingResult);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Booking not found", response.getBody().getMessage());
        
        verify(bookingService, times(1)).updateBooking(anyString(), any(BookingUpdateRequest.class));
    }

    @Test
    void testUpdateBooking_ValidationFailure() {
        // Arrange
        FieldError error = new FieldError("booking", "contactEmail", "Invalid email");
        when(bindingResult.hasFieldErrors()).thenReturn(true);
        when(bindingResult.getFieldErrors()).thenReturn(Collections.singletonList(error));

        // Act
        ResponseEntity<BaseResponseDTO<?>> response = 
                bookingController.updateBooking("booking-1", updateRequest, bindingResult);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(response.getBody().getMessage().contains("Invalid email"));
        
        verify(bookingService, never()).updateBooking(anyString(), any(BookingUpdateRequest.class));
    }

    @Test
    void testConfirmPayment_Success() {
        // Arrange
        doNothing().when(bookingService).updateStatusToPaid("booking-1");

        // Act
        ResponseEntity<BaseResponseDTO<String>> response = 
                bookingController.confirmPayment("booking-1");

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Booking payment status updated to PAID", response.getBody().getMessage());
        
        verify(bookingService, times(1)).updateStatusToPaid("booking-1");
    }
}