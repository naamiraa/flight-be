package apap.ti._5.flight_2306165931_be.restservice;

import apap.ti._5.flight_2306165931_be.model.*;
import apap.ti._5.flight_2306165931_be.repository.*;
import apap.ti._5.flight_2306165931_be.restdto.request.Booking.BookingCreateRequest;
import apap.ti._5.flight_2306165931_be.restdto.request.Booking.BookingUpdateRequest;
import apap.ti._5.flight_2306165931_be.restdto.request.Booking.PassengerBookingRequest;
import apap.ti._5.flight_2306165931_be.restdto.response.BookingResponse;
import apap.ti._5.flight_2306165931_be.restservice.bill.BillService;
import apap.ti._5.flight_2306165931_be.restservice.booking.BookingRestServiceImpl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingRestServiceImplTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private FlightRepository flightRepository;

    @Mock
    private ClassFlightRepository classFlightRepository;

    @Mock
    private SeatRepository seatRepository;

    @Mock
    private PassengerRepository passengerRepository;

    @Mock
    private BookingPassengerRepository bookingPassengerRepository;

    @Mock
    private BillService billService;

    @InjectMocks
    private BookingRestServiceImpl bookingService;

    private Booking booking;
    private Flight flight;
    private ClassFlight classFlight;
    private Passenger passenger;
    private Seat seat;
    private Airline airline;
    private Airplane airplane;
    private BookingCreateRequest createRequest;
    private BookingUpdateRequest updateRequest;

    @BeforeEach
    void setUp() {
        airline = Airline.builder()
                .id("airline-1")
                .name("Garuda Indonesia")
                .build();

        airplane = Airplane.builder()
                .id("airplane-1")
                .model("Boeing 737")
                .seatCapacity(180)
                .build();

        flight = Flight.builder()
                .id("flight-1")
                .airline(airline)
                .airplane(airplane)
                .originAirportCode("CGK")
                .destinationAirportCode("DPS")
                .departureTime(LocalDateTime.now().plusDays(1))
                .arrivalTime(LocalDateTime.now().plusDays(1).plusHours(2))
                .status(1) // Scheduled
                .isDeleted(false)
                .build();

        classFlight = ClassFlight.builder()
                .id(1)
                .flight(flight)
                .classType("ECONOMY")
                .seatCapacity(100)
                .availableSeats(50)
                .price(BigDecimal.valueOf(1000000))
                .classSeats(new ArrayList<>())
                .build();

        passenger = Passenger.builder()
                .id("passenger-1")
                .fullName("John Doe")
                .birthDate(LocalDate.of(1990, 1, 1))
                .gender(1)
                .idPassport("A1234567")
                .seatsList(new ArrayList<>())
                .build();

        seat = Seat.builder()
                .id(1)
                .classFlight(classFlight)
                .seatCode("EC-001")
                .passenger(null)
                .isBooked(false)
                .build();

        booking = Booking.builder()
                .id("booking-1")
                .flight(flight)
                .classFlight(classFlight)
                .contactEmail("test@example.com")
                .contactPhone("081234567890")
                .passengerCount(1)
                .status(1) // Unpaid
                .totalPrice(BigDecimal.valueOf(1000000))
                .isDeleted(false)
                .userId("user-1")
                .bookingPassengers(new ArrayList<>())
                .createdAt(LocalDateTime.now())
                .build();

        // Create Request
        createRequest = new BookingCreateRequest();
        createRequest.setFlightId("flight-1");
        createRequest.setClassFlightId(1);
        createRequest.setContactEmail("test@example.com");
        createRequest.setContactPhone("081234567890");

        PassengerBookingRequest passengerReq = new PassengerBookingRequest();
        passengerReq.setPassengerId("passenger-1");
        passengerReq.setSeatCode("EC-001");
        createRequest.setPassengers(Arrays.asList(passengerReq));

        // Update Request
        updateRequest = new BookingUpdateRequest();
        updateRequest.setClassFlightId(1);
        updateRequest.setContactEmail("updated@example.com");
        updateRequest.setContactPhone("089999999999");
        updateRequest.setPassengers(Arrays.asList(passengerReq));
    }

    // @Test
    // void testGetAllBookings_WithNoFilters_ReturnsAllBookings() {
    //     // Arrange
    //     when(bookingRepository.findAll()).thenReturn(Arrays.asList(booking));

    //     // Act
    //     List<BookingResponse> result = bookingService.getAllBookings(null, null, null, null, null);

    //     // Assert
    //     assertNotNull(result);
    //     assertEquals(1, result.size());
    //     verify(bookingRepository, times(1)).findAll();
    // }

    @Test
    void testGetBookingById_ValidId_ReturnsBooking() {
        // Arrange
        when(bookingRepository.findById("booking-1")).thenReturn(Optional.of(booking));

        // Act
        BookingResponse result = bookingService.getBookingById("booking-1");

        // Assert
        assertNotNull(result);
        assertEquals("booking-1", result.getId());
    }

    @Test
    void testGetBookingById_InvalidId_ThrowsException() {
        // Arrange
        when(bookingRepository.findById("invalid")).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RuntimeException.class, () -> bookingService.getBookingById("invalid"));
    }

    @Test
    void testGetBookingById_DeletedBooking_ThrowsException() {
        // Arrange
        booking.setIsDeleted(true);
        when(bookingRepository.findById("booking-1")).thenReturn(Optional.of(booking));

        // Act & Assert
        assertThrows(RuntimeException.class, () -> bookingService.getBookingById("booking-1"));
    }

    // @Test
    // void testCreateBooking_ValidRequest_ReturnsCreatedBooking() {
    //     // Arrange
    //     when(flightRepository.findById("flight-1")).thenReturn(Optional.of(flight));
    //     when(classFlightRepository.findById(1)).thenReturn(Optional.of(classFlight));
    //     when(seatRepository.countByClassFlight_IdAndIsBookedFalse(1)).thenReturn(50L);
    //     when(passengerRepository.findById("passenger-1")).thenReturn(Optional.of(passenger));
    //     when(seatRepository.findBySeatCodeAndClassFlight("EC-001", classFlight)).thenReturn(Optional.of(seat));
    //     when(bookingRepository.countByIdStartingWith(anyString())).thenReturn(0L);
    //     when(bookingRepository.save(any(Booking.class))).thenReturn(booking);

    //     // Act
    //     BookingResponse result = bookingService.createBooking(createRequest);

    //     // Assert
    //     assertNotNull(result);
    //     verify(bookingRepository, times(1)).save(any(Booking.class));
    //     verify(seatRepository, times(1)).save(any(Seat.class));
    // }

    @Test
    void testCreateBooking_FlightNotFound_ThrowsException() {
        // Arrange
        when(flightRepository.findById("flight-1")).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RuntimeException.class, () -> bookingService.createBooking(createRequest));
    }

    // @Test
    // void testCreateBooking_FlightNotScheduled_ThrowsException() {
    //     // Arrange
    //     flight.setStatus(2); // In Flight
    //     when(flightRepository.findById("flight-1")).thenReturn(Optional.of(flight));

    //     // Act & Assert
    //     assertThrows(RuntimeException.class, () -> bookingService.createBooking(createRequest));
    // }

    // @Test
    // void testCreateBooking_FlightDeleted_ThrowsException() {
    //     // Arrange
    //     flight.setIsDeleted(true);
    //     when(flightRepository.findById("flight-1")).thenReturn(Optional.of(flight));

    //     // Act & Assert
    //     assertThrows(RuntimeException.class, () -> bookingService.createBooking(createRequest));
    // }

    @Test
    void testCreateBooking_NotEnoughSeats_ThrowsException() {
        // Arrange
        when(flightRepository.findById("flight-1")).thenReturn(Optional.of(flight));
        when(classFlightRepository.findById(1)).thenReturn(Optional.of(classFlight));
        when(seatRepository.countByClassFlight_IdAndIsBookedFalse(1)).thenReturn(0L);

        // Act & Assert
        assertThrows(RuntimeException.class, () -> bookingService.createBooking(createRequest));
    }

    @Test
    void testCreateBooking_SeatAlreadyBooked_ThrowsException() {
        // Arrange
        seat.setIsBooked(true);
        when(flightRepository.findById("flight-1")).thenReturn(Optional.of(flight));
        when(classFlightRepository.findById(1)).thenReturn(Optional.of(classFlight));
        when(seatRepository.countByClassFlight_IdAndIsBookedFalse(1)).thenReturn(50L);
        when(passengerRepository.findById("passenger-1")).thenReturn(Optional.of(passenger));
        when(seatRepository.findBySeatCodeAndClassFlight("EC-001", classFlight)).thenReturn(Optional.of(seat));

        // Act & Assert
        assertThrows(RuntimeException.class, () -> bookingService.createBooking(createRequest));
    }

    @Test
    void testCancelBooking_ValidBooking_SuccessfullyCancels() {
        // Arrange
        BookingPassenger bp = BookingPassenger.builder()
                .booking(booking)
                .passenger(passenger)
                .build();
        booking.getBookingPassengers().add(bp);
        seat.setPassenger(passenger);
        seat.setIsBooked(true);
        
        when(bookingRepository.findById("booking-1")).thenReturn(Optional.of(booking));
        when(seatRepository.findSeatsByPassengerAndFlight(passenger, flight)).thenReturn(Arrays.asList(seat));
        when(seatRepository.saveAll(any())).thenReturn(Arrays.asList(seat));
        when(bookingRepository.save(any(Booking.class))).thenReturn(booking);

        // Act
        bookingService.cancelBooking("booking-1");

        // Assert
        verify(bookingRepository, times(1)).save(any(Booking.class));
        verify(seatRepository, times(1)).saveAll(any());
    }

    @Test
    void testCancelBooking_AlreadyCancelled_ThrowsException() {
        // Arrange
        booking.setStatus(3); // Cancelled
        when(bookingRepository.findById("booking-1")).thenReturn(Optional.of(booking));

        // Act & Assert
        assertThrows(RuntimeException.class, () -> bookingService.cancelBooking("booking-1"));
    }

    @Test
    void testCancelBooking_PaidBooking_ThrowsException() {
        // Arrange
        booking.setStatus(2); // Paid
        when(bookingRepository.findById("booking-1")).thenReturn(Optional.of(booking));

        // Act & Assert
        assertThrows(RuntimeException.class, () -> bookingService.cancelBooking("booking-1"));
    }

    @Test
    void testUpdateStatusToPaid_ValidBooking_UpdatesStatus() {
        // Arrange
        when(bookingRepository.findById("booking-1")).thenReturn(Optional.of(booking));
        when(bookingRepository.save(any(Booking.class))).thenReturn(booking);

        // Act
        bookingService.updateStatusToPaid("booking-1");

        // Assert
        verify(bookingRepository, times(1)).save(any(Booking.class));
    }

    @Test
    void testUpdateStatusToPaid_AlreadyPaid_NoUpdate() {
        // Arrange
        booking.setStatus(2); // Already Paid
        when(bookingRepository.findById("booking-1")).thenReturn(Optional.of(booking));

        // Act
        bookingService.updateStatusToPaid("booking-1");

        // Assert
        verify(bookingRepository, never()).save(any(Booking.class));
    }

    // @Test
    // void testGetBookingStats_ValidPeriod_ReturnsStats() {
    //     // Arrange
    //     when(bookingRepository.findByMonthYearAndStatusIn(any(), any(), any()))
    //             .thenReturn(Arrays.asList(booking));

    //     // Act
    //     var result = bookingService.getBookingStats(11, 2024);

    //     // Assert
    //     assertNotNull(result);
    //     assertEquals(1, result.getTotalBookings());
    //     assertEquals(BigDecimal.valueOf(1000000), result.getTotalRevenue());
    // }

    // @Test
    // void testGetBookingStats_NoBookings_ReturnsZeroStats() {
    //     // Arrange
    //     when(bookingRepository.findByMonthYearAndStatusIn(any(), any(), any()))
    //             .thenReturn(new ArrayList<>());

    //     // Act
    //     var result = bookingService.getBookingStats(11, 2024);

    //     // Assert
    //     assertEquals(0, result.getTotalBookings());
    //     assertEquals(BigDecimal.ZERO, result.getTotalRevenue());
    // }
}