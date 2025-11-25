package apap.ti._5.flight_2306165931_be.restcontroller;

import apap.ti._5.flight_2306165931_be.restdto.request.ClassFlight.ClassFlightRequest;
import apap.ti._5.flight_2306165931_be.restdto.request.Flight.FlightCreateRequest;
import apap.ti._5.flight_2306165931_be.restdto.response.ClassFlightResponseDTO;
import apap.ti._5.flight_2306165931_be.restdto.response.FlightDetailResponse;
import apap.ti._5.flight_2306165931_be.restdto.response.FlightResponse;
import apap.ti._5.flight_2306165931_be.restservice.classflight.ClassFlightRestService;
import apap.ti._5.flight_2306165931_be.restservice.flight.FlightRestService;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class FlightControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private FlightRestService flightService;
    
    @MockBean
    private ClassFlightRestService classFlightService;

    private FlightResponse mockFlightResponse;
    private FlightDetailResponse mockFlightDetailResponse;
    private FlightCreateRequest validFlightCreateRequest;
    private ClassFlightResponseDTO mockClassFlightResponse;

    @BeforeEach
    void setUp() {
        mockFlightResponse = new FlightResponse();
        mockFlightResponse.setId("GA123");
        mockFlightResponse.setOriginAirportCode("CGK");
        
        mockFlightDetailResponse = new FlightDetailResponse();
        mockFlightDetailResponse.setId("GA123");
        mockFlightDetailResponse.setOriginAirportCode("CGK");
        mockFlightDetailResponse.setStatus("Scheduled");

        mockClassFlightResponse = new ClassFlightResponseDTO();
        mockClassFlightResponse.setId(1);
        mockClassFlightResponse.setClassType("Economy");

       
        ClassFlightRequest mockClassRequest = new ClassFlightRequest();
        mockClassRequest.setClassType("Economy");
        mockClassRequest.setSeatCapacity(150);
        mockClassRequest.setPrice(new BigDecimal("100"));
        
        validFlightCreateRequest = new FlightCreateRequest();
        validFlightCreateRequest.setAirlineId("GA");
        validFlightCreateRequest.setAirplaneId("PK-GAA");
        validFlightCreateRequest.setOriginAirportCode("CGK");
        validFlightCreateRequest.setDestinationAirportCode("DPS");
        validFlightCreateRequest.setDepartureTime(LocalDateTime.now().plusDays(1));
        validFlightCreateRequest.setArrivalTime(LocalDateTime.now().plusDays(1).plusHours(2));
        validFlightCreateRequest.setClasses(List.of(mockClassRequest));
        validFlightCreateRequest.setTerminal("T3");
        validFlightCreateRequest.setGate("G5"); 
        validFlightCreateRequest.setBaggageAllowance(20);
        validFlightCreateRequest.setFacilities("Wi-Fi");
    }

    // --- Tes GET /all ---

    @Test
    void testGetAllFlights_Success_DataFound() throws Exception {
        when(flightService.getAllFlights(any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(List.of(mockFlightResponse));
        
        mockMvc.perform(get("/api/flights/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Success"))
                .andExpect(jsonPath("$.data", hasSize(1)));
    }

    @Test
    void testGetAllFlights_Success_NoDataFound() throws Exception {
        when(flightService.getAllFlights(any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(Collections.emptyList());
        
        mockMvc.perform(get("/api/flights/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("No flights found"))
                .andExpect(jsonPath("$.data", hasSize(0)));
    }

    @Test
    void testGetAllFlights_ServiceFailure() throws Exception {
        when(flightService.getAllFlights(any(), any(), any(), any(), any(), any(), any()))
                .thenThrow(new RuntimeException("Database error"));

        mockMvc.perform(get("/api/flights/all"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value("Database error"));
    }

    // --- Tes GET /{id} (getFlightDetail) ---

    @Test
    void testGetFlightDetail_Success() throws Exception {
        when(flightService.getFlightDetail("GA123")).thenReturn(mockFlightDetailResponse);

        mockMvc.perform(get("/api/flights/GA123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Success"))
                .andExpect(jsonPath("$.data.id").value("GA123"));
    }

    @Test
    void testGetFlightDetail_NotFound() throws Exception {
        when(flightService.getFlightDetail("NOT-FOUND"))
                .thenThrow(new RuntimeException("Flight not found"));
        
        mockMvc.perform(get("/api/flights/NOT-FOUND"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Flight not found"));
    }

    // --- Tes POST /create ---
    
    @Test
    void testCreateFlight_Success() throws Exception {
        when(flightService.createFlight(any(FlightCreateRequest.class))).thenReturn(mockFlightResponse);

        mockMvc.perform(post("/api/flights/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validFlightCreateRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value(201))
                .andExpect(jsonPath("$.message").value("Flight created successfully!"));
    }
    
    @Test
    void testCreateFlight_ValidationFailure() throws Exception {
        FlightCreateRequest badRequest = new FlightCreateRequest(); 
        
        mockMvc.perform(post("/api/flights/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(badRequest)))
                .andExpect(status().isBadRequest()) 
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message", not(emptyOrNullString())));
        
        verify(flightService, never()).createFlight(any());
    }

    @Test
    void testCreateFlight_ServiceFailure() throws Exception {
        when(flightService.createFlight(any(FlightCreateRequest.class)))
                .thenThrow(new RuntimeException("Airplane overlap"));
        
        mockMvc.perform(post("/api/flights/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validFlightCreateRequest)))
                .andExpect(status().isBadRequest()) 
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Airplane overlap"));
    }

    // --- Tes GET /{id}/update (getFlightForUpdate) ---

    @Test
    void testGetFlightForUpdate_Success() throws Exception {
        when(flightService.getFlightById("GA123")).thenReturn(mockFlightResponse);
        
        mockMvc.perform(get("/api/flights/GA123/update"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Success"))
                .andExpect(jsonPath("$.data.id").value("GA123"));
    }
    
    @Test
    void testGetFlightForUpdate_NotFound() throws Exception {
        when(flightService.getFlightById("NOT-FOUND"))
                .thenThrow(new RuntimeException("Flight not found"));
        
        mockMvc.perform(get("/api/flights/NOT-FOUND/update"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Flight not found"));
    }

    // --- Tes PUT /{id}/update ---

//     @Test
//     void testUpdateFlight_Success() throws Exception {
//         when(flightService.updateFlight(eq("GA123"), any(FlightCreateRequest.class)))
//                 .thenReturn(mockFlightResponse);
        
//         mockMvc.perform(put("/api/flights/GA123/update")
//                 .contentType(MediaType.APPLICATION_JSON)
//                 .content(objectMapper.writeValueAsString(validFlightCreateRequest)))
//                 .andExpect(status().isOk())
//                 .andExpect(jsonPath("$.message").value("Flight updated successfully"));
//     }

//     @Test
//     void testUpdateFlight_ValidationFailure() throws Exception {
//         FlightCreateRequest badRequest = new FlightCreateRequest();
        
//         mockMvc.perform(put("/api/flights/GA123/update")
//                 .contentType(MediaType.APPLICATION_JSON)
//                 .content(objectMapper.writeValueAsString(badRequest)))
//                 .andExpect(status().isBadRequest()) 
//                 .andExpect(jsonPath("$.status").value(400));
        
//         verify(flightService, never()).updateFlight(anyString(), any());
//     }
    
//     @Test
//     void testUpdateFlight_ServiceFailure() throws Exception {
//         when(flightService.updateFlight(eq("GA123"), any(FlightCreateRequest.class)))
//                 .thenThrow(new RuntimeException("Airplane overlap"));
        
//         mockMvc.perform(put("/api/flights/GA123/update")
//                 .contentType(MediaType.APPLICATION_JSON)
//                 .content(objectMapper.writeValueAsString(validFlightCreateRequest)))
//                 .andExpect(status().isBadRequest())
//                 .andExpect(jsonPath("$.message").value("Airplane overlap"));
//     }

    // --- Tes POST /{id}/delete (cancelFlight) ---

    @Test
    void testCancelFlight_Success() throws Exception {
        doNothing().when(flightService).cancelFlight("GA123");

        mockMvc.perform(post("/api/flights/GA123/delete"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Flight cancelled successfully"));
        
        verify(flightService, times(1)).cancelFlight("GA123");
    }

    @Test
    void testCancelFlight_Failure() throws Exception {
        doThrow(new RuntimeException("Flight is in progress"))
                .when(flightService).cancelFlight("GA123");
        
        mockMvc.perform(post("/api/flights/GA123/delete"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Flight is in progress"));
    }

    // --- Tes GET /{flightId}/classes ---
    
    @Test
    void testGetClassesForFlight_Success_DataFound() throws Exception {
        when(classFlightService.getClassesByFlightId("GA123"))
                .thenReturn(List.of(mockClassFlightResponse));
        
        mockMvc.perform(get("/api/flights/GA123/classes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Success"))
                .andExpect(jsonPath("$.data", hasSize(1)));
    }

    @Test
    void testGetClassesForFlight_Success_NoDataFound() throws Exception {
        when(classFlightService.getClassesByFlightId("GA123"))
                .thenReturn(Collections.emptyList());
        
        mockMvc.perform(get("/api/flights/GA123/classes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("No classes found for this flight"))
                .andExpect(jsonPath("$.data", hasSize(0)));
    }

    @Test
    void testGetClassesForFlight_FlightNotFound() throws Exception {
        when(classFlightService.getClassesByFlightId("NOT-FOUND"))
                .thenThrow(new RuntimeException("Flight not found"));
        
        mockMvc.perform(get("/api/flights/NOT-FOUND/classes"))
                .andExpect(status().isNotFound()) 
                .andExpect(jsonPath("$.message").value("Flight not found"));
    }
    
}