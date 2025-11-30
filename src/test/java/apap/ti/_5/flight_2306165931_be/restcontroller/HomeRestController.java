package apap.ti._5.flight_2306165931_be.restcontroller;

import apap.ti._5.flight_2306165931_be.restdto.response.BaseResponseDTO;
import apap.ti._5.flight_2306165931_be.restdto.response.HomeResponseDTO;
import apap.ti._5.flight_2306165931_be.restservice.home.HomeRestService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HomeControllerTest {

    @Mock
    private HomeRestService homeService;

    @InjectMocks
    private HomeController homeController;

    private HomeResponseDTO homeResponse;

    @BeforeEach
    void setUp() {
        homeResponse = HomeResponseDTO.builder()
                .activeFlightsToday(100L)
                .bookingsToday(50L)
                .totalAirlines(10L)
                .lastUpdated("2024-11-30T10:00:00")
                .build();
    }

    @Test
    void testGetHome_Success_ReturnsHomeData() {
        // Arrange
        when(homeService.getDashboardData()).thenReturn(homeResponse);

        // Act
        ResponseEntity<BaseResponseDTO<HomeResponseDTO>> response = homeController.getHome();

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.OK.value(), response.getBody().getStatus());
        assertEquals("Success", response.getBody().getMessage());
        assertNotNull(response.getBody().getData());
        assertEquals(100L, response.getBody().getData().getActiveFlightsToday());
        assertEquals(50L, response.getBody().getData().getBookingsToday());
        assertEquals(10L, response.getBody().getData().getTotalAirlines());
        assertEquals("2024-11-30T10:00:00", response.getBody().getData().getLastUpdated());
        
        verify(homeService, times(1)).getDashboardData();
    }

    @Test
    void testGetHome_ServiceReturnsNull_ReturnsSuccessWithNullData() {
        // Arrange
        when(homeService.getDashboardData()).thenReturn(null);

        // Act
        ResponseEntity<BaseResponseDTO<HomeResponseDTO>> response = homeController.getHome();

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.OK.value(), response.getBody().getStatus());
        assertEquals("Success", response.getBody().getMessage());
        assertNull(response.getBody().getData());
        
        verify(homeService, times(1)).getDashboardData();
    }

    @Test
    void testGetHome_ServiceThrowsException_PropagatesException() {
        // Arrange
        when(homeService.getDashboardData())
                .thenThrow(new RuntimeException("Database connection error"));

        // Act & Assert
        assertThrows(RuntimeException.class, () -> {
            homeController.getHome();
        });
        
        verify(homeService, times(1)).getDashboardData();
    }

    @Test
    void testGetHome_AllFieldsZero_ReturnsSuccessWithZeroValues() {
        // Arrange
        HomeResponseDTO emptyResponse = HomeResponseDTO.builder()
                .activeFlightsToday(0L)
                .bookingsToday(0L)
                .totalAirlines(0L)
                .lastUpdated("2024-11-30T10:00:00")
                .build();
        
        when(homeService.getDashboardData()).thenReturn(emptyResponse);

        // Act
        ResponseEntity<BaseResponseDTO<HomeResponseDTO>> response = homeController.getHome();

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(0L, response.getBody().getData().getActiveFlightsToday());
        assertEquals(0L, response.getBody().getData().getBookingsToday());
        
        verify(homeService, times(1)).getDashboardData();
    }

    @Test
    void testGetHome_MultipleInvocations_CallsServiceEachTime() {
        // Arrange
        when(homeService.getDashboardData()).thenReturn(homeResponse);

        // Act
        homeController.getHome();
        homeController.getHome();
        homeController.getHome();

        // Assert
        verify(homeService, times(3)).getDashboardData();
    }
}