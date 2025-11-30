package apap.ti._5.flight_2306165931_be.restcontroller;

import apap.ti._5.flight_2306165931_be.restdto.response.AirlineResponse;
import apap.ti._5.flight_2306165931_be.restdto.response.BaseResponseDTO;
import apap.ti._5.flight_2306165931_be.restservice.airline.AirlineRestService;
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
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AirlineControllerTest {

    @Mock
    private AirlineRestService airlineService;

    @InjectMocks
    private AirlineController airlineController;

    private AirlineResponse airlineResponse1;
    private AirlineResponse airlineResponse2;
    private List<AirlineResponse> mockList;

    @BeforeEach
    void setUp() {
        airlineResponse1 = AirlineResponse.builder()
                .id("airline-1")
                .name("Garuda Indonesia")
                .country("Indonesia")
                .build();

        airlineResponse2 = AirlineResponse.builder()
                .id("airline-2")
                .name("Lion Air")
                .country("Indonesia")
                .build();

        mockList = Arrays.asList(airlineResponse1, airlineResponse2);
    }

    @Test
    void testGetAllAirlines_WithData_ReturnsSuccess() {
        // Arrange
        when(airlineService.getAllAirlines()).thenReturn(mockList);

        // Act
        ResponseEntity<BaseResponseDTO<List<AirlineResponse>>> response = 
                airlineController.getAllAirlines();

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.OK.value(), response.getBody().getStatus());
        assertEquals("Success", response.getBody().getMessage());
        assertEquals(2, response.getBody().getData().size());
        assertEquals("Garuda Indonesia", response.getBody().getData().get(0).getName());
        assertEquals("Lion Air", response.getBody().getData().get(1).getName());
        
        verify(airlineService, times(1)).getAllAirlines();
    }

    @Test
    void testGetAllAirlines_EmptyList_ReturnsNoAirlineFound() {
        // Arrange
        when(airlineService.getAllAirlines()).thenReturn(Collections.emptyList());

        // Act
        ResponseEntity<BaseResponseDTO<List<AirlineResponse>>> response = 
                airlineController.getAllAirlines();

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.OK.value(), response.getBody().getStatus());
        assertEquals("No Airline Found", response.getBody().getMessage());
        assertTrue(response.getBody().getData().isEmpty());
        
        verify(airlineService, times(1)).getAllAirlines();
    }

    @Test
    void testGetAllAirlines_MultipleAirlines_ReturnsSuccess() {
        // Arrange
        AirlineResponse airline3 = AirlineResponse.builder()
                .id("airline-3")
                .name("AirAsia")
                .country("Malaysia")
                .build();
        
        List<AirlineResponse> multipleAirlines = Arrays.asList(airlineResponse1, airlineResponse2, airline3);
        when(airlineService.getAllAirlines()).thenReturn(multipleAirlines);

        // Act
        ResponseEntity<BaseResponseDTO<List<AirlineResponse>>> response = 
                airlineController.getAllAirlines();

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Success", response.getBody().getMessage());
        assertEquals(3, response.getBody().getData().size());
        
        verify(airlineService, times(1)).getAllAirlines();
    }

    @Test
    void testDeactivateAirline_ValidId_ReturnsSuccess() {
        // Arrange
        String airlineId = "airline-1";
        doNothing().when(airlineService).deactivateAirline(airlineId);

        // Act
        ResponseEntity<?> response = airlineController.deactivateAirline(airlineId);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Airline berhasil dinonaktifkan", response.getBody());
        
        verify(airlineService, times(1)).deactivateAirline(airlineId);
    }

    @Test
    void testDeactivateAirline_ServiceThrowsException_PropagatesException() {
        // Arrange
        String airlineId = "invalid-id";
        doThrow(new RuntimeException("Airline not found"))
                .when(airlineService).deactivateAirline(airlineId);

        // Act & Assert
        assertThrows(RuntimeException.class, () -> {
            airlineController.deactivateAirline(airlineId);
        });
        
        verify(airlineService, times(1)).deactivateAirline(airlineId);
    }

    @Test
    void testDeactivateAirline_NullId_CallsService() {
        // Arrange
        doNothing().when(airlineService).deactivateAirline(null);

        // Act
        ResponseEntity<?> response = airlineController.deactivateAirline(null);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(airlineService, times(1)).deactivateAirline(null);
    }
}