package apap.ti._5.flight_2306165931_be.restcontroller;

import apap.ti._5.flight_2306165931_be.restdto.request.Passenger.PassengerCreateRequest;
import apap.ti._5.flight_2306165931_be.restdto.response.BaseResponseDTO;
import apap.ti._5.flight_2306165931_be.restdto.response.PassengerResponseDTO;
import apap.ti._5.flight_2306165931_be.restservice.passenger.PassengerRestService;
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

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PassengerControllerTest {

    @Mock
    private PassengerRestService passengerService;

    @Mock
    private BindingResult bindingResult;

    @InjectMocks
    private PassengerController passengerController;

    private PassengerCreateRequest createRequest;
    private PassengerResponseDTO passengerResponse;
    private List<PassengerResponseDTO> passengerList;

    @BeforeEach
    void setUp() {
        createRequest = new PassengerCreateRequest();
        createRequest.setFullName("John Doe");
        createRequest.setBirthDate(LocalDate.of(1990, 1, 1));
        createRequest.setGender(1);
        createRequest.setIdPassport("A1234567");

        passengerResponse = PassengerResponseDTO.builder()
                .id("passenger-1")
                .fullName("John Doe")
                .birthDate(LocalDate.of(1990, 1, 1))
                .gender("Male")
                .idPassport("A1234567")
                .seatCode("1A")
                .build();

        passengerList = Arrays.asList(passengerResponse);
    }

    @Test
    void testCreatePassenger_ValidRequest_ReturnsCreated() {
        // Arrange
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(passengerService.createPassenger(any(PassengerCreateRequest.class)))
                .thenReturn(passengerResponse);

        // Act
        ResponseEntity<BaseResponseDTO<?>> response = 
                passengerController.createPassenger(createRequest, bindingResult);

        // Assert
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.CREATED.value(), response.getBody().getStatus());
        assertEquals("Passenger created", response.getBody().getMessage());
        
        verify(passengerService, times(1)).createPassenger(any(PassengerCreateRequest.class));
    }

    @Test
    void testCreatePassenger_ValidationError_ReturnsBadRequest() {
        // Arrange
        FieldError error1 = new FieldError("passenger", "name", "Name is required");
        FieldError error2 = new FieldError("passenger", "dateOfBirth", "Date of birth is required");
        
        when(bindingResult.hasFieldErrors()).thenReturn(true);
        when(bindingResult.getFieldErrors()).thenReturn(Arrays.asList(error1, error2));

        // Act
        ResponseEntity<BaseResponseDTO<?>> response = 
                passengerController.createPassenger(createRequest, bindingResult);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getBody().getStatus());
        assertTrue(response.getBody().getMessage().contains("Name is required"));
        assertTrue(response.getBody().getMessage().contains("Date of birth is required"));
        assertNull(response.getBody().getData());
        
        verify(passengerService, never()).createPassenger(any(PassengerCreateRequest.class));
    }

    @Test
    void testCreatePassenger_SingleValidationError_ReturnsBadRequest() {
        // Arrange
        FieldError error = new FieldError("passenger", "name", "Name is required");
        
        when(bindingResult.hasFieldErrors()).thenReturn(true);
        when(bindingResult.getFieldErrors()).thenReturn(Collections.singletonList(error));

        // Act
        ResponseEntity<BaseResponseDTO<?>> response = 
                passengerController.createPassenger(createRequest, bindingResult);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Name is required", response.getBody().getMessage());
        
        verify(passengerService, never()).createPassenger(any(PassengerCreateRequest.class));
    }

    @Test
    void testCreatePassenger_ServiceThrowsException_ReturnsBadRequest() {
        // Arrange
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(passengerService.createPassenger(any(PassengerCreateRequest.class)))
                .thenThrow(new RuntimeException("Duplicate passport number"));

        // Act
        ResponseEntity<BaseResponseDTO<?>> response = 
                passengerController.createPassenger(createRequest, bindingResult);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getBody().getStatus());
        assertEquals("Duplicate passport number", response.getBody().getMessage());
        assertNull(response.getBody().getData());
        
        verify(passengerService, times(1)).createPassenger(any(PassengerCreateRequest.class));
    }

    @Test
    void testGetAllPassengers_WithData_ReturnsSuccess() {
        // Arrange
        when(passengerService.getAllPassengers(null)).thenReturn(passengerList);

        // Act
        ResponseEntity<BaseResponseDTO<List<PassengerResponseDTO>>> response = 
                passengerController.getAllPassengers(null);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.OK.value(), response.getBody().getStatus());
        assertEquals("Success", response.getBody().getMessage());
        assertEquals(1, response.getBody().getData().size());
        assertEquals("John Doe", response.getBody().getData().get(0).getFullName());
        
        verify(passengerService, times(1)).getAllPassengers(null);
    }

    @Test
    void testGetAllPassengers_WithSearchParam_ReturnsFiltered() {
        // Arrange
        when(passengerService.getAllPassengers("John")).thenReturn(passengerList);

        // Act
        ResponseEntity<BaseResponseDTO<List<PassengerResponseDTO>>> response = 
                passengerController.getAllPassengers("John");

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Success", response.getBody().getMessage());
        assertEquals(1, response.getBody().getData().size());
        
        verify(passengerService, times(1)).getAllPassengers("John");
    }

    @Test
    void testGetAllPassengers_EmptyList_ReturnsNoPassengersFound() {
        // Arrange
        when(passengerService.getAllPassengers(null)).thenReturn(Collections.emptyList());

        // Act
        ResponseEntity<BaseResponseDTO<List<PassengerResponseDTO>>> response = 
                passengerController.getAllPassengers(null);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("No passengers found", response.getBody().getMessage());
        assertTrue(response.getBody().getData().isEmpty());
        
        verify(passengerService, times(1)).getAllPassengers(null);
    }

    @Test
    void testGetAllPassengers_ServiceThrowsException_ReturnsInternalServerError() {
        // Arrange
        when(passengerService.getAllPassengers(null))
                .thenThrow(new RuntimeException("Database error"));

        // Act
        ResponseEntity<BaseResponseDTO<List<PassengerResponseDTO>>> response = 
                passengerController.getAllPassengers(null);

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), response.getBody().getStatus());
        assertEquals("Database error", response.getBody().getMessage());
        assertNull(response.getBody().getData());
        
        verify(passengerService, times(1)).getAllPassengers(null);
    }
}