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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SeatRestServiceImplTest {

    @Mock
    private SeatRepository seatRepository;

    @InjectMocks
    private SeatRestServiceImpl seatService;

    private ClassFlight classFlight;
    private Seat availableSeat1;
    private Seat availableSeat2;
    private Seat bookedSeat;

    @BeforeEach
    void setUp() {
        classFlight = ClassFlight.builder()
                .id(1)
                .classType("ECONOMY")
                .build();

        availableSeat1 = Seat.builder()
                .id(1)
                .seatCode("EC-001")
                .isBooked(false)
                .classFlight(classFlight)
                .build();

        availableSeat2 = Seat.builder()
                .id(2)
                .seatCode("EC-002")
                .isBooked(false)
                .classFlight(classFlight)
                .build();

        bookedSeat = Seat.builder()
                .id(3)
                .seatCode("EC-003")
                .isBooked(true)
                .classFlight(classFlight)
                .build();
    }

    @Test
    void testGetAvailableSeatsByClassFlightId_ReturnsOnlyAvailableSeats() {
        // Arrange
        when(seatRepository.findByClassFlight_IdAndIsBookedFalse(1))
                .thenReturn(Arrays.asList(availableSeat1, availableSeat2));

        // Act
        List<SeatResponse> result = seatService.getAvailableSeatsByClassFlightId(1);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        
        SeatResponse firstSeat = result.get(0);
        assertEquals(1, firstSeat.getId());
        assertEquals("EC-001", firstSeat.getSeatCode());
        assertFalse(firstSeat.getIsBooked());
        assertEquals(1, firstSeat.getClassFlightId());

        SeatResponse secondSeat = result.get(1);
        assertEquals(2, secondSeat.getId());
        assertEquals("EC-002", secondSeat.getSeatCode());
        assertFalse(secondSeat.getIsBooked());

        verify(seatRepository, times(1)).findByClassFlight_IdAndIsBookedFalse(1);
    }

    @Test
    void testGetAvailableSeatsByClassFlightId_NoAvailableSeats_ReturnsEmptyList() {
        // Arrange
        when(seatRepository.findByClassFlight_IdAndIsBookedFalse(1))
                .thenReturn(new ArrayList<>());

        // Act
        List<SeatResponse> result = seatService.getAvailableSeatsByClassFlightId(1);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(seatRepository, times(1)).findByClassFlight_IdAndIsBookedFalse(1);
    }

    @Test
    void testGetAvailableSeatsByClassFlightId_SingleAvailableSeat_ReturnsOne() {
        // Arrange
        when(seatRepository.findByClassFlight_IdAndIsBookedFalse(1))
                .thenReturn(Arrays.asList(availableSeat1));

        // Act
        List<SeatResponse> result = seatService.getAvailableSeatsByClassFlightId(1);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("EC-001", result.get(0).getSeatCode());
    }

    @Test
    void testGetAllSeatsByClassFlightId_ReturnsAllSeats() {
        // Arrange
        when(seatRepository.findByClassFlight_Id(1))
                .thenReturn(Arrays.asList(availableSeat1, availableSeat2, bookedSeat));

        // Act
        List<SeatResponse> result = seatService.getAllSeatsByClassFlightId(1);

        // Assert
        assertNotNull(result);
        assertEquals(3, result.size());
        
        // Verify mix of available and booked seats
        long bookedCount = result.stream().filter(SeatResponse::getIsBooked).count();
        long availableCount = result.stream().filter(s -> !s.getIsBooked()).count();
        
        assertEquals(1, bookedCount);
        assertEquals(2, availableCount);

        verify(seatRepository, times(1)).findByClassFlight_Id(1);
    }

    @Test
    void testGetAllSeatsByClassFlightId_NoSeats_ReturnsEmptyList() {
        // Arrange
        when(seatRepository.findByClassFlight_Id(1))
                .thenReturn(new ArrayList<>());

        // Act
        List<SeatResponse> result = seatService.getAllSeatsByClassFlightId(1);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetAllSeatsByClassFlightId_AllSeatsBooked_ReturnsAllBooked() {
        // Arrange
        Seat bookedSeat1 = Seat.builder()
                .id(1)
                .seatCode("EC-001")
                .isBooked(true)
                .classFlight(classFlight)
                .build();

        Seat bookedSeat2 = Seat.builder()
                .id(2)
                .seatCode("EC-002")
                .isBooked(true)
                .classFlight(classFlight)
                .build();

        when(seatRepository.findByClassFlight_Id(1))
                .thenReturn(Arrays.asList(bookedSeat1, bookedSeat2));

        // Act
        List<SeatResponse> result = seatService.getAllSeatsByClassFlightId(1);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(SeatResponse::getIsBooked));
    }

    @Test
    void testGetAllSeatsByClassFlightId_AllSeatsAvailable_ReturnsAllAvailable() {
        // Arrange
        when(seatRepository.findByClassFlight_Id(1))
                .thenReturn(Arrays.asList(availableSeat1, availableSeat2));

        // Act
        List<SeatResponse> result = seatService.getAllSeatsByClassFlightId(1);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.stream().noneMatch(SeatResponse::getIsBooked));
    }

    @Test
    void testGetAvailableSeatsByClassFlightId_DifferentClassFlightIds() {
        // Arrange
        ClassFlight businessClass = ClassFlight.builder().id(2).build();
        Seat businessSeat = Seat.builder()
                .id(10)
                .seatCode("BU-001")
                .isBooked(false)
                .classFlight(businessClass)
                .build();

        when(seatRepository.findByClassFlight_IdAndIsBookedFalse(2))
                .thenReturn(Arrays.asList(businessSeat));

        // Act
        List<SeatResponse> result = seatService.getAvailableSeatsByClassFlightId(2);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(2, result.get(0).getClassFlightId());
        assertEquals("BU-001", result.get(0).getSeatCode());
    }

    @Test
    void testMapToSeatResponseDTO_MapsAllFieldsCorrectly() {
        // Arrange
        when(seatRepository.findByClassFlight_Id(1))
                .thenReturn(Arrays.asList(availableSeat1));

        // Act
        List<SeatResponse> result = seatService.getAllSeatsByClassFlightId(1);

        // Assert
        SeatResponse response = result.get(0);
        assertNotNull(response.getId());
        assertNotNull(response.getSeatCode());
        assertNotNull(response.getIsBooked());
        assertNotNull(response.getClassFlightId());
        
        assertEquals(availableSeat1.getId(), response.getId());
        assertEquals(availableSeat1.getSeatCode(), response.getSeatCode());
        assertEquals(availableSeat1.getIsBooked(), response.getIsBooked());
        assertEquals(availableSeat1.getClassFlight().getId(), response.getClassFlightId());
    }

    @Test
    void testGetAvailableSeatsByClassFlightId_LargeNumberOfSeats() {
        // Arrange
        List<Seat> manySeats = new ArrayList<>();
        for (int i = 1; i <= 100; i++) {
            manySeats.add(Seat.builder()
                    .id(i)
                    .seatCode("EC-" + String.format("%03d", i))
                    .isBooked(false)
                    .classFlight(classFlight)
                    .build());
        }

        when(seatRepository.findByClassFlight_IdAndIsBookedFalse(1))
                .thenReturn(manySeats);

        // Act
        List<SeatResponse> result = seatService.getAvailableSeatsByClassFlightId(1);

        // Assert
        assertNotNull(result);
        assertEquals(100, result.size());
    }
}