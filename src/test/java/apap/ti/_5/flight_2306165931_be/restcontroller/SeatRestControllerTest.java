package apap.ti._5.flight_2306165931_be.restcontroller;

import apap.ti._5.flight_2306165931_be.restdto.response.BaseResponseDTO;
import apap.ti._5.flight_2306165931_be.restdto.response.SeatResponse;
import apap.ti._5.flight_2306165931_be.restservice.seat.SeatRestService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SeatControllerTest {

    @Mock
    private SeatRestService seatService;

    @InjectMocks
    private SeatController seatController;

    private List<SeatResponse> availableSeats;
    private List<SeatResponse> allSeats;
    private SeatResponse availableSeat;
    private SeatResponse bookedSeat;

    @BeforeEach
    void setUp() {
        availableSeat = SeatResponse.builder()
                .id(1)
                .seatCode("1A")
                .isBooked(false)
                .classFlightId(1)
                .build();

        bookedSeat = SeatResponse.builder()
                .id(2)
                .seatCode("1B")
                .isBooked(true)
                .classFlightId(1)
                .build();

        availableSeats = Arrays.asList(availableSeat);
        allSeats = Arrays.asList(availableSeat, bookedSeat);
    }

    @Test
    void testGetAvailableSeats_WithData_ReturnsSuccess() {
        // Arrange
        when(seatService.getAvailableSeatsByClassFlightId(1)).thenReturn(availableSeats);

        // Act
        ResponseEntity<BaseResponseDTO<List<SeatResponse>>> response = 
                seatController.getAvailableSeats(1);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.OK.value(), response.getBody().getStatus());
        assertEquals("Success", response.getBody().getMessage());
        assertEquals(1, response.getBody().getData().size());
        assertEquals("1A", response.getBody().getData().get(0).getSeatCode());
        assertFalse(response.getBody().getData().get(0).getIsBooked());
        
        verify(seatService, times(1)).getAvailableSeatsByClassFlightId(1);
    }

    @Test
    void testGetAvailableSeats_NoSeats_ReturnsNoSeatsFound() {
        // Arrange
        when(seatService.getAvailableSeatsByClassFlightId(1)).thenReturn(Collections.emptyList());

        // Act
        ResponseEntity<BaseResponseDTO<List<SeatResponse>>> response = 
                seatController.getAvailableSeats(1);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("No available seats found", response.getBody().getMessage());
        assertTrue(response.getBody().getData().isEmpty());
        
        verify(seatService, times(1)).getAvailableSeatsByClassFlightId(1);
    }

    @Test
    void testGetAvailableSeats_ServiceThrowsException_ReturnsInternalServerError() {
        // Arrange
        when(seatService.getAvailableSeatsByClassFlightId(anyInt()))
                .thenThrow(new RuntimeException("Database error"));

        // Act
        ResponseEntity<BaseResponseDTO<List<SeatResponse>>> response = 
                seatController.getAvailableSeats(1);

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), response.getBody().getStatus());
        assertEquals("Database error", response.getBody().getMessage());
        assertNull(response.getBody().getData());
        
        verify(seatService, times(1)).getAvailableSeatsByClassFlightId(1);
    }

    @Test
    void testGetAvailableSeats_MultipleSeats_ReturnsAll() {
        // Arrange
        SeatResponse seat2 = SeatResponse.builder()
                .id(3)
                .seatCode("2A")
                .isBooked(false)
                .classFlightId(1)
                .build();
        
        List<SeatResponse> multipleSeats = Arrays.asList(availableSeat, seat2);
        when(seatService.getAvailableSeatsByClassFlightId(1)).thenReturn(multipleSeats);

        // Act
        ResponseEntity<BaseResponseDTO<List<SeatResponse>>> response = 
                seatController.getAvailableSeats(1);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(2, response.getBody().getData().size());
        
        verify(seatService, times(1)).getAvailableSeatsByClassFlightId(1);
    }

    @Test
    void testGetAllSeatsByClass_WithData_ReturnsSuccess() {
        // Arrange
        when(seatService.getAllSeatsByClassFlightId(1)).thenReturn(allSeats);

        // Act
        ResponseEntity<BaseResponseDTO<List<SeatResponse>>> response = 
                seatController.getAllSeatsByClass(1);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.OK.value(), response.getBody().getStatus());
        assertEquals("Success", response.getBody().getMessage());
        assertEquals(2, response.getBody().getData().size());
        assertEquals("1A", response.getBody().getData().get(0).getSeatCode());
        assertEquals("1B", response.getBody().getData().get(1).getSeatCode());
        
        verify(seatService, times(1)).getAllSeatsByClassFlightId(1);
    }

    @Test
    void testGetAllSeatsByClass_NoSeats_ReturnsNoSeatsFound() {
        // Arrange
        when(seatService.getAllSeatsByClassFlightId(1)).thenReturn(Collections.emptyList());

        // Act
        ResponseEntity<BaseResponseDTO<List<SeatResponse>>> response = 
                seatController.getAllSeatsByClass(1);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("No seats found for this class", response.getBody().getMessage());
        assertTrue(response.getBody().getData().isEmpty());
        
        verify(seatService, times(1)).getAllSeatsByClassFlightId(1);
    }

    @Test
    void testGetAllSeatsByClass_ServiceThrowsException_ReturnsInternalServerError() {
        // Arrange
        when(seatService.getAllSeatsByClassFlightId(anyInt()))
                .thenThrow(new RuntimeException("Class not found"));

        // Act
        ResponseEntity<BaseResponseDTO<List<SeatResponse>>> response = 
                seatController.getAllSeatsByClass(1);

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), response.getBody().getStatus());
        assertEquals("Class not found", response.getBody().getMessage());
        assertNull(response.getBody().getData());
        
        verify(seatService, times(1)).getAllSeatsByClassFlightId(1);
    }

    @Test
    void testGetAllSeatsByClass_MixedAvailability_ReturnsAll() {
        // Arrange
        when(seatService.getAllSeatsByClassFlightId(1)).thenReturn(allSeats);

        // Act
        ResponseEntity<BaseResponseDTO<List<SeatResponse>>> response = 
                seatController.getAllSeatsByClass(1);

        // Assert
        assertEquals(2, response.getBody().getData().size());
        assertFalse(response.getBody().getData().get(0).getIsBooked());
        assertTrue(response.getBody().getData().get(1).getIsBooked());
        
        verify(seatService, times(1)).getAllSeatsByClassFlightId(1);
    }
}