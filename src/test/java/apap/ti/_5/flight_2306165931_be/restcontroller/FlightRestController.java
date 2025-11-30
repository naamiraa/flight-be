package apap.ti._5.flight_2306165931_be.restcontroller;

import apap.ti._5.flight_2306165931_be.restdto.request.Flight.FlightCreateRequest;
import apap.ti._5.flight_2306165931_be.restdto.request.Flight.FlightUpdateRequest;
import apap.ti._5.flight_2306165931_be.restdto.response.BaseResponseDTO;
import apap.ti._5.flight_2306165931_be.restdto.response.ClassFlightResponseDTO;
import apap.ti._5.flight_2306165931_be.restdto.response.FlightDetailResponse;
import apap.ti._5.flight_2306165931_be.restdto.response.FlightResponse;
import apap.ti._5.flight_2306165931_be.restservice.classflight.ClassFlightRestService;
import apap.ti._5.flight_2306165931_be.restservice.flight.FlightRestService;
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
class FlightControllerTest {

    @Mock
    private FlightRestService flightService;

    @Mock
    private ClassFlightRestService classFlightService;

    @Mock
    private BindingResult bindingResult;

    @InjectMocks
    private FlightController flightController;

    private FlightResponse flightResponse;
    private FlightDetailResponse flightDetailResponse;
    private List<FlightResponse> flightList;
    private FlightCreateRequest createRequest;
    private FlightUpdateRequest updateRequest;
    private List<ClassFlightResponseDTO> classList;

    @BeforeEach
    void setUp() {
        flightResponse = FlightResponse.builder()
                .id("flight-1")
                .airlineId("airline-1")
                .airlineName("Garuda Indonesia")
                .airplaneId("airplane-1")
                .airplaneModel("Boeing 737")
                .originAirportCode("CGK")
                .originAirportName("Soekarno-Hatta")
                .destinationAirportCode("DPS")
                .destinationAirportName("Ngurah Rai")
                .departureTime(LocalDateTime.now())
                .arrivalTime(LocalDateTime.now().plusHours(2))
                .status("SCHEDULED")
                .isDeleted(false)
                .build();

        flightDetailResponse = FlightDetailResponse.builder()
                .id("flight-1")
                .airlineId("airline-1")
                .airlineName("Garuda Indonesia")
                .status("SCHEDULED")
                .build();

        ClassFlightResponseDTO classDTO = ClassFlightResponseDTO.builder()
                .id(1)
                .classType("ECONOMY")
                .seatCapacity(100)
                .availableSeats(50)
                .price(BigDecimal.valueOf(1000000))
                .build();

        classList = Arrays.asList(classDTO);
        flightList = Arrays.asList(flightResponse);
        
        createRequest = new FlightCreateRequest();
        updateRequest = new FlightUpdateRequest();
    }

    @Test
    void testGetAllFlights_Success_DataFound() {
        // Arrange
        when(flightService.getAllFlights(null, null, null, null, null, null, null))
                .thenReturn(flightList);

        // Act
        ResponseEntity<BaseResponseDTO<List<FlightResponse>>> response = 
                flightController.getAllFlights(null, null, null, null, null, null, null);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Success", response.getBody().getMessage());
        assertEquals(1, response.getBody().getData().size());
        
        verify(flightService, times(1)).getAllFlights(null, null, null, null, null, null, null);
    }

    @Test
    void testGetAllFlights_Success_NoDataFound() {
        // Arrange
        when(flightService.getAllFlights(null, null, null, null, null, null, null))
                .thenReturn(Collections.emptyList());

        // Act
        ResponseEntity<BaseResponseDTO<List<FlightResponse>>> response = 
                flightController.getAllFlights(null, null, null, null, null, null, null);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("No flights found", response.getBody().getMessage());
        assertTrue(response.getBody().getData().isEmpty());
        
        verify(flightService, times(1)).getAllFlights(null, null, null, null, null, null, null);
    }

    @Test
    void testGetAllFlights_ServiceFailure() {
        // Arrange
        when(flightService.getAllFlights(null, null, null, null, null, null, null))
                .thenThrow(new RuntimeException("Database error"));

        // Act
        ResponseEntity<BaseResponseDTO<List<FlightResponse>>> response = 
                flightController.getAllFlights(null, null, null, null, null, null, null);

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("Database error", response.getBody().getMessage());
        
        verify(flightService, times(1)).getAllFlights(null, null, null, null, null, null, null);
    }

    @Test
    void testGetFlightDetail_Success() {
        // Arrange
        when(flightService.getFlightDetail("flight-1")).thenReturn(flightDetailResponse);

        // Act
        ResponseEntity<BaseResponseDTO<FlightDetailResponse>> response = 
                flightController.getFlightDetail("flight-1");

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Success", response.getBody().getMessage());
        assertNotNull(response.getBody().getData());
        
        verify(flightService, times(1)).getFlightDetail("flight-1");
    }

    @Test
    void testGetFlightDetail_NotFound() {
        // Arrange
        when(flightService.getFlightDetail("invalid-id"))
                .thenThrow(new RuntimeException("Flight not found"));

        // Act
        ResponseEntity<BaseResponseDTO<FlightDetailResponse>> response = 
                flightController.getFlightDetail("invalid-id");

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Flight not found", response.getBody().getMessage());
        
        verify(flightService, times(1)).getFlightDetail("invalid-id");
    }

    @Test
    void testCreateFlight_Success() {
        // Arrange
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(flightService.createFlight(any(FlightCreateRequest.class)))
                .thenReturn(flightResponse);

        // Act
        ResponseEntity<BaseResponseDTO<?>> response = 
                flightController.createFlight(createRequest, bindingResult);

        // Assert
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals("Flight created successfully!", response.getBody().getMessage());
        
        verify(flightService, times(1)).createFlight(any(FlightCreateRequest.class));
    }

    @Test
    void testCreateFlight_ValidationFailure() {
        // Arrange
        FieldError error = new FieldError("flight", "airlineId", "Airline ID is required");
        when(bindingResult.hasFieldErrors()).thenReturn(true);
        when(bindingResult.getFieldErrors()).thenReturn(Collections.singletonList(error));

        // Act
        ResponseEntity<BaseResponseDTO<?>> response = 
                flightController.createFlight(createRequest, bindingResult);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(response.getBody().getMessage().contains("Airline ID is required"));
        
        verify(flightService, never()).createFlight(any(FlightCreateRequest.class));
    }

    @Test
    void testCreateFlight_ServiceFailure() {
        // Arrange
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(flightService.createFlight(any(FlightCreateRequest.class)))
                .thenThrow(new RuntimeException("Airplane not available"));

        // Act
        ResponseEntity<BaseResponseDTO<?>> response = 
                flightController.createFlight(createRequest, bindingResult);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Airplane not available", response.getBody().getMessage());
        
        verify(flightService, times(1)).createFlight(any(FlightCreateRequest.class));
    }

    @Test
    void testGetFlightForUpdate_Success() {
        // Arrange
        when(flightService.getFlightById("flight-1")).thenReturn(flightResponse);

        // Act
        ResponseEntity<BaseResponseDTO<FlightResponse>> response = 
                flightController.getFlightForUpdate("flight-1");

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Success", response.getBody().getMessage());
        
        verify(flightService, times(1)).getFlightById("flight-1");
    }

    @Test
    void testGetFlightForUpdate_NotFound() {
        // Arrange
        when(flightService.getFlightById("invalid-id"))
                .thenThrow(new RuntimeException("Flight not found"));

        // Act
        ResponseEntity<BaseResponseDTO<FlightResponse>> response = 
                flightController.getFlightForUpdate("invalid-id");

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Flight not found", response.getBody().getMessage());
        
        verify(flightService, times(1)).getFlightById("invalid-id");
    }

    @Test
    void testUpdateFlight_Success() {
        // Arrange
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(flightService.updateFlight(anyString(), any(FlightUpdateRequest.class)))
                .thenReturn(flightResponse);

        // Act
        ResponseEntity<BaseResponseDTO<?>> response = 
                flightController.updateFlight("flight-1", updateRequest, bindingResult);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Flight updated successfully", response.getBody().getMessage());
        
        verify(flightService, times(1)).updateFlight(anyString(), any(FlightUpdateRequest.class));
    }

    @Test
    void testUpdateFlight_ValidationFailure() {
        // Arrange
        FieldError error = new FieldError("flight", "departureTime", "Invalid time");
        when(bindingResult.hasFieldErrors()).thenReturn(true);
        when(bindingResult.getFieldErrors()).thenReturn(Collections.singletonList(error));

        // Act
        ResponseEntity<BaseResponseDTO<?>> response = 
                flightController.updateFlight("flight-1", updateRequest, bindingResult);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(response.getBody().getMessage().contains("Invalid time"));
        
        verify(flightService, never()).updateFlight(anyString(), any(FlightUpdateRequest.class));
    }

    @Test
    void testCancelFlight_Success() {
        // Arrange
        doNothing().when(flightService).cancelFlight("flight-1");

        // Act
        ResponseEntity<BaseResponseDTO<Void>> response = 
                flightController.cancelFlight("flight-1");

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Flight cancelled successfully", response.getBody().getMessage());
        
        verify(flightService, times(1)).cancelFlight("flight-1");
    }

    @Test
    void testCancelFlight_Failure() {
        // Arrange
        doThrow(new RuntimeException("Flight has bookings"))
                .when(flightService).cancelFlight("flight-1");

        // Act
        ResponseEntity<BaseResponseDTO<Void>> response = 
                flightController.cancelFlight("flight-1");

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Flight has bookings", response.getBody().getMessage());
        
        verify(flightService, times(1)).cancelFlight("flight-1");
    }

    @Test
    void testGetClassesForFlight_Success_DataFound() {
        // Arrange
        when(classFlightService.getClassesByFlightId("flight-1")).thenReturn(classList);

        // Act
        ResponseEntity<BaseResponseDTO<List<ClassFlightResponseDTO>>> response = 
                flightController.getClassesForFlight("flight-1");

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Success", response.getBody().getMessage());
        assertEquals(1, response.getBody().getData().size());
        
        verify(classFlightService, times(1)).getClassesByFlightId("flight-1");
    }

    @Test
    void testGetClassesForFlight_Success_NoDataFound() {
        // Arrange
        when(classFlightService.getClassesByFlightId("flight-1"))
                .thenReturn(Collections.emptyList());

        // Act
        ResponseEntity<BaseResponseDTO<List<ClassFlightResponseDTO>>> response = 
                flightController.getClassesForFlight("flight-1");

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("No classes found for this flight", response.getBody().getMessage());
        assertTrue(response.getBody().getData().isEmpty());
        
        verify(classFlightService, times(1)).getClassesByFlightId("flight-1");
    }

    @Test
    void testGetClassesForFlight_FlightNotFound() {
        // Arrange
        when(classFlightService.getClassesByFlightId("invalid-id"))
                .thenThrow(new RuntimeException("Flight not found"));

        // Act
        ResponseEntity<BaseResponseDTO<List<ClassFlightResponseDTO>>> response = 
                flightController.getClassesForFlight("invalid-id");

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Flight not found", response.getBody().getMessage());
        
        verify(classFlightService, times(1)).getClassesByFlightId("invalid-id");
    }
}