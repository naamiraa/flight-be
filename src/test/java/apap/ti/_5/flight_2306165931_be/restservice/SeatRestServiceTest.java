package apap.ti._5.flight_2306165931_be.restservice;

import apap.ti._5.flight_2306165931_be.model.ClassFlight;
import apap.ti._5.flight_2306165931_be.model.Seat;
import apap.ti._5.flight_2306165931_be.repository.SeatRepository;
import apap.ti._5.flight_2306165931_be.restdto.response.SeatResponse;
import apap.ti._5.flight_2306165931_be.restservice.seat.SeatRestServiceImpl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SeatServiceImplTest {

    @Mock
    private SeatRepository seatRepository;

    @InjectMocks
    private SeatRestServiceImpl seatService;

    private ClassFlight mockClassFlight;
    private Seat seat1_Available;
    private Seat seat2_Booked;
    private final Integer CLASS_FLIGHT_ID = 1;

    @BeforeEach
    void setUp() {
        mockClassFlight = new ClassFlight();
        mockClassFlight.setId(CLASS_FLIGHT_ID);

        seat1_Available = new Seat();
        seat1_Available.setId(101);
        seat1_Available.setSeatCode("1A");
        seat1_Available.setIsBooked(false);
        seat1_Available.setClassFlight(mockClassFlight);

        seat2_Booked = new Seat();
        seat2_Booked.setId(102);
        seat2_Booked.setSeatCode("1B");
        seat2_Booked.setIsBooked(true);
        seat2_Booked.setClassFlight(mockClassFlight);
    }

    
    @Test
    void testGetAvailableSeatsByClassFlightId_ShouldReturnOnlyAvailableSeats() {
      
        List<Seat> availableSeats = List.of(seat1_Available);
        when(seatRepository.findByClassFlight_IdAndIsBookedFalse(CLASS_FLIGHT_ID))
                .thenReturn(availableSeats);

        List<SeatResponse> result = seatService.getAvailableSeatsByClassFlightId(CLASS_FLIGHT_ID);

        assertNotNull(result);
        assertEquals(1, result.size());
        
        assertEquals(101, result.get(0).getId());
        assertEquals("1A", result.get(0).getSeatCode());
        assertFalse(result.get(0).getIsBooked());
        assertEquals(CLASS_FLIGHT_ID, result.get(0).getClassFlightId());

        verify(seatRepository, times(1)).findByClassFlight_IdAndIsBookedFalse(CLASS_FLIGHT_ID);
        verify(seatRepository, never()).findByClassFlight_Id(anyInt()); 
    }

    
    @Test
    void testGetAvailableSeatsByClassFlightId_NoSeats_ShouldReturnEmptyList() {
        when(seatRepository.findByClassFlight_IdAndIsBookedFalse(CLASS_FLIGHT_ID))
                .thenReturn(Collections.emptyList());

        List<SeatResponse> result = seatService.getAvailableSeatsByClassFlightId(CLASS_FLIGHT_ID);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(seatRepository, times(1)).findByClassFlight_IdAndIsBookedFalse(CLASS_FLIGHT_ID);
    }

    
    @Test
    void testGetAllSeatsByClassFlightId_ShouldReturnAllSeats() {
        List<Seat> allSeats = List.of(seat1_Available, seat2_Booked);
        when(seatRepository.findByClassFlight_Id(CLASS_FLIGHT_ID)).thenReturn(allSeats);

        List<SeatResponse> result = seatService.getAllSeatsByClassFlightId(CLASS_FLIGHT_ID);

        assertNotNull(result);
        assertEquals(2, result.size());

        assertEquals("1A", result.get(0).getSeatCode());
        assertFalse(result.get(0).getIsBooked());

        assertEquals("1B", result.get(1).getSeatCode());
        assertTrue(result.get(1).getIsBooked());

        verify(seatRepository, times(1)).findByClassFlight_Id(CLASS_FLIGHT_ID);
        verify(seatRepository, never()).findByClassFlight_IdAndIsBookedFalse(anyInt()); // Pastikan method lain tidak dipanggil
    }

    
    @Test
    void testGetAllSeatsByClassFlightId_NoSeats_ShouldReturnEmptyList() {
        when(seatRepository.findByClassFlight_Id(CLASS_FLIGHT_ID))
                .thenReturn(Collections.emptyList());

        List<SeatResponse> result = seatService.getAllSeatsByClassFlightId(CLASS_FLIGHT_ID);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(seatRepository, times(1)).findByClassFlight_Id(CLASS_FLIGHT_ID);
    }
}