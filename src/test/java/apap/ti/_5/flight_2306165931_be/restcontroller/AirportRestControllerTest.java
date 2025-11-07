package apap.ti._5.flight_2306165931_be.restcontroller;

import apap.ti._5.flight_2306165931_be.restdto.response.AirportResponse;
import apap.ti._5.flight_2306165931_be.restservice.airport.AirportRestService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AirportControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AirportRestService airportService; 

    private AirportResponse mockAirportCGK;
    private AirportResponse mockAirportDPS;
    private List<AirportResponse> mockAirportList;

    @BeforeEach
    void setUp() {
        mockAirportCGK = new AirportResponse();
        mockAirportCGK.setIata("CGK");
        mockAirportCGK.setName("Soekarno-Hatta");
        mockAirportCGK.setCity("Jakarta");

        mockAirportDPS = new AirportResponse();
        mockAirportDPS.setIata("DPS");
        mockAirportDPS.setName("Ngurah Rai");
        mockAirportDPS.setCity("Denpasar");
        
        mockAirportList = List.of(mockAirportCGK, mockAirportDPS);
    }

 
    @Test
    void testGetAllAirports_Success_DataFound() throws Exception {
        when(airportService.getAllAirports()).thenReturn(mockAirportList);

        mockMvc.perform(get("/api/airports")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2))) 
                .andExpect(jsonPath("$[0].iata").value("CGK")) 
                .andExpect(jsonPath("$[1].name").value("Ngurah Rai")); 
        
        verify(airportService, times(1)).getAllAirports();
    }


    @Test
    void testGetAllAirports_Empty_NoDataFound() throws Exception {
        when(airportService.getAllAirports()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/airports")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0))); 
        
        verify(airportService, times(1)).getAllAirports();
    }


    @Test
    void testGetAirportByCode_Success_Found() throws Exception {
        when(airportService.getAirportByCode("CGK")).thenReturn(mockAirportCGK);

        mockMvc.perform(get("/api/airports/CGK")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.iata").value("CGK"))
                .andExpect(jsonPath("$.name").value("Soekarno-Hatta"));
        
        verify(airportService, times(1)).getAirportByCode("CGK");
    }


    @Test
    void testGetAirportByCode_NotFound_ReturnsNull() throws Exception {
        when(airportService.getAirportByCode("NOT-FOUND")).thenReturn(null);

        mockMvc.perform(get("/api/airports/NOT-FOUND")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string("")); 
        
        verify(airportService, times(1)).getAirportByCode("NOT-FOUND");
    }
}