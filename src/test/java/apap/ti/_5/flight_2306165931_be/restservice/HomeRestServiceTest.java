package apap.ti._5.flight_2306165931_be.restservice;

import apap.ti._5.flight_2306165931_be.repository.AirlineRepository;
import apap.ti._5.flight_2306165931_be.repository.BookingRepository;
import apap.ti._5.flight_2306165931_be.repository.FlightRepository;
import apap.ti._5.flight_2306165931_be.restdto.response.HomeResponseDTO;
import apap.ti._5.flight_2306165931_be.restservice.home.HomeRestServiceImpl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HomeServiceImplTest {

    @Mock
    private FlightRepository flightRepository;
    @Mock
    private BookingRepository bookingRepository;
    @Mock
    private AirlineRepository airlineRepository;

    @InjectMocks
    private HomeRestServiceImpl homeService;

 
    @Test
    void testGetDashboardData_Success_ShouldReturnData() {
      
        when(flightRepository.countActiveFlightsToday()).thenReturn(10L); 
        when(bookingRepository.countBookingsCreatedToday()).thenReturn(20L);
        when(airlineRepository.count()).thenReturn(5L); 

        HomeResponseDTO result = homeService.getDashboardData();

        assertNotNull(result);
        assertEquals(10L, result.getActiveFlightsToday());
        assertEquals(20L, result.getBookingsToday());
        assertEquals(5L, result.getTotalAirlines());
        assertEquals("Just now", result.getLastUpdated()); // Cek nilai hardcoded

        verify(flightRepository, times(1)).countActiveFlightsToday();
        verify(bookingRepository, times(1)).countBookingsCreatedToday();
        verify(airlineRepository, times(1)).count();
    }


    @Test
    void testGetDashboardData_NullCounts_ShouldReturnZeros() {

        when(flightRepository.countActiveFlightsToday()).thenReturn(null);
        when(bookingRepository.countBookingsCreatedToday()).thenReturn(null);

        when(airlineRepository.count()).thenReturn(0L); 

        HomeResponseDTO result = homeService.getDashboardData();

        assertNotNull(result);
        assertEquals(0L, result.getActiveFlightsToday());
        assertEquals(0L, result.getBookingsToday());
        assertEquals(0L, result.getTotalAirlines()); 
        assertEquals("Just now", result.getLastUpdated());

        verify(flightRepository, times(1)).countActiveFlightsToday();
        verify(bookingRepository, times(1)).countBookingsCreatedToday();
        verify(airlineRepository, times(1)).count();
    }
}