package apap.ti._5.flight_2306165931_be.restcontroller;

import apap.ti._5.flight_2306165931_be.restdto.response.AirportResponse;
import apap.ti._5.flight_2306165931_be.restservice.airport.AirportRestService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AirportControllerTest {

    @Mock
    private AirportRestService airportService;

    @InjectMocks
    private AirportController airportController;

    private AirportResponse airport1;
    private AirportResponse airport2;
    private List<AirportResponse> mockList;

    @BeforeEach
    void setUp() {
        airport1 = AirportResponse.builder()
                .fs("CGK")
                .iata("CGK")
                .icao("WIII")
                .name("Soekarno-Hatta International Airport")
                .city("Jakarta")
                .cityCode("JKT")
                .countryCode("ID")
                .countryName("Indonesia")
                .active(true)
                .build();

        airport2 = AirportResponse.builder()
                .fs("DPS")
                .iata("DPS")
                .icao("WADD")
                .name("Ngurah Rai International Airport")
                .city("Denpasar")
                .cityCode("DPS")
                .countryCode("ID")
                .countryName("Indonesia")
                .active(true)
                .build();

        mockList = Arrays.asList(airport1, airport2);
    }

    @Test
    void testGetAllAirports_WithData_ReturnsSuccess() {
        // Arrange
        when(airportService.getAllAirports()).thenReturn(mockList);

        // Act
        List<AirportResponse> result = airportController.getAllAirports();

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("CGK", result.get(0).getIata());
        assertEquals("Soekarno-Hatta International Airport", result.get(0).getName());
        assertEquals("DPS", result.get(1).getIata());
        
        verify(airportService, times(1)).getAllAirports();
    }

    @Test
    void testGetAllAirports_EmptyList_ReturnsEmptyList() {
        // Arrange
        when(airportService.getAllAirports()).thenReturn(Collections.emptyList());

        // Act
        List<AirportResponse> result = airportController.getAllAirports();

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        
        verify(airportService, times(1)).getAllAirports();
    }

    @Test
    void testGetAllAirports_ServiceThrowsException_PropagatesException() {
        // Arrange
        when(airportService.getAllAirports())
                .thenThrow(new RuntimeException("Database error"));

        // Act & Assert
        assertThrows(RuntimeException.class, () -> {
            airportController.getAllAirports();
        });
        
        verify(airportService, times(1)).getAllAirports();
    }

    @Test
    void testGetAirportByCode_ValidCode_ReturnsAirport() {
        // Arrange
        when(airportService.getAirportByCode("CGK")).thenReturn(airport1);

        // Act
        AirportResponse result = airportController.getAirportByCode("CGK");

        // Assert
        assertNotNull(result);
        assertEquals("CGK", result.getIata());
        assertEquals("Soekarno-Hatta International Airport", result.getName());
        assertEquals("Jakarta", result.getCity());
        assertEquals("Indonesia", result.getCountryName());
        
        verify(airportService, times(1)).getAirportByCode("CGK");
    }

    @Test
    void testGetAirportByCode_InvalidCode_ThrowsException() {
        // Arrange
        when(airportService.getAirportByCode("XXX"))
                .thenThrow(new RuntimeException("Airport not found"));

        // Act & Assert
        assertThrows(RuntimeException.class, () -> {
            airportController.getAirportByCode("XXX");
        });
        
        verify(airportService, times(1)).getAirportByCode("XXX");
    }

    @Test
    void testGetAirportByCode_NullCode_CallsService() {
        // Arrange
        when(airportService.getAirportByCode(null))
                .thenThrow(new RuntimeException("Code cannot be null"));

        // Act & Assert
        assertThrows(RuntimeException.class, () -> {
            airportController.getAirportByCode(null);
        });
        
        verify(airportService, times(1)).getAirportByCode(null);
    }

    @Test
    void testGetAirportByCode_EmptyCode_CallsService() {
        // Arrange
        when(airportService.getAirportByCode(""))
                .thenThrow(new RuntimeException("Code cannot be empty"));

        // Act & Assert
        assertThrows(RuntimeException.class, () -> {
            airportController.getAirportByCode("");
        });
        
        verify(airportService, times(1)).getAirportByCode("");
    }
}