package apap.ti._5.flight_2306165931_be.restcontroller;

import apap.ti._5.flight_2306165931_be.restdto.request.Airplane.AirplaneCreateRequest;
import apap.ti._5.flight_2306165931_be.restdto.request.Airplane.AirplaneUpdateRequest;
import apap.ti._5.flight_2306165931_be.restdto.response.AirplaneResponse;
import apap.ti._5.flight_2306165931_be.restservice.airplane.AirplaneRestService;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AirplaneRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AirplaneRestService airplaneService; 

    @Autowired
    private ObjectMapper objectMapper;

    private AirplaneResponse mockResponse;
    private AirplaneCreateRequest createRequest;
    private AirplaneUpdateRequest updateRequest;

    @BeforeEach
    void setUp() {
        mockResponse = new AirplaneResponse();
        mockResponse.setId("PK-GAA");
        mockResponse.setAirlineId("GA");
        mockResponse.setModel("A330");
        mockResponse.setManufactureYear(2010);
        
        createRequest = new AirplaneCreateRequest();
        createRequest.setAirlineId("GA");
        createRequest.setModel("A330");
        createRequest.setSeatCapacity(200);
        createRequest.setManufactureYear(2010);
        
        updateRequest = new AirplaneUpdateRequest();
        updateRequest.setAirlineId("GA");
        updateRequest.setModel("A330-NEO");
        updateRequest.setManufactureYear(2019);
    }



    // --- Tes GET /all ---
    @Test
    void testGetAllAirplanes_Success_DataFound() throws Exception {
        when(airplaneService.getAllAirplanes(null, null, null, null))
                .thenReturn(List.of(mockResponse));
        
        mockMvc.perform(get("/api/airplanes/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Success"))
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].id").value("PK-GAA"));
    }
    
    @Test
    void testGetAllAirplanes_Success_NoDataFound() throws Exception {
        when(airplaneService.getAllAirplanes(null, null, null, null))
                .thenReturn(Collections.emptyList());
        
        mockMvc.perform(get("/api/airplanes/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("No Airplane Found")) // Tes logika message
                .andExpect(jsonPath("$.data", hasSize(0)));
    }

    @Test
    void testGetAllAirplanes_WithFilters_ShouldPassParamsToService() throws Exception {
        ArgumentCaptor<String> airlineCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> modelCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Integer> yearCaptor = ArgumentCaptor.forClass(Integer.class);
        ArgumentCaptor<Boolean> deletedCaptor = ArgumentCaptor.forClass(Boolean.class);

        when(airplaneService.getAllAirplanes(any(), any(), any(), any())).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/airplanes/all")
                .param("airlineId", "GA")
                .param("model", "A330")
                .param("manufactureYear", "2010")
                .param("isDeleted", "true"));

        verify(airplaneService, times(1)).getAllAirplanes(
                airlineCaptor.capture(),
                modelCaptor.capture(),
                yearCaptor.capture(),
                deletedCaptor.capture()
        );

        assertEquals("GA", airlineCaptor.getValue());
        assertEquals("A330", modelCaptor.getValue());
        assertEquals(2010, yearCaptor.getValue());
        assertEquals(true, deletedCaptor.getValue());
    }



    // --- Tes GET /{id} ---
    @Test
    void testGetAirplaneById_Success() throws Exception {
        when(airplaneService.getAirplaneById("PK-GAA")).thenReturn(mockResponse);

        mockMvc.perform(get("/api/airplanes/PK-GAA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Success"))
                .andExpect(jsonPath("$.data.model").value("A330"));
    }
    
    @Test
    void testGetAirplaneById_NotFound() throws Exception {
        when(airplaneService.getAirplaneById("NOT-FOUND"))
                .thenThrow(new RuntimeException("Airplane not found"));
        
        mockMvc.perform(get("/api/airplanes/NOT-FOUND"))
                .andExpect(status().isNotFound()) 
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Airplane not found"));
    }


    // --- Tes POST /create ---
    @Test
    void testCreateAirplane_Success() throws Exception {
        when(airplaneService.createAirplane(org.mockito.Mockito.any(AirplaneCreateRequest.class))).thenReturn(mockResponse);

        mockMvc.perform(post("/api/airplanes/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest))) 
                .andExpect(status().isCreated()) 
                .andExpect(jsonPath("$.status").value(201))
                .andExpect(jsonPath("$.message").value("Airplane registered successfully!"))
                .andExpect(jsonPath("$.data.id").value("PK-GAA"));
    }
    
    @Test
    void testCreateAirplane_ValidationFailure() throws Exception {
        AirplaneCreateRequest badRequest = new AirplaneCreateRequest();

        mockMvc.perform(post("/api/airplanes/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(badRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message", not(emptyOrNullString())));
        
        verify(airplaneService, never()).createAirplane(any());
    }

    @Test
    void testCreateAirplane_ServiceFailure() throws Exception {
        when(airplaneService.createAirplane(any(AirplaneCreateRequest.class)))
                .thenThrow(new RuntimeException("Airline not found"));

        mockMvc.perform(post("/api/airplanes/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value("Airline not found"));
    }



    // --- Tes PUT /{id}/update --
    @Test
    void testUpdateAirplane_ValidationFailure() throws Exception {
        AirplaneUpdateRequest badRequest = new AirplaneUpdateRequest(); 
        
        mockMvc.perform(put("/api/airplanes/PK-GAA/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(badRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
        
        verify(airplaneService, never()).updateAirplane(any()); 
    }
    
    // --- Tes POST /{id}/delete ---
    
    @Test
    void testDeleteAirplane_Success() throws Exception {
        doNothing().when(airplaneService).deleteAirplane("PK-GAA"); 

        mockMvc.perform(post("/api/airplanes/PK-GAA/delete"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Airplane deactivated successfully!"));
        
        verify(airplaneService, times(1)).deleteAirplane("PK-GAA");
    }

    @Test
    void testDeleteAirplane_Failure() throws Exception {
        doThrow(new RuntimeException("Airplane has active flights"))
                .when(airplaneService).deleteAirplane("PK-GAA");

        mockMvc.perform(post("/api/airplanes/PK-GAA/delete"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Airplane has active flights"));
    }

    // --- Tes POST /{id}/activate ---

    @Test
    void testActivateAirplane_Success() throws Exception {
        doNothing().when(airplaneService).activateAirplane("PK-GAA");

        mockMvc.perform(post("/api/airplanes/PK-GAA/activate"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Airplane activated successfully!"));
        
        verify(airplaneService, times(1)).activateAirplane("PK-GAA");
    }
    
    @Test
    void testActivateAirplane_Failure() throws Exception {
        doThrow(new RuntimeException("Airplane is already active"))
                .when(airplaneService).activateAirplane("PK-GAA");

        mockMvc.perform(post("/api/airplanes/PK-GAA/activate"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Airplane is already active"));
    }
}