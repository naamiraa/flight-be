// package apap.ti._5.flight_2306165931_be.restcontroller;

// import apap.ti._5.flight_2306165931_be.restdto.response.BaseResponseDTO;
// import apap.ti._5.flight_2306165931_be.restdto.response.stats.BookingStatsResponse;
// import apap.ti._5.flight_2306165931_be.restservice.booking.BookingRestService;
// import org.junit.jupiter.api.BeforeEach;
// import org.junit.jupiter.api.Test;
// import org.junit.jupiter.api.extension.ExtendWith;
// import org.mockito.InjectMocks;
// import org.mockito.Mock;
// import org.mockito.junit.jupiter.MockitoExtension;
// import org.springframework.http.HttpStatus;
// import org.springframework.http.ResponseEntity;

// import static org.junit.jupiter.api.Assertions.*;
// import static org.mockito.ArgumentMatchers.any;
// import static org.mockito.Mockito.*;

// @ExtendWith(MockitoExtension.class)
// class StatisticsControllerTest {

//     @Mock
//     private BookingRestService bookingService;

//     @InjectMocks
//     private StatisticsController statisticsController;

//     private BookingStatsResponse statsResponse;

//     @BeforeEach
//     void setUp() {
//         statsResponse = new BookingStatsResponse();
//         statsResponse.setTotalBookings(100);
//         statsResponse.setTotalRevenue(1000000.0);
//         statsResponse.setMonth(11);
//         statsResponse.setYear(2024);
//     }

//     @Test
//     void testGetBookingStatistics_NoParams_ReturnsSuccess() {
//         // Arrange
//         when(bookingService.getBookingStats(null, null)).thenReturn(statsResponse);

//         // Act
//         ResponseEntity<BaseResponseDTO<BookingStatsResponse>> response = 
//                 statisticsController.getBookingStatistics(null, null);

//         // Assert
//         assertEquals(HttpStatus.OK, response.getStatusCode());
//         assertNotNull(response.getBody());
//         assertEquals(HttpStatus.OK.value(), response.getBody().getStatus());
//         assertEquals("Success", response.getBody().getMessage());
//         assertEquals(100, response.getBody().getData().getTotalBookings());
//         assertEquals(1000000.0, response.getBody().getData().getTotalRevenue());
        
//         verify(bookingService, times(1)).getBookingStats(null, null);
//     }

//     @Test
//     void testGetBookingStatistics_WithMonthParam_ReturnsSuccess() {
//         // Arrange
//         when(bookingService.getBookingStats(11, null)).thenReturn(statsResponse);

//         // Act
//         ResponseEntity<BaseResponseDTO<BookingStatsResponse>> response = 
//                 statisticsController.getBookingStatistics(11, null);

//         // Assert
//         assertEquals(HttpStatus.OK, response.getStatusCode());
//         assertNotNull(response.getBody());
//         assertEquals("Success", response.getBody().getMessage());
//         assertEquals(11, response.getBody().getData().getMonth());
        
//         verify(bookingService, times(1)).getBookingStats(11, null);
//     }

//     @Test
//     void testGetBookingStatistics_WithYearParam_ReturnsSuccess() {
//         // Arrange
//         when(bookingService.getBookingStats(null, 2024)).thenReturn(statsResponse);

//         // Act
//         ResponseEntity<BaseResponseDTO<BookingStatsResponse>> response = 
//                 statisticsController.getBookingStatistics(null, 2024);

//         // Assert
//         assertEquals(HttpStatus.OK, response.getStatusCode());
//         assertNotNull(response.getBody());
//         assertEquals("Success", response.getBody().getMessage());
//         assertEquals(2024, response.getBody().getData().getYear());
        
//         verify(bookingService, times(1)).getBookingStats(null, 2024);
//     }

//     @Test
//     void testGetBookingStatistics_WithMonthAndYear_ReturnsSuccess() {
//         // Arrange
//         when(bookingService.getBookingStats(11, 2024)).thenReturn(statsResponse);

//         // Act
//         ResponseEntity<BaseResponseDTO<BookingStatsResponse>> response = 
//                 statisticsController.getBookingStatistics(11, 2024);

//         // Assert
//         assertEquals(HttpStatus.OK, response.getStatusCode());
//         assertNotNull(response.getBody());
//         assertEquals(HttpStatus.OK.value(), response.getBody().getStatus());
//         assertEquals("Success", response.getBody().getMessage());
//         assertEquals(11, response.getBody().getData().getMonth());
//         assertEquals(2024, response.getBody().getData().getYear());
//         assertEquals(100, response.getBody().getData().getTotalBookings());
        
//         verify(bookingService, times(1)).getBookingStats(11, 2024);
//     }

//     @Test
//     void testGetBookingStatistics_ServiceThrowsException_ReturnsInternalServerError() {
//         // Arrange
//         when(bookingService.getBookingStats(any(), any()))
//                 .thenThrow(new RuntimeException("Database error"));

//         // Act
//         ResponseEntity<BaseResponseDTO<BookingStatsResponse>> response = 
//                 statisticsController.getBookingStatistics(null, null);

//         // Assert
//         assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
//         assertNotNull(response.getBody());
//         assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), response.getBody().getStatus());
//         assertEquals("Database error", response.getBody().getMessage());
//         assertNull(response.getBody().getData());
        
//         verify(bookingService, times(1)).getBookingStats(null, null);
//     }

//     @Test
//     void testGetBookingStatistics_InvalidMonth_PropagatesException() {
//         // Arrange
//         when(bookingService.getBookingStats(13, null))
//                 .thenThrow(new RuntimeException("Invalid month"));

//         // Act
//         ResponseEntity<BaseResponseDTO<BookingStatsResponse>> response = 
//                 statisticsController.getBookingStatistics(13, null);

//         // Assert
//         assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
//         assertEquals("Invalid month", response.getBody().getMessage());
        
//         verify(bookingService, times(1)).getBookingStats(13, null);
//     }

//     @Test
//     void testGetBookingStatistics_NullResponse_ReturnsSuccessWithNullData() {
//         // Arrange
//         when(bookingService.getBookingStats(null, null)).thenReturn(null);

//         // Act
//         ResponseEntity<BaseResponseDTO<BookingStatsResponse>> response = 
//                 statisticsController.getBookingStatistics(null, null);

//         // Assert
//         assertEquals(HttpStatus.OK, response.getStatusCode());
//         assertNotNull(response.getBody());
//         assertEquals("Success", response.getBody().getMessage());
//         assertNull(response.getBody().getData());
        
//         verify(bookingService, times(1)).getBookingStats(null, null);
//     }

//     @Test
//     void testGetBookingStatistics_ZeroBookings_ReturnsSuccess() {
//         // Arrange
//         BookingStatsResponse emptyStats = new BookingStatsResponse();
//         emptyStats.setTotalBookings(0);
//         emptyStats.setTotalRevenue(0.0);
        
//         when(bookingService.getBookingStats(null, null)).thenReturn(emptyStats);

//         // Act
//         ResponseEntity<BaseResponseDTO<BookingStatsResponse>> response = 
//                 statisticsController.getBookingStatistics(null, null);

//         // Assert
//         assertEquals(HttpStatus.OK, response.getStatusCode());
//         assertEquals(0, response.getBody().getData().getTotalBookings());
//         assertEquals(0.0, response.getBody().getData().getTotalRevenue());
        
//         verify(bookingService, times(1)).getBookingStats(null, null);
//     }
// }