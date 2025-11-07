package apap.ti._5.flight_2306165931_be.restcontroller;

import apap.ti._5.flight_2306165931_be.restdto.response.SeatResponse;
import apap.ti._5.flight_2306165931_be.restservice.seat.SeatRestService;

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
class SeatControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private SeatRestService seatService;

    private SeatResponse mockSeat1;
    private SeatResponse mockSeat2;
    private List<SeatResponse> mockAvailableList;
    private List<SeatResponse> mockAllList;
    
    private final Integer CLASS_FLIGHT_ID = 1;

    @BeforeEach
    void setUp() {
        mockSeat1 = new SeatResponse();
        mockSeat1.setId(101); 
        mockSeat1.setSeatCode("1A");
        mockSeat1.setIsBooked(false);
        mockSeat1.setClassFlightId(CLASS_FLIGHT_ID);

        mockSeat2 = new SeatResponse();
        mockSeat2.setId(102);
        mockSeat2.setSeatCode("1B");
        mockSeat2.setIsBooked(true);
        mockSeat2.setClassFlightId(CLASS_FLIGHT_ID);
        
        mockAvailableList = List.of(mockSeat1);
        mockAllList = List.of(mockSeat1, mockSeat2);
    }

    // --- Tes GET /available/{classFlightId} ---

    @Test
    void testGetAvailableSeats_Success_DataFound() throws Exception {
        when(seatService.getAvailableSeatsByClassFlightId(CLASS_FLIGHT_ID)).thenReturn(mockAvailableList);
        
        mockMvc.perform(get("/api/seats/available/" + CLASS_FLIGHT_ID)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Success")) 
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].seatCode").value("1A"));
        
        verify(seatService, times(1)).getAvailableSeatsByClassFlightId(CLASS_FLIGHT_ID);
    }


    @Test
    void testGetAvailableSeats_Success_NoDataFound() throws Exception {
        when(seatService.getAvailableSeatsByClassFlightId(CLASS_FLIGHT_ID)).thenReturn(Collections.emptyList());
        
        mockMvc.perform(get("/api/seats/available/" + CLASS_FLIGHT_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("No available seats found")) // Pesan kustom
                .andExpect(jsonPath("$.data", hasSize(0)));
        
        verify(seatService, times(1)).getAvailableSeatsByClassFlightId(CLASS_FLIGHT_ID);
    }
    

    @Test
    void testGetAvailableSeats_ServiceFailure() throws Exception {
        when(seatService.getAvailableSeatsByClassFlightId(CLASS_FLIGHT_ID))
                .thenThrow(new RuntimeException("Database error"));
        
        mockMvc.perform(get("/api/seats/available/" + CLASS_FLIGHT_ID))
                .andExpect(status().isInternalServerError()) // Cek HTTP 500
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value("Database error"));
        
        verify(seatService, times(1)).getAvailableSeatsByClassFlightId(CLASS_FLIGHT_ID);
    }

    // --- Tes GET /all/{classFlightId} ---

    @Test
    void testGetAllSeatsByClass_Success_DataFound() throws Exception {
        when(seatService.getAllSeatsByClassFlightId(CLASS_FLIGHT_ID)).thenReturn(mockAllList);
        
        mockMvc.perform(get("/api/seats/all/" + CLASS_FLIGHT_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Success")) 
                .andExpect(jsonPath("$.data", hasSize(2)))
                .andExpect(jsonPath("$.data[0].seatCode").value("1A"))
                .andExpect(jsonPath("$.data[1].seatCode").value("1B"));
        
        verify(seatService, times(1)).getAllSeatsByClassFlightId(CLASS_FLIGHT_ID);
    }


    @Test
    void testGetAllSeatsByClass_Success_NoDataFound() throws Exception {
        when(seatService.getAllSeatsByClassFlightId(CLASS_FLIGHT_ID)).thenReturn(Collections.emptyList());
        
        mockMvc.perform(get("/api/seats/all/" + CLASS_FLIGHT_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("No seats found for this class")) // Pesan kustom
                .andExpect(jsonPath("$.data", hasSize(0)));
        
        verify(seatService, times(1)).getAllSeatsByClassFlightId(CLASS_FLIGHT_ID);
    }

    @Test
    void testGetAllSeatsByClass_ServiceFailure() throws Exception {
        when(seatService.getAllSeatsByClassFlightId(CLASS_FLIGHT_ID))
                .thenThrow(new RuntimeException("Database error"));
        
        mockMvc.perform(get("/api/seats/all/" + CLASS_FLIGHT_ID))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value("Database error"));
        
        verify(seatService, times(1)).getAllSeatsByClassFlightId(CLASS_FLIGHT_ID);
    }
}