package apap.ti._5.flight_2306165931_be.restservice;

import apap.ti._5.flight_2306165931_be.model.Airline;
import apap.ti._5.flight_2306165931_be.model.Airplane;
import apap.ti._5.flight_2306165931_be.repository.AirlineRepository;
import apap.ti._5.flight_2306165931_be.restdto.response.AirlineResponse;
import apap.ti._5.flight_2306165931_be.restservice.airline.AirlineRestServiceImpl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AirlineRestServiceImplTest {

    @Mock
    private AirlineRepository airlineRepository;

    @InjectMocks
    private AirlineRestServiceImpl airlineService;

    private Airline airline1;
    private Airline airline2;
    private Airplane airplane1;
    private Airplane airplane2;

    @BeforeEach
    void setUp() {
        airplane1 = Airplane.builder()
                .id("plane-1")
                .model("Boeing 737")
                .isDeleted(false)
                .build();

        airplane2 = Airplane.builder()
                .id("plane-2")
                .model("Airbus A320")
                .isDeleted(false)
                .build();

        airline1 = Airline.builder()
                .id("airline-1")
                .name("Garuda Indonesia")
                .country("Indonesia")
                .isDeleted(false)
                .airplanes(new ArrayList<>(Arrays.asList(airplane1)))
                .build();

        airline2 = Airline.builder()
                .id("airline-2")
                .name("Singapore Airlines")
                .country("Singapore")
                .isDeleted(true) // Deleted airline
                .airplanes(new ArrayList<>(Arrays.asList(airplane2)))
                .build();
    }

    @Test
    void testGetAllAirlines_ReturnsAllAirlines() {
        // Arrange
        when(airlineRepository.findAll()).thenReturn(Arrays.asList(airline1, airline2));
        when(airlineRepository.saveAll(any())).thenReturn(Arrays.asList(airline1, airline2));

        // Act
        List<AirlineResponse> result = airlineService.getAllAirlines();

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Garuda Indonesia", result.get(0).getName());
        assertEquals("Singapore Airlines", result.get(1).getName());
        verify(airlineRepository, times(1)).findAll();
        verify(airlineRepository, times(1)).saveAll(any());
    }

    @Test
    void testGetAllAirlines_DeletedAirline_SetsAirplanesToDeleted() {
        // Arrange
        when(airlineRepository.findAll()).thenReturn(Arrays.asList(airline2));
        when(airlineRepository.saveAll(any())).thenReturn(Arrays.asList(airline2));

        // Act
        List<AirlineResponse> result = airlineService.getAllAirlines();

        // Assert
        assertTrue(airline2.getIsDeleted());
        assertTrue(airplane2.getIsDeleted()); // Airplane should also be marked deleted
        verify(airlineRepository, times(1)).saveAll(any());
    }

    @Test
    void testGetAllAirlines_EmptyList_ReturnsEmpty() {
        // Arrange
        when(airlineRepository.findAll()).thenReturn(new ArrayList<>());
        when(airlineRepository.saveAll(any())).thenReturn(new ArrayList<>());

        // Act
        List<AirlineResponse> result = airlineService.getAllAirlines();

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testDeactivateAirline_ValidId_Success() {
        // Arrange
        when(airlineRepository.findById("airline-1")).thenReturn(Optional.of(airline1));
        when(airlineRepository.save(any(Airline.class))).thenReturn(airline1);

        // Act
        airlineService.deactivateAirline("airline-1");

        // Assert
        assertTrue(airline1.getIsDeleted());
        verify(airlineRepository, times(1)).findById("airline-1");
        verify(airlineRepository, times(1)).save(airline1);
    }

    @Test
    void testDeactivateAirline_InvalidId_ThrowsException() {
        // Arrange
        when(airlineRepository.findById("invalid-id")).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> airlineService.deactivateAirline("invalid-id"));
        
        assertEquals("Airline tidak ditemukan", exception.getMessage());
        verify(airlineRepository, times(1)).findById("invalid-id");
        verify(airlineRepository, never()).save(any());
    }

    @Test
    void testGetAllAirlines_MixedDeletedStatus_ProcessesCorrectly() {
        // Arrange
        Airplane plane3 = Airplane.builder()
                .id("plane-3")
                .isDeleted(false)
                .build();
        
        Airline airline3 = Airline.builder()
                .id("airline-3")
                .name("Test Airline")
                .country("Test Country")
                .isDeleted(false)
                .airplanes(new ArrayList<>(Arrays.asList(plane3)))
                .build();

        when(airlineRepository.findAll()).thenReturn(Arrays.asList(airline1, airline2, airline3));
        when(airlineRepository.saveAll(any())).thenReturn(Arrays.asList(airline1, airline2, airline3));

        // Act
        List<AirlineResponse> result = airlineService.getAllAirlines();

        // Assert
        assertEquals(3, result.size());
        assertFalse(plane3.getIsDeleted()); // Non-deleted airline's planes remain active
        assertTrue(airplane2.getIsDeleted()); // Deleted airline's planes are marked deleted
    }

    @Test
    void testGetAllAirlines_AirlineWithMultipleAirplanes_AllMarkedDeleted() {
        // Arrange
        Airplane plane3 = Airplane.builder().id("plane-3").isDeleted(false).build();
        Airplane plane4 = Airplane.builder().id("plane-4").isDeleted(false).build();
        
        airline2.setAirplanes(new ArrayList<>(Arrays.asList(airplane2, plane3, plane4)));

        when(airlineRepository.findAll()).thenReturn(Arrays.asList(airline2));
        when(airlineRepository.saveAll(any())).thenReturn(Arrays.asList(airline2));

        // Act
        airlineService.getAllAirlines();

        // Assert
        assertTrue(airplane2.getIsDeleted());
        assertTrue(plane3.getIsDeleted());
        assertTrue(plane4.getIsDeleted());
    }
}