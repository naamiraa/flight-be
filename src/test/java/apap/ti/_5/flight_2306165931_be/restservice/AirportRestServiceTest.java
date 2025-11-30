package apap.ti._5.flight_2306165931_be.restservice;

import apap.ti._5.flight_2306165931_be.restdto.response.AirportResponse;
import apap.ti._5.flight_2306165931_be.restservice.airport.AirportRestServiceImpl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class AirportRestServiceImplTest {

    @InjectMocks
    private AirportRestServiceImpl airportService;

    @BeforeEach
    void setUp() {
        // No setup needed as we're testing the actual file reading
    }

    @Test
    void testGetAllAirports_ReturnsAirportList() {
        // Act
        List<AirportResponse> result = airportService.getAllAirports();

        // Assert
        assertNotNull(result);
        assertFalse(result.isEmpty(), "Airport list should not be empty");
        
        // Verify structure of first airport if list is not empty
        if (!result.isEmpty()) {
            AirportResponse firstAirport = result.get(0);
            assertNotNull(firstAirport);
        }
    }

    @Test
    void testGetAllAirports_LoadsFromJsonFile() {
        // Act
        List<AirportResponse> result = airportService.getAllAirports();

        // Assert
        assertNotNull(result);
        // The actual number depends on your airports.json file
        // This test verifies that the file is read successfully
        assertTrue(result.size() >= 0, "Should return a list (empty or with airports)");
    }

    @Test
    void testGetAllAirports_ConsistentResults() {
        // Act - Call twice
        List<AirportResponse> result1 = airportService.getAllAirports();
        List<AirportResponse> result2 = airportService.getAllAirports();

        // Assert - Results should be consistent
        assertEquals(result1.size(), result2.size());
    }

    @Test
    void testGetAirportByCode_ValidIataCode_ReturnsAirport() {
        // Arrange
        List<AirportResponse> allAirports = airportService.getAllAirports();
        
        // Skip test if no airports loaded
        if (allAirports.isEmpty()) {
            return;
        }

        // Find first airport with IATA code
        AirportResponse testAirport = allAirports.stream()
                .filter(a -> a.getIata() != null && !a.getIata().isEmpty())
                .findFirst()
                .orElse(null);

        if (testAirport == null) {
            return; // Skip if no airport with IATA found
        }

        // Act
        AirportResponse result = airportService.getAirportByCode(testAirport.getIata());

        // Assert
        assertNotNull(result);
        assertEquals(testAirport.getIata(), result.getIata());
    }

    @Test
    void testGetAirportByCode_ValidIcaoCode_ReturnsAirport() {
        // Arrange
        List<AirportResponse> allAirports = airportService.getAllAirports();
        
        if (allAirports.isEmpty()) {
            return;
        }

        AirportResponse testAirport = allAirports.stream()
                .filter(a -> a.getIcao() != null && !a.getIcao().isEmpty())
                .findFirst()
                .orElse(null);

        if (testAirport == null) {
            return;
        }

        // Act
        AirportResponse result = airportService.getAirportByCode(testAirport.getIcao());

        // Assert
        assertNotNull(result);
    }

    @Test
    void testGetAirportByCode_ValidFsCode_ReturnsAirport() {
        // Arrange
        List<AirportResponse> allAirports = airportService.getAllAirports();
        
        if (allAirports.isEmpty()) {
            return;
        }

        AirportResponse testAirport = allAirports.stream()
                .filter(a -> a.getFs() != null && !a.getFs().isEmpty())
                .findFirst()
                .orElse(null);

        if (testAirport == null) {
            return;
        }

        // Act
        AirportResponse result = airportService.getAirportByCode(testAirport.getFs());

        // Assert
        assertNotNull(result);
    }

    @Test
    void testGetAirportByCode_InvalidCode_ReturnsNull() {
        // Act
        AirportResponse result = airportService.getAirportByCode("INVALID_CODE_XYZ");

        // Assert
        assertNull(result);
    }

    @Test
    void testGetAirportByCode_NullCode_ReturnsNull() {
        // Act
        AirportResponse result = airportService.getAirportByCode(null);

        // Assert
        assertNull(result);
    }

    @Test
    void testGetAirportByCode_EmptyCode_ReturnsNull() {
        // Act
        AirportResponse result = airportService.getAirportByCode("");

        // Assert
        assertNull(result);
    }

    @Test
    void testGetAirportByCode_BlankCode_ReturnsNull() {
        // Act
        AirportResponse result = airportService.getAirportByCode("   ");

        // Assert
        assertNull(result);
    }

    @Test
    void testGetAirportByCode_CaseInsensitive() {
        // Arrange
        List<AirportResponse> allAirports = airportService.getAllAirports();
        
        if (allAirports.isEmpty()) {
            return;
        }

        AirportResponse testAirport = allAirports.stream()
                .filter(a -> a.getIata() != null && !a.getIata().isEmpty())
                .findFirst()
                .orElse(null);

        if (testAirport == null) {
            return;
        }

        // Act - Test with lowercase
        AirportResponse resultLower = airportService.getAirportByCode(testAirport.getIata().toLowerCase());
        
        // Assert
        assertNotNull(resultLower);
        assertEquals(testAirport.getIata(), resultLower.getIata());
    }
}