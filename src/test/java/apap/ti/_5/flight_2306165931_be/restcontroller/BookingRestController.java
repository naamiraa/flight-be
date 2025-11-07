package apap.ti._5.flight_2306165931_be.restcontroller;

import apap.ti._5.flight_2306165931_be.restdto.request.Booking.BookingCreateRequest;
import apap.ti._5.flight_2306165931_be.restdto.request.Booking.BookingUpdateRequest;
import apap.ti._5.flight_2306165931_be.restdto.request.Booking.PassengerBookingRequest;
import apap.ti._5.flight_2306165931_be.restdto.response.BookingResponse;
import apap.ti._5.flight_2306165931_be.restservice.booking.BookingRestServiceImpl;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class BookingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private BookingRestServiceImpl bookingService;

    private BookingResponse mockBookingResponse;
    private BookingCreateRequest validCreateRequest;
    private BookingUpdateRequest validUpdateRequest;

    @BeforeEach
    void setUp() {
        mockBookingResponse = new BookingResponse();
        mockBookingResponse.setId("B-123");
        mockBookingResponse.setFlightId("GA123");
        mockBookingResponse.setStatus("Unpaid");

        PassengerBookingRequest mockPassengerReq = new PassengerBookingRequest();
        mockPassengerReq.setPassengerId("P1"); 
        mockPassengerReq.setSeatCode("1A"); 
        
        validCreateRequest = new BookingCreateRequest();
        validCreateRequest.setFlightId("GA123"); 
        validCreateRequest.setClassFlightId(1); 
        validCreateRequest.setContactEmail("test@mail.com"); 
        validCreateRequest.setContactPhone("081234567890");
        validCreateRequest.setPassengers(List.of(mockPassengerReq)); 

        validUpdateRequest = new BookingUpdateRequest();
        validUpdateRequest.setClassFlightId(2);
        validUpdateRequest.setContactEmail("update@mail.com"); 
        validUpdateRequest.setContactPhone("089876543210");
        validUpdateRequest.setPassengers(List.of(mockPassengerReq));
    }

    // --- Tes GET /all ---

    @Test
    void testGetAllBookings_Success_DataFound() throws Exception {
        when(bookingService.getAllBookings(any(), any(), any(), any(), any()))
                .thenReturn(List.of(mockBookingResponse));

        mockMvc.perform(get("/api/bookings/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Success"))
                .andExpect(jsonPath("$.data", hasSize(1)));
    }

    @Test
    void testGetAllBookings_Success_NoDataFound() throws Exception {
        when(bookingService.getAllBookings(any(), any(), any(), any(), any()))
                .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/bookings/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("No bookings found"));
    }

    @Test
    void testGetAllBookings_ServiceFailure() throws Exception {
        when(bookingService.getAllBookings(any(), any(), any(), any(), any()))
                .thenThrow(new RuntimeException("Database error"));

        mockMvc.perform(get("/api/bookings/all"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message").value("Database error"));
    }

    // --- Tes GET /{id} ---

    @Test
    void testGetBookingById_Success() throws Exception {
        when(bookingService.getBookingById("B-123")).thenReturn(mockBookingResponse);

        mockMvc.perform(get("/api/bookings/B-123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value("B-123"));
    }

    @Test
    void testGetBookingById_NotFound() throws Exception {
        when(bookingService.getBookingById("NOT-FOUND"))
                .thenThrow(new RuntimeException("Booking not found"));

        mockMvc.perform(get("/api/bookings/NOT-FOUND"))
                .andExpect(status().isNotFound()) 
                .andExpect(jsonPath("$.message").value("Booking not found"));
    }

    // --- Tes POST /create ---

    @Test
    void testCreateBooking_Success() throws Exception {
        when(bookingService.createBooking(any(BookingCreateRequest.class))).thenReturn(mockBookingResponse);

        mockMvc.perform(post("/api/bookings/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validCreateRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Booking created successfully"));
    }

    @Test
    void testCreateBooking_ServiceFailure() throws Exception {

        when(bookingService.createBooking(any(BookingCreateRequest.class)))
                .thenThrow(new RuntimeException("Not enough seats"));

        mockMvc.perform(post("/api/bookings/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validCreateRequest)))
                .andExpect(status().isBadRequest()) // Tes catch block (400)
                .andExpect(jsonPath("$.message").value("Not enough seats"));
    }

    @Test
    void testCreateBooking_ValidationFailure() throws Exception {
        BookingCreateRequest badRequest = new BookingCreateRequest();

        mockMvc.perform(post("/api/bookings/create")
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(badRequest)))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value(400))
        .andExpect(jsonPath("$.message", not(emptyOrNullString())));
         
        // mastiin service.createBooking() gapernah dipanggil
        verify(bookingService, never()).createBooking(any(BookingCreateRequest.class));
    }

    // --- Tes POST /{id}/delete ---

    @Test
    void testCancelBooking_Success() throws Exception {
        doNothing().when(bookingService).cancelBooking("B-123");

        mockMvc.perform(post("/api/bookings/B-123/delete"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Booking cancelled successfully"));
    }

    @Test
    void testCancelBooking_Failure() throws Exception {
        doThrow(new RuntimeException("Booking already cancelled"))
                .when(bookingService).cancelBooking("B-123");

        mockMvc.perform(post("/api/bookings/B-123/delete"))
                .andExpect(status().isBadRequest()) 
                .andExpect(jsonPath("$.message").value("Booking already cancelled"));
    }

    @Test
    void testUpdateBooking_ServiceFailure() throws Exception {
        when(bookingService.updateBooking(eq("B-123"), any(BookingUpdateRequest.class)))
        .thenThrow(new RuntimeException("Booking not found or cannot be updated"));

        mockMvc.perform(put("/api/bookings/B-123/update")
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(validUpdateRequest))) 
        .andExpect(status().isBadRequest()) 
        .andExpect(jsonPath("$.status").value(400))
        .andExpect(jsonPath("$.message").value("Booking not found or cannot be updated"));
    }

    // --- Tes PUT /{id}/update ---

    @Test
    void testUpdateBooking_Success() throws Exception {
        when(bookingService.updateBooking(eq("B-123"), any(BookingUpdateRequest.class)))
                .thenReturn(mockBookingResponse);
        
        mockMvc.perform(put("/api/bookings/B-123/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validUpdateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Booking updated successfully"));
    }

    @Test
    void testUpdateBooking_ValidationFailure() throws Exception {
        BookingUpdateRequest badRequest = new BookingUpdateRequest(); 

        mockMvc.perform(put("/api/bookings/B-123/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(badRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message", not(emptyOrNullString())));
        
        verify(bookingService, never()).updateBooking(anyString(), any());
    }

}