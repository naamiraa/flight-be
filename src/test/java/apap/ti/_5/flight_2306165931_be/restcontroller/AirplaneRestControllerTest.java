package apap.ti._5.flight_2306165931_be.restcontroller;

import apap.ti._5.flight_2306165931_be.restdto.request.Airplane.AirplaneCreateRequest;
import apap.ti._5.flight_2306165931_be.restdto.response.AirplaneResponse;
import apap.ti._5.flight_2306165931_be.restdto.response.BaseResponseDTO;
import apap.ti._5.flight_2306165931_be.restservice.airplane.AirplaneRestService;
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

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AirplaneControllerTest {

    @Mock
    private AirplaneRestService airplaneService;

    @Mock
    private BindingResult bindingResult;

    @InjectMocks
    private AirplaneController airplaneController;

    private AirplaneResponse airplaneResponse;
    private List<AirplaneResponse> airplaneList;
    private AirplaneCreateRequest createRequest;

    @BeforeEach
    void setUp() {
        airplaneResponse = AirplaneResponse.builder()
                .id("airplane-1")
                .airlineId("airline-1")
                .airlineName("Garuda Indonesia")
                .model("Boeing 737")
                .seatCapacity(180)
                .manufactureYear(2020)
                .status("ACTIVE")
                .isDeleted(false)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        airplaneList = Arrays.asList(airplaneResponse);

        createRequest = new AirplaneCreateRequest();
        createRequest.setAirlineId("airline-1");
        createRequest.setModel("Boeing 737");
        createRequest.setSeatCapacity(180);
        createRequest.setManufactureYear(2020);
    }

    @Test
    void testGetAllAirplanes_Success_DataFound() {
        // Arrange
        when(airplaneService.getAllAirplanes(null, null, null, null))
                .thenReturn(airplaneList);

        // Act
        ResponseEntity<BaseResponseDTO<List<AirplaneResponse>>> response = 
                airplaneController.getAllAirplanes(null, null, null, null);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.OK.value(), response.getBody().getStatus());
        assertEquals("Success", response.getBody().getMessage());
        assertEquals(1, response.getBody().getData().size());
        
        verify(airplaneService, times(1)).getAllAirplanes(null, null, null, null);
    }

    @Test
    void testGetAllAirplanes_Success_NoDataFound() {
        // Arrange
        when(airplaneService.getAllAirplanes(null, null, null, null))
                .thenReturn(Collections.emptyList());

        // Act
        ResponseEntity<BaseResponseDTO<List<AirplaneResponse>>> response = 
                airplaneController.getAllAirplanes(null, null, null, null);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("No Airplane Found", response.getBody().getMessage());
        assertTrue(response.getBody().getData().isEmpty());
        
        verify(airplaneService, times(1)).getAllAirplanes(null, null, null, null);
    }

    @Test
    void testGetAllAirplanes_WithFilters_ShouldPassParamsToService() {
        // Arrange
        when(airplaneService.getAllAirplanes("airline-1", "Boeing", 2020, false))
                .thenReturn(airplaneList);

        // Act
        ResponseEntity<BaseResponseDTO<List<AirplaneResponse>>> response = 
                airplaneController.getAllAirplanes("airline-1", "Boeing", 2020, false);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(airplaneService, times(1)).getAllAirplanes("airline-1", "Boeing", 2020, false);
    }

    @Test
    void testGetAirplaneById_Success() {
        // Arrange
        when(airplaneService.getAirplaneById("airplane-1")).thenReturn(airplaneResponse);

        // Act
        ResponseEntity<BaseResponseDTO<AirplaneResponse>> response = 
                airplaneController.getAirplaneById("airplane-1");

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Success", response.getBody().getMessage());
        assertEquals("airplane-1", response.getBody().getData().getId());
        
        verify(airplaneService, times(1)).getAirplaneById("airplane-1");
    }

    @Test
    void testGetAirplaneById_NotFound() {
        // Arrange
        when(airplaneService.getAirplaneById("invalid-id"))
                .thenThrow(new RuntimeException("Airplane not found"));

        // Act
        ResponseEntity<BaseResponseDTO<AirplaneResponse>> response = 
                airplaneController.getAirplaneById("invalid-id");

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.NOT_FOUND.value(), response.getBody().getStatus());
        assertEquals("Airplane not found", response.getBody().getMessage());
        assertNull(response.getBody().getData());
        
        verify(airplaneService, times(1)).getAirplaneById("invalid-id");
    }

    @Test
    void testCreateAirplane_Success() {
        // Arrange
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(airplaneService.createAirplane(any(AirplaneCreateRequest.class)))
                .thenReturn(airplaneResponse);

        // Act
        ResponseEntity<BaseResponseDTO<?>> response = 
                airplaneController.createAirplane(createRequest, bindingResult);

        // Assert
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.CREATED.value(), response.getBody().getStatus());
        assertEquals("Airplane registered successfully!", response.getBody().getMessage());
        
        verify(airplaneService, times(1)).createAirplane(any(AirplaneCreateRequest.class));
    }

    @Test
    void testCreateAirplane_ValidationFailure() {
        // Arrange
        FieldError error = new FieldError("airplane", "model", "Model is required");
        when(bindingResult.hasFieldErrors()).thenReturn(true);
        when(bindingResult.getFieldErrors()).thenReturn(Collections.singletonList(error));

        // Act
        ResponseEntity<BaseResponseDTO<?>> response = 
                airplaneController.createAirplane(createRequest, bindingResult);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getBody().getStatus());
        assertTrue(response.getBody().getMessage().contains("Model is required"));
        
        verify(airplaneService, never()).createAirplane(any(AirplaneCreateRequest.class));
    }

    @Test
    void testCreateAirplane_ServiceFailure() {
        // Arrange
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(airplaneService.createAirplane(any(AirplaneCreateRequest.class)))
                .thenThrow(new RuntimeException("Airline not found"));

        // Act
        ResponseEntity<BaseResponseDTO<?>> response = 
                airplaneController.createAirplane(createRequest, bindingResult);

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Airline not found", response.getBody().getMessage());
        
        verify(airplaneService, times(1)).createAirplane(any(AirplaneCreateRequest.class));
    }

    @Test
    void testDeleteAirplane_Success() {
        // Arrange
        doNothing().when(airplaneService).deleteAirplane("airplane-1");

        // Act
        ResponseEntity<BaseResponseDTO<Void>> response = 
                airplaneController.deleteAirplane("airplane-1");

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Airplane deactivated successfully!", response.getBody().getMessage());
        
        verify(airplaneService, times(1)).deleteAirplane("airplane-1");
    }

    @Test
    void testDeleteAirplane_Failure() {
        // Arrange
        doThrow(new RuntimeException("Airplane not found"))
                .when(airplaneService).deleteAirplane("invalid-id");

        // Act
        ResponseEntity<BaseResponseDTO<Void>> response = 
                airplaneController.deleteAirplane("invalid-id");

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Airplane not found", response.getBody().getMessage());
        
        verify(airplaneService, times(1)).deleteAirplane("invalid-id");
    }

    @Test
    void testActivateAirplane_Success() {
        // Arrange
        doNothing().when(airplaneService).activateAirplane("airplane-1");

        // Act
        ResponseEntity<BaseResponseDTO<Void>> response = 
                airplaneController.activateAirplane("airplane-1");

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Airplane activated successfully!", response.getBody().getMessage());
        
        verify(airplaneService, times(1)).activateAirplane("airplane-1");
    }

    @Test
    void testActivateAirplane_Failure() {
        // Arrange
        doThrow(new RuntimeException("Airplane not found"))
                .when(airplaneService).activateAirplane("invalid-id");

        // Act
        ResponseEntity<BaseResponseDTO<Void>> response = 
                airplaneController.activateAirplane("invalid-id");

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Airplane not found", response.getBody().getMessage());
        
        verify(airplaneService, times(1)).activateAirplane("invalid-id");
    }
}