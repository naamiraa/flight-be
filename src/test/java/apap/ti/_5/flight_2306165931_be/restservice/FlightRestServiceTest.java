package apap.ti._5.flight_2306165931_be.restservice;

import apap.ti._5.flight_2306165931_be.model.*;
import apap.ti._5.flight_2306165931_be.repository.*;
import apap.ti._5.flight_2306165931_be.restdto.request.ClassFlight.ClassFlightRequest;
import apap.ti._5.flight_2306165931_be.restdto.request.Flight.FlightCreateRequest;
import apap.ti._5.flight_2306165931_be.restdto.request.Flight.FlightUpdateRequest;
import apap.ti._5.flight_2306165931_be.restdto.response.AirportResponse;
import apap.ti._5.flight_2306165931_be.restdto.response.FlightResponse;
import apap.ti._5.flight_2306165931_be.restservice.airport.AirportRestService;
import apap.ti._5.flight_2306165931_be.restservice.flight.FlightRestServiceImpl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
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
class FlightRestServiceImplTest {

    @Mock
    private FlightRepository flightRepository;

    @Mock
    private AirportRestService airportService;

    @Mock
    private AirlineRepository airlineRepository;

    @Mock
    private AirplaneRepository airplaneRepository;

    @Mock
    private SeatRepository seatRepository;

    @InjectMocks
    private FlightRestServiceImpl flightService;

    private Flight flight;
    private Airline airline;
    private Airplane airplane;
    private ClassFlight classFlight;
    private AirportResponse airportResponse;
    private FlightCreateRequest createRequest;
    private FlightUpdateRequest updateRequest;

    @BeforeEach
    void setUp() {
        airline = Airline.builder()
                .id("airline-1")
                .name("Garuda Indonesia")
                .country("Indonesia")
                .isDeleted(false)
                .build();

        airplane = Airplane.builder()
                .id("airplane-1")
                .airline(airline)
                .model("Boeing 737")
                .seatCapacity(180)
                .manufactureYear(2020)
                .isDeleted(false)
                .build();

        classFlight = ClassFlight.builder()
                .id(1)
                .classType("ECONOMY")
                .seatCapacity(100)
                .availableSeats(100)
                .price(BigDecimal.valueOf(1000000))
                .classSeats(new ArrayList<>())
                .build();

        flight = Flight.builder()
                .id("flight-1")
                .airline(airline)
                .airplane(airplane)
                .originAirportCode("CGK")
                .destinationAirportCode("DPS")
                .departureTime(LocalDateTime.now().plusDays(1))
                .arrivalTime(LocalDateTime.now().plusDays(1).plusHours(2))
                .terminal("2D")
                .gate("A1")
                .baggageAllowance(20)
                .facilities("WiFi, Meal")
                .status(1)
                .isDeleted(false)
                .classes(Arrays.asList(classFlight))
                .bookings(new ArrayList<>())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        classFlight.setFlight(flight);

        airportResponse = AirportResponse.builder()
                .iata("CGK")
                .name("Soekarno-Hatta International Airport")
                .city("Jakarta")
                .countryName("Indonesia")
                .build();

        createRequest = new FlightCreateRequest();
        createRequest.setAirlineId("airline-1");
        createRequest.setAirplaneId("airplane-1");
        createRequest.setOriginAirportCode("CGK");
        createRequest.setDestinationAirportCode("DPS");
        createRequest.setDepartureTime(LocalDateTime.now().plusDays(1));
        createRequest.setArrivalTime(LocalDateTime.now().plusDays(1).plusHours(2));
        createRequest.setTerminal("2D");
        createRequest.setGate("A1");
        createRequest.setBaggageAllowance(20);
        createRequest.setFacilities("WiFi");

        ClassFlightRequest classReq = new ClassFlightRequest();
        classReq.setClassType("ECONOMY");
        classReq.setSeatCapacity(100);
        classReq.setPrice(BigDecimal.valueOf(1000000));
        createRequest.setClasses(Arrays.asList(classReq));

        updateRequest = new FlightUpdateRequest();
        updateRequest.setDepartureTime(LocalDateTime.now().plusDays(2));
        updateRequest.setArrivalTime(LocalDateTime.now().plusDays(2).plusHours(2));
        updateRequest.setTerminal("3");
        updateRequest.setGate("B1");
        updateRequest.setBaggageAllowance(25);
        updateRequest.setFacilities("WiFi, Meal");
    }

    // @Test
    // void testGetAllFlights_WithNoFilters_ReturnsAllFlights() {
    //     // Arrange
    //     when(flightRepository.findAll()).thenReturn(Arrays.asList(flight));
    //     when(airportService.getAirportByCode("CGK")).thenReturn(airportResponse);
    //     when(airportService.getAirportByCode("DPS")).thenReturn(airportResponse);

    //     // Act
    //     List<FlightResponse> result = flightService.getAllFlights(null, null, null, null, null, null, null);

    //     // Assert
    //     assertNotNull(result);
    //     assertEquals(1, result.size());
    //     assertEquals("flight-1", result.get(0).getId());
    //     verify(flightRepository, times(1)).findAll();
    // }

    // @Test
    // void testGetAllFlights_WithOriginFilter_ReturnsFilteredFlights() {
    //     // Arrange
    //     when(flightRepository.findAll()).thenReturn(Arrays.asList(flight));
    //     when(airportService.getAirportByCode(anyString())).thenReturn(airportResponse);

    //     // Act
    //     List<FlightResponse> result = flightService.getAllFlights("CGK", null, null, null, null, null, null);

    //     // Assert
    //     assertEquals(1, result.size());
    //     assertEquals("CGK", result.get(0).getOriginAirportCode());
    // }

    // @Test
    // void testGetAllFlights_WithDeletedFilter_ReturnsOnlyActive() {
    //     // Arrange
    //     when(flightRepository.findAll()).thenReturn(Arrays.asList(flight));
    //     when(airportService.getAirportByCode(anyString())).thenReturn(airportResponse);

    //     // Act
    //     List<FlightResponse> result = flightService.getAllFlights(null, null, null, null, null, false, null);

    //     // Assert
    //     assertEquals(1, result.size());
    //     assertFalse(result.get(0).getIsDeleted());
    // }

    @Test
    void testGetFlightById_ValidId_ReturnsFlight() {
        // Arrange
        when(flightRepository.findById("flight-1")).thenReturn(Optional.of(flight));
        when(airportService.getAirportByCode(anyString())).thenReturn(airportResponse);

        // Act
        FlightResponse result = flightService.getFlightById("flight-1");

        // Assert
        assertNotNull(result);
        assertEquals("flight-1", result.getId());
        verify(flightRepository, times(1)).findById("flight-1");
    }

    @Test
    void testGetFlightById_InvalidId_ThrowsException() {
        // Arrange
        when(flightRepository.findById("invalid")).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RuntimeException.class, () -> flightService.getFlightById("invalid"));
    }

    @Test
    void testCreateFlight_ValidRequest_ReturnsCreatedFlight() {
        // Arrange
        when(airlineRepository.findById("airline-1")).thenReturn(Optional.of(airline));
        when(airplaneRepository.findById("airplane-1")).thenReturn(Optional.of(airplane));
        when(flightRepository.findAll()).thenReturn(new ArrayList<>());
        when(flightRepository.save(any(Flight.class))).thenReturn(flight);
        when(airportService.getAirportByCode(anyString())).thenReturn(airportResponse);

        // Act
        FlightResponse result = flightService.createFlight(createRequest);

        // Assert
        assertNotNull(result);
        verify(flightRepository, times(1)).save(any(Flight.class));
    }

    @Test
    void testCreateFlight_InactiveAirline_ThrowsException() {
        // Arrange
        airline.setIsDeleted(true);
        when(airlineRepository.findById("airline-1")).thenReturn(Optional.of(airline));

        // Act & Assert
        assertThrows(RuntimeException.class, () -> flightService.createFlight(createRequest));
    }

    @Test
    void testCreateFlight_InactiveAirplane_ThrowsException() {
        // Arrange
        airplane.setIsDeleted(true);
        when(airlineRepository.findById("airline-1")).thenReturn(Optional.of(airline));
        when(airplaneRepository.findById("airplane-1")).thenReturn(Optional.of(airplane));

        // Act & Assert
        assertThrows(RuntimeException.class, () -> flightService.createFlight(createRequest));
    }

    @Test
    void testCreateFlight_DepartureAfterArrival_ThrowsException() {
        // Arrange
        createRequest.setDepartureTime(LocalDateTime.now().plusDays(1));
        createRequest.setArrivalTime(LocalDateTime.now());

        // Act & Assert
        assertThrows(RuntimeException.class, () -> flightService.createFlight(createRequest));
    }

    @Test
    void testCreateFlight_SameOriginDestination_ThrowsException() {
        // Arrange
        createRequest.setDestinationAirportCode("CGK");

        // Act & Assert
        assertThrows(RuntimeException.class, () -> flightService.createFlight(createRequest));
    }

    @Test
    void testCreateFlight_ExceedsSeatCapacity_ThrowsException() {
        // Arrange
        ClassFlightRequest classReq = new ClassFlightRequest();
        classReq.setClassType("ECONOMY");
        classReq.setSeatCapacity(200);
        classReq.setPrice(BigDecimal.valueOf(1000000));
        createRequest.setClasses(Arrays.asList(classReq));

        when(airlineRepository.findById("airline-1")).thenReturn(Optional.of(airline));
        when(airplaneRepository.findById("airplane-1")).thenReturn(Optional.of(airplane));

        // Act & Assert
        assertThrows(RuntimeException.class, () -> flightService.createFlight(createRequest));
    }

    @Test
    void testCancelFlight_ValidFlight_SuccessfullyCancels() {
        // Arrange
        when(flightRepository.findById("flight-1")).thenReturn(Optional.of(flight));
        when(flightRepository.save(any(Flight.class))).thenReturn(flight);

        // Act
        flightService.cancelFlight("flight-1");

        // Assert
        verify(flightRepository, times(1)).save(any(Flight.class));
    }

    @Test
    void testCancelFlight_InFlightStatus_ThrowsException() {
        // Arrange
        flight.setStatus(2); // In Flight
        when(flightRepository.findById("flight-1")).thenReturn(Optional.of(flight));

        // Act & Assert
        assertThrows(RuntimeException.class, () -> flightService.cancelFlight("flight-1"));
    }

    @Test
    void testCancelFlight_FinishedStatus_ThrowsException() {
        // Arrange
        flight.setStatus(3); // Finished
        when(flightRepository.findById("flight-1")).thenReturn(Optional.of(flight));

        // Act & Assert
        assertThrows(RuntimeException.class, () -> flightService.cancelFlight("flight-1"));
    }

    @Test
    void testCancelFlight_AlreadyCancelled_ThrowsException() {
        // Arrange
        flight.setIsDeleted(true);
        when(flightRepository.findById("flight-1")).thenReturn(Optional.of(flight));

        // Act & Assert
        assertThrows(RuntimeException.class, () -> flightService.cancelFlight("flight-1"));
    }

    @Test
    void testCancelFlight_WithActiveBookings_ThrowsException() {
        // Arrange
        Booking booking = Booking.builder()
                .id("booking-1")
                .status(2) // Paid
                .isDeleted(false)
                .build();
        flight.setBookings(Arrays.asList(booking));
        when(flightRepository.findById("flight-1")).thenReturn(Optional.of(flight));

        // Act & Assert
        assertThrows(RuntimeException.class, () -> flightService.cancelFlight("flight-1"));
    }

    @Test
    void testGetFlightReminders_DefaultInterval_ReturnsUpcomingFlights() {
        // Arrange
        LocalDateTime now = LocalDateTime.now();
        flight.setDepartureTime(now.plusHours(2));
        when(flightRepository.findUpcomingFlights(any(), any())).thenReturn(Arrays.asList(flight));

        // Act
        var result = flightService.getFlightReminders(null, "Superadmin", "user-1");

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void testGetFlightReminders_AsCustomerWithBooking_ReturnsFlights() {
        // Arrange
        LocalDateTime now = LocalDateTime.now();
        flight.setDepartureTime(now.plusHours(2));
        
        Booking booking = Booking.builder()
                .id("booking-1")
                .userId("user-1")
                .status(2) // Paid
                .isDeleted(false)
                .build();
        flight.setBookings(Arrays.asList(booking));
        
        when(flightRepository.findUpcomingFlights(any(), any())).thenReturn(Arrays.asList(flight));

        // Act
        var result = flightService.getFlightReminders(null, "Customer", "user-1");

        // Assert
        assertEquals(1, result.size());
    }

    @Test
    void testGetFlightReminders_AsCustomerWithoutBooking_ReturnsEmpty() {
        // Arrange
        LocalDateTime now = LocalDateTime.now();
        flight.setDepartureTime(now.plusHours(2));
        when(flightRepository.findUpcomingFlights(any(), any())).thenReturn(Arrays.asList(flight));

        // Act
        var result = flightService.getFlightReminders(null, "Customer", "user-2");

        // Assert
        assertTrue(result.isEmpty());
    }
}