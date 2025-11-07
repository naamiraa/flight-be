package apap.ti._5.flight_2306165931_be.restservice;

import apap.ti._5.flight_2306165931_be.model.Passenger;
import apap.ti._5.flight_2306165931_be.repository.PassengerRepository;
import apap.ti._5.flight_2306165931_be.restdto.request.Passenger.PassengerCreateRequest;
import apap.ti._5.flight_2306165931_be.restdto.response.PassengerResponseDTO;
import apap.ti._5.flight_2306165931_be.restservice.passenger.PassengerRestServiceImpl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PassengerServiceImplTest {

    @Mock
    private PassengerRepository passengerRepository;

    @InjectMocks
    private PassengerRestServiceImpl passengerService;

    private Passenger p1_Male, p2_Female, p3_Other, p4_Unknown;
    private List<Passenger> allPassengers;
    private LocalDate testDate = LocalDate.now().minusYears(20);

    @BeforeEach
    void setUp() {
        p1_Male = new Passenger();
        p1_Male.setId("P1");
        p1_Male.setFullName("John Doe");
        p1_Male.setBirthDate(testDate);
        p1_Male.setGender(1);
        p1_Male.setIdPassport("A123");

        p2_Female = new Passenger();
        p2_Female.setId("P2");
        p2_Female.setFullName("Jane Smith");
        p2_Female.setBirthDate(testDate);
        p2_Female.setGender(2);
        p2_Female.setIdPassport("B456");

        p3_Other = new Passenger();
        p3_Other.setId("P3");
        p3_Other.setFullName("Alex Johnson");
        p3_Other.setBirthDate(testDate);
        p3_Other.setGender(3);
        p3_Other.setIdPassport("C789");

        p4_Unknown = new Passenger();
        p4_Unknown.setId("P4");
        p4_Unknown.setFullName("Baby Doe");
        p4_Unknown.setBirthDate(testDate);
        p4_Unknown.setGender(99);
        p4_Unknown.setIdPassport("D000");

        allPassengers = List.of(p1_Male, p2_Female, p3_Other, p4_Unknown);
    }


    @Test
    void testCreatePassenger_Success() {
        PassengerCreateRequest request = new PassengerCreateRequest();
        request.setFullName("New Passenger");
        request.setBirthDate(testDate);
        request.setGender(1);
        request.setIdPassport("N123");

        ArgumentCaptor<Passenger> passengerCaptor = ArgumentCaptor.forClass(Passenger.class);
        
        Passenger savedPassenger = new Passenger();
        savedPassenger.setId("P-NEW");
        savedPassenger.setFullName("New Passenger");
        savedPassenger.setBirthDate(testDate);
        savedPassenger.setGender(1);
        savedPassenger.setIdPassport("N123");      

        when(passengerRepository.save(passengerCaptor.capture())).thenReturn(savedPassenger);

        PassengerResponseDTO result = passengerService.createPassenger(request);

     
        assertNotNull(result);
        assertEquals("P-NEW", result.getId());
        assertEquals("New Passenger", result.getFullName());
        assertEquals("Male", result.getGender());

        Passenger capturedPassenger = passengerCaptor.getValue();
        assertNull(capturedPassenger.getId()); 
        assertEquals("New Passenger", capturedPassenger.getFullName());
        assertEquals("N123", capturedPassenger.getIdPassport());
        
        verify(passengerRepository, times(1)).save(any(Passenger.class));
    }

  
    @Test
    void testGetAllPassengers_WithSearch_ShouldCallFindBy() {
        String search = "Doe";
        when(passengerRepository.findByFullNameContainingIgnoreCaseOrIdPassportContainingIgnoreCase(search, search))
                .thenReturn(List.of(p1_Male, p4_Unknown));

        List<PassengerResponseDTO> result = passengerService.getAllPassengers(search);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("John Doe", result.get(0).getFullName());
        assertEquals("Baby Doe", result.get(1).getFullName());

        verify(passengerRepository, times(1)).findByFullNameContainingIgnoreCaseOrIdPassportContainingIgnoreCase(search, search);
        verify(passengerRepository, never()).findAll();
    }

 
    @Test
    void testGetAllPassengers_NullSearch_ShouldCallFindAll_And_CoverAllGenders() {
        when(passengerRepository.findAll()).thenReturn(allPassengers);

        List<PassengerResponseDTO> result = passengerService.getAllPassengers(null);

        assertNotNull(result);
        assertEquals(4, result.size());

        assertEquals("Male", result.get(0).getGender());    // Case 1
        assertEquals("Female", result.get(1).getGender());  // Case 2
        assertEquals("Other", result.get(2).getGender());   // Case 3
        assertEquals("Unknown", result.get(3).getGender()); // Default

        verify(passengerRepository, times(1)).findAll();
        verify(passengerRepository, never()).findByFullNameContainingIgnoreCaseOrIdPassportContainingIgnoreCase(anyString(), anyString());
    }

 
    @Test
    void testGetAllPassengers_BlankSearch_ShouldCallFindAll() {
        String search = "   "; 
        when(passengerRepository.findAll()).thenReturn(allPassengers);

        List<PassengerResponseDTO> result = passengerService.getAllPassengers(search);

        assertNotNull(result);
        assertEquals(4, result.size());

        verify(passengerRepository, times(1)).findAll();
        verify(passengerRepository, never()).findByFullNameContainingIgnoreCaseOrIdPassportContainingIgnoreCase(anyString(), anyString());
    }
}