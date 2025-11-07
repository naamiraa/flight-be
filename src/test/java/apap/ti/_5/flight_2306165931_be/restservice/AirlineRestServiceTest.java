package apap.ti._5.flight_2306165931_be.restservice;

import apap.ti._5.flight_2306165931_be.model.Airline; 
import apap.ti._5.flight_2306165931_be.repository.AirlineRepository;
import apap.ti._5.flight_2306165931_be.restdto.response.AirlineResponse;
import apap.ti._5.flight_2306165931_be.restservice.airline.AirlineRestServiceImpl;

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
class AirlineServiceImplTest {

    @Mock
    private AirlineRepository airlineRepository; 

    @InjectMocks
    private AirlineRestServiceImpl airlineService; 

    
    @Test
    void whenGetAllAirlines_shouldReturnPopulatedList() {
        
        Airline airline1 = mock(Airline.class);
        when(airline1.getId()).thenReturn("1");
        when(airline1.getName()).thenReturn("Garuda Indonesia");
        when(airline1.getCountry()).thenReturn("Indonesia");

        Airline airline2 = mock(Airline.class);
        when(airline2.getId()).thenReturn("2"); 
        when(airline2.getName()).thenReturn("Singapore Airlines");
        when(airline2.getCountry()).thenReturn("Singapore");

        List<Airline> mockAirlineList = List.of(airline1, airline2);

        when(airlineRepository.findAll()).thenReturn(mockAirlineList);

   
        List<AirlineResponse> responses = airlineService.getAllAirlines();

       
        assertNotNull(responses);
        assertEquals(2, responses.size(), "Jumlah airline response harus 2");

        assertEquals("1", responses.get(0).getId());
        assertEquals("Garuda Indonesia", responses.get(0).getName());
        assertEquals("Indonesia", responses.get(0).getCountry());

        assertEquals("2", responses.get(1).getId());
        assertEquals("Singapore Airlines", responses.get(1).getName());
        assertEquals("Singapore", responses.get(1).getCountry());

        verify(airlineRepository, times(1)).findAll();
    }


    @Test
    void whenGetAllAirlines_repositoryReturnsEmpty_shouldReturnEmptyList() {
    
        when(airlineRepository.findAll()).thenReturn(Collections.emptyList());

        
        List<AirlineResponse> responses = airlineService.getAllAirlines();

      
        assertNotNull(responses, "Response tidak boleh null, harus list kosong");
        assertTrue(responses.isEmpty(), "Response harus berupa list kosong");

        verify(airlineRepository, times(1)).findAll();
    }
}