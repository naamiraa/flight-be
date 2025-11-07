package apap.ti._5.flight_2306165931_be.restservice;

import apap.ti._5.flight_2306165931_be.restdto.response.AirportResponse;
import apap.ti._5.flight_2306165931_be.restservice.airport.AirportRestServiceImpl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;


import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AirportServiceImplTest {

    @Spy
    @InjectMocks
    private AirportRestServiceImpl airportService;

    private List<AirportResponse> mockAirportList;
    private AirportResponse airportCGK;
    private AirportResponse airportNRT;
    private AirportResponse airportNULL;

    @BeforeEach
    void setUp() {
        airportCGK = new AirportResponse();
        airportCGK.setName("Jakarta");
        airportCGK.setIata("CGK");
        airportCGK.setFs("CGK");
        airportCGK.setIcao("WIII");

        airportNRT = new AirportResponse();
        airportNRT.setName("Tokyo-Narita");
        airportNRT.setIata(null); 
        airportNRT.setFs("NRT");
        airportNRT.setIcao("RJAA");

        airportNULL = new AirportResponse(); 
        airportNULL.setName("Null Island");
        airportNULL.setIata(null);
        airportNULL.setFs(null);
        airportNULL.setIcao(null);

        mockAirportList = List.of(airportCGK, airportNRT, airportNULL);
    }

    // --- Tes untuk getAirportByCode ---

    @Test
    void testGetAirportByCode_ByIata() {
        doReturn(mockAirportList).when(airportService).getAllAirports();

        AirportResponse result = airportService.getAirportByCode("cgk"); 
        
        assertNotNull(result);
        assertEquals("Jakarta", result.getName());
        assertSame(airportCGK, result);
        verify(airportService, times(1)).getAllAirports(); 
    }

    @Test
    void testGetAirportByCode_ByFs() {
        doReturn(mockAirportList).when(airportService).getAllAirports();

        AirportResponse result = airportService.getAirportByCode("NRT");
        
        assertNotNull(result);
        assertEquals("Tokyo-Narita", result.getName());
        assertSame(airportNRT, result);
    }

    @Test
    void testGetAirportByCode_ByIcao() {
        doReturn(mockAirportList).when(airportService).getAllAirports();

        AirportResponse result = airportService.getAirportByCode("WIII");
        
        assertNotNull(result);
        assertSame(airportCGK, result);
    }

    @Test
    void testGetAirportByCode_NotFound() {
        doReturn(mockAirportList).when(airportService).getAllAirports();

        AirportResponse result = airportService.getAirportByCode("JFK");
        
        assertNull(result);
    }

    @Test
    void testGetAirportByCode_ShouldNotMatchNulls() {
        doReturn(mockAirportList).when(airportService).getAllAirports();
        
        AirportResponse result = airportService.getAirportByCode("JFK");
        assertNull(result);
    }

    @Test
    void testGetAirportByCode_NullCode() {
        AirportResponse result = airportService.getAirportByCode(null);
        
        assertNull(result);
        verify(airportService, times(0)).getAllAirports();
    }

    @Test
    void testGetAirportByCode_BlankCode() {
        AirportResponse result = airportService.getAirportByCode("   ");
        
        assertNull(result);
        verify(airportService, times(0)).getAllAirports();
    }

}