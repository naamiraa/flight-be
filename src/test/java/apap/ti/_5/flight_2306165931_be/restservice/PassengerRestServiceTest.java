package apap.ti._5.flight_2306165931_be.restservice;

import apap.ti._5.flight_2306165931_be.model.Passenger;
import apap.ti._5.flight_2306165931_be.repository.PassengerRepository;
import apap.ti._5.flight_2306165931_be.restdto.request.Passenger.PassengerCreateRequest;
import apap.ti._5.flight_2306165931_be.restdto.response.PassengerResponseDTO;
import apap.ti._5.flight_2306165931_be.restservice.passenger.PassengerRestServiceImpl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PassengerRestServiceImplTest {

    @Mock
    private PassengerRepository passengerRepository;

    @InjectMocks
    private PassengerRestServiceImpl passengerService;

    private Passenger passenger1;
    private Passenger passenger2;
    private PassengerCreateRequest createRequest;

    @BeforeEach
    void setUp() {
        passenger1 = Passenger.builder()
                .id("pass-1")
                .fullName("John Doe")
                .birthDate(LocalDate.of(1990, 5, 15))
                .gender(1) // Male
                .idPassport("A12345678")
                .build();

        passenger2 = Passenger.builder()
                .id("pass-2")
                .fullName("Jane Smith")
                .birthDate(LocalDate.of(1995, 8, 20))
                .gender(2) // Female
                .idPassport("B98765432")
                .build();

        createRequest = new PassengerCreateRequest();
        createRequest.setFullName("John Doe");
        createRequest.setBirthDate(LocalDate.of(1990, 5, 15));
        createRequest.setGender(1);
        createRequest.setIdPassport("A12345678");
    }

    @Test
    void testCreatePassenger_ValidRequest_ReturnsPassenger() {
        // Arrange
        when(passengerRepository.save(any(Passenger.class))).thenReturn(passenger1);

        // Act
        PassengerResponseDTO result = passengerService.createPassenger(createRequest);

        // Assert
        assertNotNull(result);
        assertEquals("pass-1", result.getId());
        assertEquals("John Doe", result.getFullName());
        assertEquals(LocalDate.of(1990, 5, 15), result.getBirthDate());
        assertEquals("Male", result.getGender());
        assertEquals("A12345678", result.getIdPassport());
        verify(passengerRepository, times(1)).save(any(Passenger.class));
    }

    @Test
    void testCreatePassenger_FemaleGender_ReturnsCorrectGender() {
        // Arrange
        createRequest.setGender(2);
        passenger1.setGender(2);
        when(passengerRepository.save(any(Passenger.class))).thenReturn(passenger1);

        // Act
        PassengerResponseDTO result = passengerService.createPassenger(createRequest);

        // Assert
        assertEquals("Female", result.getGender());
    }

    @Test
    void testCreatePassenger_OtherGender_ReturnsCorrectGender() {
        // Arrange
        createRequest.setGender(3);
        passenger1.setGender(3);
        when(passengerRepository.save(any(Passenger.class))).thenReturn(passenger1);

        // Act
        PassengerResponseDTO result = passengerService.createPassenger(createRequest);

        // Assert
        assertEquals("Other", result.getGender());
    }

    @Test
    void testCreatePassenger_UnknownGender_ReturnsUnknown() {
        // Arrange
        createRequest.setGender(99);
        passenger1.setGender(99);
        when(passengerRepository.save(any(Passenger.class))).thenReturn(passenger1);

        // Act
        PassengerResponseDTO result = passengerService.createPassenger(createRequest);

        // Assert
        assertEquals("Unknown", result.getGender());
    }

    @Test
    void testGetAllPassengers_NoSearch_ReturnsAllPassengers() {
        // Arrange
        when(passengerRepository.findAll()).thenReturn(Arrays.asList(passenger1, passenger2));

        // Act
        List<PassengerResponseDTO> result = passengerService.getAllPassengers(null);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("John Doe", result.get(0).getFullName());
        assertEquals("Jane Smith", result.get(1).getFullName());
        verify(passengerRepository, times(1)).findAll();
        verify(passengerRepository, never()).findByFullNameContainingIgnoreCaseOrIdPassportContainingIgnoreCase(anyString(), anyString());
    }

    @Test
    void testGetAllPassengers_EmptySearch_ReturnsAllPassengers() {
        // Arrange
        when(passengerRepository.findAll()).thenReturn(Arrays.asList(passenger1, passenger2));

        // Act
        List<PassengerResponseDTO> result = passengerService.getAllPassengers("");

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(passengerRepository, times(1)).findAll();
    }

    @Test
    void testGetAllPassengers_BlankSearch_ReturnsAllPassengers() {
        // Arrange
        when(passengerRepository.findAll()).thenReturn(Arrays.asList(passenger1, passenger2));

        // Act
        List<PassengerResponseDTO> result = passengerService.getAllPassengers("   ");

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(passengerRepository, times(1)).findAll();
    }

    @Test
    void testGetAllPassengers_WithSearch_ReturnsFilteredPassengers() {
        // Arrange
        when(passengerRepository.findByFullNameContainingIgnoreCaseOrIdPassportContainingIgnoreCase("John", "John"))
                .thenReturn(Arrays.asList(passenger1));

        // Act
        List<PassengerResponseDTO> result = passengerService.getAllPassengers("John");

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("John Doe", result.get(0).getFullName());
        verify(passengerRepository, times(1))
                .findByFullNameContainingIgnoreCaseOrIdPassportContainingIgnoreCase("John", "John");
        verify(passengerRepository, never()).findAll();
    }

    @Test
    void testGetAllPassengers_SearchByPassport_ReturnsMatchingPassenger() {
        // Arrange
        when(passengerRepository.findByFullNameContainingIgnoreCaseOrIdPassportContainingIgnoreCase("A123", "A123"))
                .thenReturn(Arrays.asList(passenger1));

        // Act
        List<PassengerResponseDTO> result = passengerService.getAllPassengers("A123");

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("A12345678", result.get(0).getIdPassport());
    }

    @Test
    void testGetAllPassengers_NoResults_ReturnsEmptyList() {
        // Arrange
        when(passengerRepository.findByFullNameContainingIgnoreCaseOrIdPassportContainingIgnoreCase("XYZ", "XYZ"))
                .thenReturn(new ArrayList<>());

        // Act
        List<PassengerResponseDTO> result = passengerService.getAllPassengers("XYZ");

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetAllPassengers_EmptyDatabase_ReturnsEmptyList() {
        // Arrange
        when(passengerRepository.findAll()).thenReturn(new ArrayList<>());

        // Act
        List<PassengerResponseDTO> result = passengerService.getAllPassengers(null);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testMapToResponseDTO_AllGenderTypes() {
        // Test Male
        passenger1.setGender(1);
        when(passengerRepository.findAll()).thenReturn(Arrays.asList(passenger1));
        List<PassengerResponseDTO> resultMale = passengerService.getAllPassengers(null);
        assertEquals("Male", resultMale.get(0).getGender());

        // Test Female
        passenger1.setGender(2);
        when(passengerRepository.findAll()).thenReturn(Arrays.asList(passenger1));
        List<PassengerResponseDTO> resultFemale = passengerService.getAllPassengers(null);
        assertEquals("Female", resultFemale.get(0).getGender());

        // Test Other
        passenger1.setGender(3);
        when(passengerRepository.findAll()).thenReturn(Arrays.asList(passenger1));
        List<PassengerResponseDTO> resultOther = passengerService.getAllPassengers(null);
        assertEquals("Other", resultOther.get(0).getGender());

        // Test Unknown
        passenger1.setGender(0);
        when(passengerRepository.findAll()).thenReturn(Arrays.asList(passenger1));
        List<PassengerResponseDTO> resultUnknown = passengerService.getAllPassengers(null);
        assertEquals("Unknown", resultUnknown.get(0).getGender());
    }
}