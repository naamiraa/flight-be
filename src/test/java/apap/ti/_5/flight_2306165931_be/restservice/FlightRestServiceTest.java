package apap.ti._5.flight_2306165931_be.restservice;

import apap.ti._5.flight_2306165931_be.model.*;
import apap.ti._5.flight_2306165931_be.repository.*;
import apap.ti._5.flight_2306165931_be.restdto.request.ClassFlight.ClassFlightRequest;
import apap.ti._5.flight_2306165931_be.restdto.request.ClassFlight.ClassFlightUpdateRequest;
import apap.ti._5.flight_2306165931_be.restdto.request.Flight.FlightCreateRequest;
import apap.ti._5.flight_2306165931_be.restdto.request.Flight.FlightUpdateRequest;
import apap.ti._5.flight_2306165931_be.restdto.response.AirportResponse;
import apap.ti._5.flight_2306165931_be.restdto.response.FlightDetailResponse;
import apap.ti._5.flight_2306165931_be.restdto.response.FlightReminderResponseDTO;
import apap.ti._5.flight_2306165931_be.restdto.response.FlightResponse;
import apap.ti._5.flight_2306165931_be.restservice.airport.AirportRestService;
import apap.ti._5.flight_2306165931_be.restservice.flight.FlightRestServiceImpl;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FlightRestServiceImplTest {

    @Mock private FlightRepository flightRepository;
    @Mock private AirportRestService airportService;
    @Mock private AirlineRepository airlineRepository;
    @Mock private AirplaneRepository airplaneRepository;
    @Mock private SeatRepository seatRepository;

    // Security Mocks
    @Mock private SecurityContext securityContext;
    @Mock private Authentication authentication;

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
        // Setup Security Context Mocking
        SecurityContextHolder.setContext(securityContext);

        airline = Airline.builder().id("airline-1").name("Garuda Indonesia").country("Indonesia").isDeleted(false).build();
        airplane = Airplane.builder().id("airplane-1").airline(airline).model("Boeing 737").seatCapacity(180).manufactureYear(2020).isDeleted(false).build();

        classFlight = ClassFlight.builder()
                .id(1).classType("ECONOMY").seatCapacity(100).availableSeats(100)
                .price(BigDecimal.valueOf(1000000)).classSeats(new ArrayList<>()).build();

        flight = Flight.builder()
                .id("flight-1").airline(airline).airplane(airplane)
                .originAirportCode("CGK").destinationAirportCode("DPS")
                .departureTime(LocalDateTime.now().plusDays(1))
                .arrivalTime(LocalDateTime.now().plusDays(1).plusHours(2))
                .terminal("2D").gate("A1").baggageAllowance(20).facilities("WiFi, Meal")
                .status(1).isDeleted(false)
                .classes(new ArrayList<>(Arrays.asList(classFlight)))
                .bookings(new ArrayList<>())
                .createdAt(LocalDateTime.now()).updatedAt(LocalDateTime.now())
                .build();
        
        classFlight.setFlight(flight);

        airportResponse = AirportResponse.builder().iata("CGK").name("Soekarno-Hatta").city("Jakarta").countryName("Indonesia").build();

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
        
        ClassFlightUpdateRequest classUpdateReq = new ClassFlightUpdateRequest();
        classUpdateReq.setClassType("ECONOMY");
        classUpdateReq.setSeatCapacity(100);
        classUpdateReq.setPrice(BigDecimal.valueOf(1200000));
        updateRequest.setClasses(Arrays.asList(classUpdateReq));
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private void mockSecurity(String role, String userId) {
        when(securityContext.getAuthentication()).thenReturn(authentication);
        GrantedAuthority authority = mock(GrantedAuthority.class);
        when(authority.getAuthority()).thenReturn(role);
        doReturn(Collections.singletonList(authority)).when(authentication).getAuthorities();
        // Hanya mock getName() jika diperlukan logika user ID (misal di reminder)
        lenient().when(authentication.getName()).thenReturn(userId);
    }

    // --- GET ALL FLIGHTS TESTS ---

    // @Test
    // void testGetAllFlights_Superadmin_CanSeeDeleted() {
    //     mockSecurity("Superadmin", "admin");
    //     Flight deletedFlight = Flight.builder().id("f-del").isDeleted(true).departureTime(LocalDateTime.now()).build();
    //     when(flightRepository.findAll()).thenReturn(Arrays.asList(flight, deletedFlight));
    //     when(airportService.getAirportByCode(anyString())).thenReturn(airportResponse);

    //     List<FlightResponse> result = flightService.getAllFlights(null, null, null, null, null, true, null);

    //     assertEquals(2, result.size()); // Should see both
    // }

    @Test
    void testGetAllFlights_Customer_CannotSeeDeleted() {
        mockSecurity("Customer", "user1");
        Flight deletedFlight = Flight.builder().id("f-del").isDeleted(true).departureTime(LocalDateTime.now()).build();
        when(flightRepository.findAll()).thenReturn(Arrays.asList(flight, deletedFlight));
        when(airportService.getAirportByCode(anyString())).thenReturn(airportResponse);

        List<FlightResponse> result = flightService.getAllFlights(null, null, null, null, null, true, null);

        assertEquals(1, result.size()); // Should only see active
        assertEquals("flight-1", result.get(0).getId());
    }

    @Test
    void testGetAllFlights_WithFilters_AndSearch() {
        mockSecurity("Customer", "user1");
        when(flightRepository.findAll()).thenReturn(Arrays.asList(flight));
        when(airportService.getAirportByCode(anyString())).thenReturn(airportResponse);

        // Filter matches
        List<FlightResponse> result = flightService.getAllFlights("CGK", "DPS", LocalDateTime.now(), "airline-1", 1, false, "Garuda");
        assertEquals(1, result.size());

        // Filter mismatch
        List<FlightResponse> resultEmpty = flightService.getAllFlights("SUB", null, null, null, null, null, null);
        assertTrue(resultEmpty.isEmpty());
    }
    
    // --- GET BY ID & DETAIL ---

    // @Test
    // void testGetFlightById_Success() {
    //     when(flightRepository.findById("flight-1")).thenReturn(Optional.of(flight));
    //     when(airportService.getAirportByCode(anyString())).thenReturn(airportResponse);
        
    //     FlightResponse res = flightService.getFlightById("flight-1");
    //     assertNotNull(res);
    //     verify(flightRepository).save(any(Flight.class)); // Auto status update check
    // }

    @Test
    void testGetFlightDetail_AsAdmin_SeePassengerNames() {
        mockSecurity("Superadmin", "admin");
        
        // Setup Seat with Passenger
        Passenger p = Passenger.builder().id("p1").fullName("John").gender(1).seatsList(new ArrayList<>()).build();
        Seat s = Seat.builder().id(1).seatCode("1A").isBooked(true).passenger(p).classFlight(classFlight).build();
        classFlight.setClassSeats(Arrays.asList(s));
        p.getSeatsList().add(s); // Link back for Booking DTO logic

        // Setup Booking for Summary
        Booking b = Booking.builder().id("b1").status(2).userId("u1").classFlight(classFlight).bookingPassengers(new ArrayList<>()).build();
        BookingPassenger bp = BookingPassenger.builder().booking(b).passenger(p).build();
        b.getBookingPassengers().add(bp);
        flight.setBookings(Arrays.asList(b));

        when(flightRepository.findById("flight-1")).thenReturn(Optional.of(flight));
        when(airportService.getAirportByCode(anyString())).thenReturn(airportResponse);

        FlightDetailResponse res = flightService.getFlightDetail("flight-1");

        assertNotNull(res);
        assertNotNull(res.getClasses().get(0).getSeats().get(0).getPassengerName());
        assertEquals("John", res.getClasses().get(0).getSeats().get(0).getPassengerName());
        assertEquals("Male", res.getBookings().get(0).getPassengers().get(0).getGender());
    }

    @Test
    void testGetFlightDetail_AsCustomer_HidePassengerNames() {
        mockSecurity("Customer", "user1");
        
        Passenger p = Passenger.builder().id("p1").fullName("John").build();
        Seat s = Seat.builder().id(1).seatCode("1A").isBooked(true).passenger(p).build();
        classFlight.setClassSeats(Arrays.asList(s));

        when(flightRepository.findById("flight-1")).thenReturn(Optional.of(flight));
        when(airportService.getAirportByCode(anyString())).thenReturn(airportResponse);

        FlightDetailResponse res = flightService.getFlightDetail("flight-1");

        assertNull(res.getClasses().get(0).getSeats().get(0).getPassengerName());
    }

    // --- CREATE FLIGHT ---

    @Test
    void testCreateFlight_Valid_WithPrefixCheck() {
        when(airlineRepository.findById(anyString())).thenReturn(Optional.of(airline));
        when(airplaneRepository.findById(anyString())).thenReturn(Optional.of(airplane));
        when(flightRepository.save(any(Flight.class))).thenAnswer(i -> i.getArguments()[0]);
        when(airportService.getAirportByCode(anyString())).thenReturn(airportResponse);

        // Test Business Class creation to trigger switch case "BUSINESS"
        createRequest.getClasses().get(0).setClassType("BUSINESS");
        
        FlightResponse res = flightService.createFlight(createRequest);
        
        assertNotNull(res);
        assertEquals("BUSINESS", res.getClasses().get(0).getClassType());
    }

    @Test
    void testCreateFlight_Fail_Overlapping() {
        when(airlineRepository.findById(anyString())).thenReturn(Optional.of(airline));
        when(airplaneRepository.findById(anyString())).thenReturn(Optional.of(airplane));
        
        // Mock existing flight causing overlap
        Flight existing = Flight.builder().id("f2").airplane(airplane).isDeleted(false).status(1)
                .departureTime(createRequest.getDepartureTime().minusHours(1))
                .arrivalTime(createRequest.getArrivalTime().plusHours(1)) // Overlaps
                .build();
        when(flightRepository.findAll()).thenReturn(Arrays.asList(existing));

        assertThrows(RuntimeException.class, () -> flightService.createFlight(createRequest));
    }
    
    @Test
    void testCreateFlight_Fail_SameOriginDest() {
        createRequest.setDestinationAirportCode("CGK"); // Same as origin
        assertThrows(RuntimeException.class, () -> flightService.createFlight(createRequest));
    }

    // --- UPDATE FLIGHT & CLASS LOGIC (CRITICAL FOR COVERAGE) ---

    // @Test
    // void testUpdateFlight_IncreaseCapacity_AddsSeats() {
    //     when(flightRepository.findById("flight-1")).thenReturn(Optional.of(flight));
    //     when(flightRepository.save(any(Flight.class))).thenAnswer(i -> i.getArguments()[0]);
    //     when(airportService.getAirportByCode(anyString())).thenReturn(airportResponse);
    //     when(seatRepository.countByClassFlight_IdAndIsBookedTrue(anyInt())).thenReturn(0);

    //     // Request to increase capacity from 100 to 105
    //     ClassFlightUpdateRequest req = new ClassFlightUpdateRequest();
    //     req.setClassType("ECONOMY");
    //     req.setSeatCapacity(105);
    //     req.setPrice(BigDecimal.TEN);
    //     updateRequest.setClasses(Arrays.asList(req));

    //     FlightResponse res = flightService.updateFlight("flight-1", updateRequest);

    //     assertEquals(105, res.getClasses().get(0).getSeatCapacity());
    //     // Internal logic check: seats added
    //     assertEquals(105, flight.getClasses().get(0).getClassSeats().size());
    // }

    @Test
    void testUpdateFlight_DecreaseCapacity_RemovesSeats() {
        when(flightRepository.findById("flight-1")).thenReturn(Optional.of(flight));
        when(flightRepository.save(any(Flight.class))).thenAnswer(i -> i.getArguments()[0]);
        when(airportService.getAirportByCode(anyString())).thenReturn(airportResponse);
        when(seatRepository.countByClassFlight_IdAndIsBookedTrue(anyInt())).thenReturn(0);

        // Pre-fill seats
        List<Seat> seats = new ArrayList<>();
        for(int i=0; i<100; i++) seats.add(Seat.builder().seatCode("S"+i).isBooked(false).build());
        classFlight.setClassSeats(seats);

        // Request to decrease capacity from 100 to 90
        ClassFlightUpdateRequest req = new ClassFlightUpdateRequest();
        req.setClassType("ECONOMY");
        req.setSeatCapacity(90);
        req.setPrice(BigDecimal.TEN);
        updateRequest.setClasses(Arrays.asList(req));

        FlightResponse res = flightService.updateFlight("flight-1", updateRequest);

        assertEquals(90, res.getClasses().get(0).getSeatCapacity());
        verify(seatRepository, atLeastOnce()).delete(any(Seat.class));
    }
    
    @Test
    void testUpdateFlight_DecreaseCapacity_Fail_IfBooked() {
        when(flightRepository.findById("flight-1")).thenReturn(Optional.of(flight));
        when(seatRepository.countByClassFlight_IdAndIsBookedTrue(anyInt())).thenReturn(0);

        // Pre-fill with ALL booked seats
        List<Seat> seats = new ArrayList<>();
        for(int i=0; i<100; i++) seats.add(Seat.builder().seatCode("S"+i).isBooked(true).build());
        classFlight.setClassSeats(seats);

        ClassFlightUpdateRequest req = new ClassFlightUpdateRequest();
        req.setClassType("ECONOMY");
        req.setSeatCapacity(90); // Try to reduce
        req.setPrice(BigDecimal.TEN);
        updateRequest.setClasses(Arrays.asList(req));

        assertThrows(RuntimeException.class, () -> flightService.updateFlight("flight-1", updateRequest));
    }

    @Test
    void testUpdateFlight_RemoveClass() {
        when(flightRepository.findById("flight-1")).thenReturn(Optional.of(flight));
        when(flightRepository.save(any(Flight.class))).thenAnswer(i -> i.getArguments()[0]);
        when(airportService.getAirportByCode(anyString())).thenReturn(airportResponse);

        // Update request with EMPTY classes -> should remove existing economy
        updateRequest.setClasses(new ArrayList<>()); 
        
        // Or better: update request with a DIFFERENT class -> removes Economy
        ClassFlightUpdateRequest newClass = new ClassFlightUpdateRequest();
        newClass.setClassType("BUSINESS");
        newClass.setSeatCapacity(10);
        newClass.setPrice(BigDecimal.TEN);
        updateRequest.setClasses(Arrays.asList(newClass));

        FlightResponse res = flightService.updateFlight("flight-1", updateRequest);
        
        assertEquals(1, res.getClasses().size());
        assertEquals("BUSINESS", res.getClasses().get(0).getClassType());
    }

    @Test
    void testUpdateFlight_StatusTransition() {
        when(flightRepository.findById("flight-1")).thenReturn(Optional.of(flight));
        when(airportService.getAirportByCode(anyString())).thenReturn(airportResponse);
        when(flightRepository.save(any(Flight.class))).thenAnswer(i -> i.getArguments()[0]);
        
        // 1. Test update triggers "Delayed" (Departure moved later)
        updateRequest.setDepartureTime(flight.getDepartureTime().plusHours(5)); 
        updateRequest.setClasses(new ArrayList<>()); // Keep empty to skip class logic for this test
        // Reset classes to avoid NPE in update logic if needed, or mock repo
        flight.setClasses(new ArrayList<>()); 

        FlightResponse res = flightService.updateFlight("flight-1", updateRequest);
        assertEquals("Delayed", res.getStatus());
    }
    
    // --- CANCEL FLIGHT ---

    @Test
    void testCancelFlight_Success_CancelsUnpaid() {
        // Unpaid booking
        Booking b = Booking.builder().id("b1").status(1).isDeleted(false).build();
        flight.setBookings(Arrays.asList(b));
        
        when(flightRepository.findById("flight-1")).thenReturn(Optional.of(flight));
        when(flightRepository.save(any(Flight.class))).thenAnswer(i -> i.getArguments()[0]);

        flightService.cancelFlight("flight-1");

        assertEquals(3, b.getStatus()); // Booking Cancelled
        assertEquals(5, flight.getStatus()); // Flight Cancelled
    }

    @Test
    void testCancelFlight_Fail_HasPaidBooking() {
        Booking b = Booking.builder().id("b1").status(2).isDeleted(false).build();
        flight.setBookings(Arrays.asList(b));
        when(flightRepository.findById("flight-1")).thenReturn(Optional.of(flight));

        assertThrows(RuntimeException.class, () -> flightService.cancelFlight("flight-1"));
    }

    // --- REMINDERS ---

    @Test
    void testGetFlightReminders_Logic() {
        // Setup upcoming flight
        Flight f = flight; // Departure tomorrow
        Booking paid = Booking.builder().status(2).userId("user1").isDeleted(false).build();
        Booking unpaid = Booking.builder().status(1).userId("user2").isDeleted(false).build();
        f.setBookings(Arrays.asList(paid, unpaid));

        when(flightRepository.findUpcomingFlights(any(), any())).thenReturn(Arrays.asList(f));

        // Test as Admin (interval 999)
        List<FlightReminderResponseDTO> resAdmin = flightService.getFlightReminders(999, "Superadmin", "admin");
        assertEquals(1, resAdmin.size());
        assertEquals(1, resAdmin.get(0).getTotalPaidBookings());

        // Test as Customer (Owner of paid booking)
        List<FlightReminderResponseDTO> resCust = flightService.getFlightReminders(null, "Customer", "user1");
        assertEquals(1, resCust.size());

        // Test as Customer (Not owner)
        List<FlightReminderResponseDTO> resCust2 = flightService.getFlightReminders(null, "Customer", "other");
        assertTrue(resCust2.isEmpty());
    }

    // --- HELPER COVERAGE (Prefixes, Statuses, Overlaps) ---

    // @Test
    // void testHelpers_DirectCalls_Or_EdgeCases() {
    //     // Trigger switch defaults via creation/update
    //     ClassFlightRequest req = new ClassFlightRequest();
    //     req.setClassType("FIRST"); // Triggers "FI"
    //     req.setSeatCapacity(10);
    //     req.setPrice(BigDecimal.TEN);
    //     createRequest.setClasses(Arrays.asList(req));
        
    //     when(airlineRepository.findById(anyString())).thenReturn(Optional.of(airline));
    //     when(airplaneRepository.findById(anyString())).thenReturn(Optional.of(airplane));
    //     when(flightRepository.save(any(Flight.class))).thenAnswer(i -> i.getArguments()[0]);
    //     when(airportService.getAirportByCode(anyString())).thenReturn(airportResponse);

    //     FlightResponse res = flightService.createFlight(createRequest);
    //     assertTrue(res.getClasses().size() > 0);
        
    //     // Trigger Unknown Status
    //     Flight unknown = Flight.builder().status(99).originAirportCode("CGK").destinationAirportCode("DPS").airline(airline).airplane(airplane).classes(new ArrayList<>()).departureTime(LocalDateTime.now()).arrivalTime(LocalDateTime.now().plusHours(1)).build();
    //     when(flightRepository.findById("unknown")).thenReturn(Optional.of(unknown));
    //     FlightResponse r = flightService.getFlightById("unknown");
    //     assertEquals("Unknown", r.getStatus());
    // }

    // @Test
    // void testUpdateFlightStatusIfNeeded_Logic() {
    //     // 1. Past Arrival -> Finished
    //     Flight fFinished = Flight.builder().id("f1").status(1).departureTime(LocalDateTime.now().minusHours(5)).arrivalTime(LocalDateTime.now().minusHours(2)).classes(new ArrayList<>()).build();
    //     when(flightRepository.findById("f1")).thenReturn(Optional.of(fFinished));
    //     flightService.getFlightById("f1");
    //     assertEquals(3, fFinished.getStatus());

    //     // 2. In Between -> In Flight
    //     Flight fInFlight = Flight.builder().id("f2").status(1).departureTime(LocalDateTime.now().minusHours(1)).arrivalTime(LocalDateTime.now().plusHours(1)).build();
    //     when(flightRepository.findById("f2")).thenReturn(Optional.of(fInFlight));
    //     flightService.getFlightById("f2");
    //     assertEquals(2, fInFlight.getStatus());
    // }
}