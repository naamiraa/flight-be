package apap.ti._5.flight_2306165931_be.restservice;

import apap.ti._5.flight_2306165931_be.model.ClassFlight;
import apap.ti._5.flight_2306165931_be.model.Flight;
import apap.ti._5.flight_2306165931_be.repository.ClassFlightRepository;
import apap.ti._5.flight_2306165931_be.repository.FlightRepository;
import apap.ti._5.flight_2306165931_be.restdto.response.ClassFlightResponseDTO;
import apap.ti._5.flight_2306165931_be.restservice.classflight.ClassFlightRestServiceImpl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClassFlightServiceImplTest {

    @Mock
    private ClassFlightRepository classFlightRepository;
    
    @Mock
    private FlightRepository flightRepository;

    @InjectMocks
    private ClassFlightRestServiceImpl classFlightService;

    private Flight mockFlight;
    private ClassFlight cfEcon;
    private ClassFlight cfBiz;

    @BeforeEach
    void setUp() {
        mockFlight = new Flight();
        mockFlight.setId("GA123");

        cfEcon = new ClassFlight();
        cfEcon.setId(1);
        cfEcon.setFlight(mockFlight);
        cfEcon.setClassType("Economy");
        cfEcon.setSeatCapacity(150);
        cfEcon.setAvailableSeats(50);
        cfEcon.setPrice(new BigDecimal("100.00"));

        cfBiz = new ClassFlight();
        cfBiz.setId(2); 
        cfBiz.setFlight(mockFlight);
        cfBiz.setClassType("Business");
        cfBiz.setSeatCapacity(30);
        cfBiz.setAvailableSeats(10);
        cfBiz.setPrice(new BigDecimal("300.00"));
    }


    @Test
    void testGetClassesByFlightId_Success_ShouldReturnDTOList() {
      
        when(flightRepository.findById("GA123")).thenReturn(Optional.of(mockFlight));
        when(classFlightRepository.findByFlight_Id("GA123")).thenReturn(List.of(cfEcon, cfBiz));

        List<ClassFlightResponseDTO> result = classFlightService.getClassesByFlightId("GA123");

        assertNotNull(result);
        assertEquals(2, result.size(), "Harus ada 2 class flight");

        assertEquals(1, result.get(0).getId());
        assertEquals("Economy", result.get(0).getClassType());
        assertEquals(new BigDecimal("100.00"), result.get(0).getPrice());
        
        assertEquals(2, result.get(1).getId());
        assertEquals("Business", result.get(1).getClassType());
        assertEquals(30, result.get(1).getSeatCapacity());

        verify(flightRepository, times(1)).findById("GA123");
        verify(classFlightRepository, times(1)).findByFlight_Id("GA123");
    }


    @Test
    void testGetClassesByFlightId_FlightNotFound_ShouldThrowException() {

        when(flightRepository.findById("NOT-FOUND")).thenReturn(Optional.empty());

        Exception exception = assertThrows(RuntimeException.class, () -> {
            classFlightService.getClassesByFlightId("NOT-FOUND");
        });

        assertEquals("Flight not found: NOT-FOUND", exception.getMessage());

        verify(flightRepository, times(1)).findById("NOT-FOUND");
        verify(classFlightRepository, never()).findByFlight_Id(anyString());
    }

    @Test
    void testGetClassesByFlightId_NoClassesFound_ShouldReturnEmptyList() {

        when(flightRepository.findById("GA123")).thenReturn(Optional.of(mockFlight));
        when(classFlightRepository.findByFlight_Id("GA123")).thenReturn(Collections.emptyList());

        List<ClassFlightResponseDTO> result = classFlightService.getClassesByFlightId("GA123");

        assertNotNull(result);
        assertTrue(result.isEmpty(), "List harusnya kosong");

        verify(flightRepository, times(1)).findById("GA123");
        verify(classFlightRepository, times(1)).findByFlight_Id("GA123");
    }
}