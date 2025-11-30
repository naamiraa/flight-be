package apap.ti._5.flight_2306165931_be.restservice;

import apap.ti._5.flight_2306165931_be.model.*;
import apap.ti._5.flight_2306165931_be.repository.ClassFlightRepository;
import apap.ti._5.flight_2306165931_be.repository.FlightRepository;
import apap.ti._5.flight_2306165931_be.restdto.response.ClassFlightResponseDTO;
import apap.ti._5.flight_2306165931_be.restservice.classflight.ClassFlightRestServiceImpl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClassFlightRestServiceImplTest {

    @Mock
    private ClassFlightRepository classFlightRepository;

    @Mock
    private FlightRepository flightRepository;

    @InjectMocks
    private ClassFlightRestServiceImpl classFlightService;

    private Flight flight;
    private ClassFlight economyClass;
    private ClassFlight businessClass;

    @BeforeEach
    void setUp() {
        Airline airline = Airline.builder()
                .id("airline-1")
                .name("Test Airline")
                .build();

        Airplane airplane = Airplane.builder()
                .id("airplane-1")
                .model("Boeing 737")
                .build();

        flight = Flight.builder()
                .id("flight-1")
                .airline(airline)
                .airplane(airplane)
                .originAirportCode("CGK")
                .destinationAirportCode("DPS")
                .build();

        economyClass = ClassFlight.builder()
                .id(1)
                .flight(flight)
                .classType("ECONOMY")
                .seatCapacity(100)
                .availableSeats(80)
                .price(BigDecimal.valueOf(1000000))
                .build();

        businessClass = ClassFlight.builder()
                .id(2)
                .flight(flight)
                .classType("BUSINESS")
                .seatCapacity(30)
                .availableSeats(25)
                .price(BigDecimal.valueOf(3000000))
                .build();
    }

    @Test
    void testGetClassesByFlightId_ValidFlightId_ReturnsClasses() {
        // Arrange
        when(flightRepository.findById("flight-1")).thenReturn(Optional.of(flight));
        when(classFlightRepository.findByFlight_Id("flight-1"))
                .thenReturn(Arrays.asList(economyClass, businessClass));

        // Act
        List<ClassFlightResponseDTO> result = classFlightService.getClassesByFlightId("flight-1");

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        
        ClassFlightResponseDTO firstClass = result.get(0);
        assertEquals(1, firstClass.getId());
        assertEquals("ECONOMY", firstClass.getClassType());
        assertEquals(100, firstClass.getSeatCapacity());
        assertEquals(80, firstClass.getAvailableSeats());
        assertEquals(BigDecimal.valueOf(1000000), firstClass.getPrice());

        ClassFlightResponseDTO secondClass = result.get(1);
        assertEquals(2, secondClass.getId());
        assertEquals("BUSINESS", secondClass.getClassType());

        verify(flightRepository, times(1)).findById("flight-1");
        verify(classFlightRepository, times(1)).findByFlight_Id("flight-1");
    }

    @Test
    void testGetClassesByFlightId_InvalidFlightId_ThrowsException() {
        // Arrange
        when(flightRepository.findById("invalid-flight")).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> classFlightService.getClassesByFlightId("invalid-flight"));

        assertEquals("Flight not found: invalid-flight", exception.getMessage());
        verify(flightRepository, times(1)).findById("invalid-flight");
        verify(classFlightRepository, never()).findByFlight_Id(anyString());
    }

    @Test
    void testGetClassesByFlightId_NoClasses_ReturnsEmptyList() {
        // Arrange
        when(flightRepository.findById("flight-1")).thenReturn(Optional.of(flight));
        when(classFlightRepository.findByFlight_Id("flight-1")).thenReturn(new ArrayList<>());

        // Act
        List<ClassFlightResponseDTO> result = classFlightService.getClassesByFlightId("flight-1");

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(flightRepository, times(1)).findById("flight-1");
        verify(classFlightRepository, times(1)).findByFlight_Id("flight-1");
    }

    @Test
    void testGetClassesByFlightId_SingleClass_ReturnsOne() {
        // Arrange
        when(flightRepository.findById("flight-1")).thenReturn(Optional.of(flight));
        when(classFlightRepository.findByFlight_Id("flight-1"))
                .thenReturn(Arrays.asList(economyClass));

        // Act
        List<ClassFlightResponseDTO> result = classFlightService.getClassesByFlightId("flight-1");

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("ECONOMY", result.get(0).getClassType());
    }

    @Test
    void testGetClassesByFlightId_MultipleClasses_MapsAllCorrectly() {
        // Arrange
        ClassFlight firstClass = ClassFlight.builder()
                .id(3)
                .flight(flight)
                .classType("FIRST")
                .seatCapacity(10)
                .availableSeats(5)
                .price(BigDecimal.valueOf(5000000))
                .build();

        when(flightRepository.findById("flight-1")).thenReturn(Optional.of(flight));
        when(classFlightRepository.findByFlight_Id("flight-1"))
                .thenReturn(Arrays.asList(economyClass, businessClass, firstClass));

        // Act
        List<ClassFlightResponseDTO> result = classFlightService.getClassesByFlightId("flight-1");

        // Assert
        assertEquals(3, result.size());
        assertEquals("ECONOMY", result.get(0).getClassType());
        assertEquals("BUSINESS", result.get(1).getClassType());
        assertEquals("FIRST", result.get(2).getClassType());
    }

    @Test
    void testGetClassesByFlightId_FullyBookedClass_ReturnsZeroAvailable() {
        // Arrange
        economyClass.setAvailableSeats(0);
        
        when(flightRepository.findById("flight-1")).thenReturn(Optional.of(flight));
        when(classFlightRepository.findByFlight_Id("flight-1"))
                .thenReturn(Arrays.asList(economyClass));

        // Act
        List<ClassFlightResponseDTO> result = classFlightService.getClassesByFlightId("flight-1");

        // Assert
        assertEquals(1, result.size());
        assertEquals(0, result.get(0).getAvailableSeats());
        assertEquals(100, result.get(0).getSeatCapacity());
    }

    @Test
    void testGetClassesByFlightId_VerifyAllFieldsMapped() {
        // Arrange
        when(flightRepository.findById("flight-1")).thenReturn(Optional.of(flight));
        when(classFlightRepository.findByFlight_Id("flight-1"))
                .thenReturn(Arrays.asList(economyClass));

        // Act
        List<ClassFlightResponseDTO> result = classFlightService.getClassesByFlightId("flight-1");

        // Assert
        ClassFlightResponseDTO dto = result.get(0);
        assertNotNull(dto.getId());
        assertNotNull(dto.getClassType());
        assertNotNull(dto.getSeatCapacity());
        assertNotNull(dto.getAvailableSeats());
        assertNotNull(dto.getPrice());
    }
}