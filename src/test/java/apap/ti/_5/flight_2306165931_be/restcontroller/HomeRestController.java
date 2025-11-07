package apap.ti._5.flight_2306165931_be.restcontroller;

import apap.ti._5.flight_2306165931_be.restdto.response.HomeResponseDTO;
import apap.ti._5.flight_2306165931_be.restservice.home.HomeRestService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc 
class HomeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private HomeRestService homeService; 

    private HomeResponseDTO mockResponseData;

    @BeforeEach
    void setUp() {
        mockResponseData = new HomeResponseDTO();
        mockResponseData.setActiveFlightsToday(10L);
        mockResponseData.setBookingsToday(20L);
        mockResponseData.setTotalAirlines(5L);
        mockResponseData.setLastUpdated("Test Update");
    }

   
    @Test
    void testGetHome_Success_ShouldReturnData() throws Exception {
       
        when(homeService.getDashboardData()).thenReturn(mockResponseData);

        mockMvc.perform(get("/api") 
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk()) 
                .andExpect(jsonPath("$.status").value(200)) 
                .andExpect(jsonPath("$.message").value("Success"))
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.data.activeFlightsToday").value(10)) 
                .andExpect(jsonPath("$.data.bookingsToday").value(20))
                .andExpect(jsonPath("$.data.totalAirlines").value(5))
                .andExpect(jsonPath("$.data.lastUpdated").value("Test Update"));

        verify(homeService, times(1)).getDashboardData();
    }
}