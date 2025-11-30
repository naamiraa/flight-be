package apap.ti._5.flight_2306165931_be.restcontroller;

import apap.ti._5.flight_2306165931_be.restdto.response.AirlineResponse;
import apap.ti._5.flight_2306165931_be.restdto.response.BaseResponseDTO;
import apap.ti._5.flight_2306165931_be.restservice.airline.AirlineRestService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.test.context.support.WithMockUser;


import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AirlineController.class)
class AirlineControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AirlineRestService airlineService;

    @Autowired
    private ObjectMapper objectMapper;

    private List<AirlineResponse> airlineList;
    private AirlineResponse airlineResponse;

    @BeforeEach
    void setUp() {
        airlineResponse = new AirlineResponse();
        airlineResponse.setId("MH3");
        airlineResponse.setName("Garuda Indonesia");
        airlineResponse.setCountry("Indonesia");

        airlineList = Arrays.asList(airlineResponse);
    }

    @Test
    @WithMockUser(authorities = {"Superadmin"})
    void getAllAirlines_WithData_ReturnsSuccess() throws Exception {
        when(airlineService.getAllAirlines()).thenReturn(airlineList);

        mockMvc.perform(get("/api/airlines/all")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Success"))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0].id").value("airline-1"));

        verify(airlineService, times(1)).getAllAirlines();
    }

    @Test
    @WithMockUser(authorities = {"FlightAirline"})
    void getAllAirlines_EmptyList_ReturnsNoAirlineFound() throws Exception {
        when(airlineService.getAllAirlines()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/airlines/all")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("No Airline Found"))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data").isEmpty());

        verify(airlineService, times(1)).getAllAirlines();
    }

    @Test
    @WithMockUser(authorities = {"Customer"})
    void getAllAirlines_AsCustomer_ReturnsSuccess() throws Exception {
        when(airlineService.getAllAirlines()).thenReturn(airlineList);

        mockMvc.perform(get("/api/airlines/all")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        verify(airlineService, times(1)).getAllAirlines();
    }

    @Test
    @WithMockUser(authorities = {"Superadmin"})
    void deactivateAirline_ValidId_ReturnsSuccess() throws Exception {
        doNothing().when(airlineService).deactivateAirline(anyString());

        mockMvc.perform(put("/api/airlines/airline-1/deactivate")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string("Airline berhasil dinonaktifkan"));

        verify(airlineService, times(1)).deactivateAirline("airline-1");
    }

    @Test
    @WithMockUser(authorities = {"FlightAirline"})
    void deactivateAirline_AsFlightAirline_ReturnsSuccess() throws Exception {
        doNothing().when(airlineService).deactivateAirline(anyString());

        mockMvc.perform(put("/api/airlines/airline-1/deactivate")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        verify(airlineService, times(1)).deactivateAirline("airline-1");
    }

    @Test
    @WithMockUser(authorities = {"Superadmin"})
    void deactivateAirline_ServiceThrowsException_ReturnsError() throws Exception {
        doThrow(new RuntimeException("Airline not found")).when(airlineService).deactivateAirline(anyString());

        mockMvc.perform(put("/api/airlines/invalid-id/deactivate")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError());

        verify(airlineService, times(1)).deactivateAirline("invalid-id");
    }
}