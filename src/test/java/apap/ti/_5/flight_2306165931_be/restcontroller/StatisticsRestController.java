// package apap.ti._5.flight_2306165931_be.restcontroller;

// import apap.ti._5.flight_2306165931_be.restdto.response.stats.BookingStatsResponse;
// import apap.ti._5.flight_2306165931_be.service.booking.BookingService;
// import org.junit.jupiter.api.BeforeEach;
// import org.junit.jupiter.api.Test;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
// import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
// import org.springframework.boot.test.context.SpringBootTest;
// import org.springframework.boot.test.mock.mockito.MockBean;
// import org.springframework.http.MediaType;
// import org.springframework.test.web.servlet.MockMvc;

// import java.math.BigDecimal;
// import java.util.Collections;

// import static org.hamcrest.Matchers.*;
// import static org.mockito.Mockito.*;
// import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
// import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// @SpringBootTest
// @AutoConfigureMockMvc 
// class StatisticsControllerTest {

//     @Autowired
//     private MockMvc mockMvc;

//     @MockBean
//     private BookingService bookingService; 

//     private BookingStatsResponse mockStatsResponse;

//     @BeforeEach
//     void setUp() {
//         // Siapkan DTO palsu yang akan dikembalikan oleh service
//         mockStatsResponse = new BookingStatsResponse();
//         mockStatsResponse.setPeriod("November 2025");
//         mockStatsResponse.setTotalBookings(50);
//         mockStatsResponse.setTotalRevenue(new BigDecimal("12345.67"));
//         mockStatsResponse.setTopPerformingFlight("GA123");
//         mockStatsResponse.setRevenueChartData(Collections.emptyList());
//     }


//     @Test
//     void testGetBookingStatistics_Success_NoParams() throws Exception {
//         // --- ARRANGE ---
//         when(bookingService.getBookingStats(null, null)).thenReturn(mockStatsResponse);
        
//         // --- ACT & ASSERT ---
//         mockMvc.perform(get("/api/statistics/booking")
//                 .contentType(MediaType.APPLICATION_JSON))
//                 .andExpect(status().isOk())
//                 .andExpect(jsonPath("$.status").value(200))
//                 .andExpect(jsonPath("$.message").value("Success"))
//                 .andExpect(jsonPath("$.data.period").value("November 2025"))
//                 .andExpect(jsonPath("$.data.totalBookings").value(50))
//                 .andExpect(jsonPath("$.data.totalRevenue").value(12345.67));
        
//         // --- VERIFY ---
//         verify(bookingService, times(1)).getBookingStats(null, null);
//     }
    

//     @Test
//     void testGetBookingStatistics_Success_WithParams() throws Exception {
//         // --- ARRANGE ---
//         Integer month = 11;
//         Integer year = 2025;
//         when(bookingService.getBookingStats(month, year)).thenReturn(mockStatsResponse);
        
//         // --- ACT & ASSERT ---
//         mockMvc.perform(get("/api/statistics/booking")
//                 .param("month", "11")
//                 .param("year", "2025")
//                 .contentType(MediaType.APPLICATION_JSON))
//                 .andExpect(status().isOk())
//                 .andExpect(jsonPath("$.status").value(200))
//                 .andExpect(jsonPath("$.message").value("Success"))
//                 .andExpect(jsonPath("$.data.totalBookings").value(50));
        

//         verify(bookingService, times(1)).getBookingStats(month, year);
//     }


//     @Test
//     void testGetBookingStatistics_ServiceFailure() throws Exception {
//         // --- ARRANGE ---
//         Integer month = 11;
//         Integer year = 2025;
//         when(bookingService.getBookingStats(month, year))
//                 .thenThrow(new RuntimeException("Database connection failed"));
        
//         // --- ACT & ASSERT ---
//         mockMvc.perform(get("/api/statistics/booking")
//                 .param("month", "11")
//                 .param("year", "2025")
//                 .contentType(MediaType.APPLICATION_JSON))
//                 .andExpect(status().isInternalServerError()) // 1. Cek HTTP 500
//                 .andExpect(jsonPath("$.status").value(500))
//                 .andExpect(jsonPath("$.message").value("Database connection failed"));
        
//         // --- VERIFY ---
//         verify(bookingService, times(1)).getBookingStats(month, year);
//     }
// }