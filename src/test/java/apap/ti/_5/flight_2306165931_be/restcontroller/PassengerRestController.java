package apap.ti._5.flight_2306165931_be.restcontroller;

import apap.ti._5.flight_2306165931_be.restdto.request.Passenger.PassengerCreateRequest;
import apap.ti._5.flight_2306165931_be.restdto.response.PassengerResponseDTO;
import apap.ti._5.flight_2306165931_be.restservice.passenger.PassengerRestService;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc 
class PassengerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private PassengerRestService passengerService; 

    private PassengerResponseDTO mockResponse;
    private PassengerCreateRequest validCreateRequest;

    @BeforeEach
    void setUp() {
        mockResponse = new PassengerResponseDTO();
        mockResponse.setId("P1");
        mockResponse.setFullName("John Doe");
        mockResponse.setGender("Male");

        validCreateRequest = new PassengerCreateRequest();
        validCreateRequest.setFullName("John Doe");
        validCreateRequest.setBirthDate(LocalDate.now().minusYears(25)); 
        validCreateRequest.setGender(1); 
        validCreateRequest.setIdPassport("A12345678");
    }

    // --- Tes POST /create ---

    @Test
    void testCreatePassenger_Success() throws Exception {
        when(passengerService.createPassenger(any(PassengerCreateRequest.class))).thenReturn(mockResponse);

        mockMvc.perform(post("/api/passengers/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validCreateRequest)))
                .andExpect(status().isCreated()) 
                .andExpect(jsonPath("$.status").value(201))
                .andExpect(jsonPath("$.message").value("Passenger created"))
                .andExpect(jsonPath("$.data.id").value("P1"));
        
        verify(passengerService, times(1)).createPassenger(any(PassengerCreateRequest.class));
    }

    
    @Test
    void testCreatePassenger_ValidationFailure() throws Exception {
        PassengerCreateRequest badRequest = new PassengerCreateRequest(); 

        mockMvc.perform(post("/api/passengers/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(badRequest)))
                .andExpect(status().isBadRequest()) 
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message", not(emptyOrNullString())))
                .andExpect(jsonPath("$.message", containsString("; "))); 
  
        verify(passengerService, never()).createPassenger(any());
    }


    @Test
    void testCreatePassenger_ServiceFailure() throws Exception {

        when(passengerService.createPassenger(any(PassengerCreateRequest.class)))
                .thenThrow(new RuntimeException("Database constraint violation"));

        mockMvc.perform(post("/api/passengers/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validCreateRequest))) 
                .andExpect(status().isBadRequest()) 
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Database constraint violation"));
        
        verify(passengerService, times(1)).createPassenger(any(PassengerCreateRequest.class));
    }

    // --- Tes GET /all ---


    @Test
    void testGetAllPassengers_Success_DataFound() throws Exception {
        when(passengerService.getAllPassengers("test")).thenReturn(List.of(mockResponse));
        
        mockMvc.perform(get("/api/passengers/all")
                .param("search", "test")) 
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Success"))
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].id").value("P1"));

        verify(passengerService, times(1)).getAllPassengers("test");
    }


    @Test
    void testGetAllPassengers_Success_NoDataFound() throws Exception {
        when(passengerService.getAllPassengers(null)).thenReturn(Collections.emptyList());
        
        mockMvc.perform(get("/api/passengers/all")) 
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("No passengers found"))
                .andExpect(jsonPath("$.data", hasSize(0)));

        verify(passengerService, times(1)).getAllPassengers(null);
    }
    

    @Test
    void testGetAllPassengers_ServiceFailure() throws Exception {
        when(passengerService.getAllPassengers(null)).thenThrow(new RuntimeException("Server connection failed"));
        
        mockMvc.perform(get("/api/passengers/all"))
                .andExpect(status().isInternalServerError()) 
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value("Server connection failed"));
        
        verify(passengerService, times(1)).getAllPassengers(null);
    }
}