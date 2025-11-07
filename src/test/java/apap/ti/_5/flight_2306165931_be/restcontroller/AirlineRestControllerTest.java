package apap.ti._5.flight_2306165931_be.restcontroller;

import apap.ti._5.flight_2306165931_be.restdto.response.AirlineResponse;
import apap.ti._5.flight_2306165931_be.restservice.airline.AirlineRestService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc; 
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AirlineControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AirlineRestService airlineService;

    @Test
    void testGetAllAirlines_Success_DataFound() throws Exception {
        AirlineResponse airline1 = new AirlineResponse();
        airline1.setId("GA");
        airline1.setName("Garuda");
        airline1.setCountry("Indonesia");
        
        AirlineResponse airline2 = new AirlineResponse();
        airline2.setId("SQ");
        airline2.setName("Singapore Airlines");
        airline2.setCountry("Singapore");

        List<AirlineResponse> mockList = List.of(airline1, airline2);

        when(airlineService.getAllAirlines()).thenReturn(mockList);

        mockMvc.perform(get("/api/airlines/all")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Success"))
                .andExpect(jsonPath("$.data", hasSize(2)))
                .andExpect(jsonPath("$.data[0].id").value("GA"));
        
        verify(airlineService, times(1)).getAllAirlines();
    }

    @Test
    void testGetAllAirlines_Empty_NoDataFound() throws Exception {
        when(airlineService.getAllAirlines()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/airlines/all")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("No Airline Found"))
                .andExpect(jsonPath("$.data", hasSize(0)));
        
        verify(airlineService, times(1)).getAllAirlines();
    }
}