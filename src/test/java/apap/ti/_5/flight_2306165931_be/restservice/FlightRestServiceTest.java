package apap.ti._5.flight_2306165931_be.restservice;

import apap.ti._5.flight_2306165931_be.model.*;
import apap.ti._5.flight_2306165931_be.repository.AirlineRepository;
import apap.ti._5.flight_2306165931_be.repository.AirplaneRepository;
import apap.ti._5.flight_2306165931_be.repository.FlightRepository;
import apap.ti._5.flight_2306165931_be.repository.SeatRepository;
import apap.ti._5.flight_2306165931_be.restdto.request.ClassFlight.ClassFlightRequest;
import apap.ti._5.flight_2306165931_be.restdto.request.Flight.FlightCreateRequest;
import apap.ti._5.flight_2306165931_be.restdto.response.AirportResponse;
import apap.ti._5.flight_2306165931_be.restdto.response.FlightDetailResponse;
import apap.ti._5.flight_2306165931_be.restdto.response.FlightResponse;
import apap.ti._5.flight_2306165931_be.restservice.airport.AirportRestService;
import apap.ti._5.flight_2306165931_be.restservice.flight.FlightRestServiceImpl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FlightServiceImplTest {

    @Mock private FlightRepository flightRepository;
    @Mock private AirportRestService airportService;
    @Mock private AirlineRepository airlineRepository;
    @Mock private AirplaneRepository airplaneRepository;
    @Mock private SeatRepository seatRepository;

    @InjectMocks
    private FlightRestServiceImpl flightService;

    private Airline airlineGA;
    private Airplane airplaneAP1, airplaneAP2_Inactive;
    private Flight f1_Sched, f2_Finished, f3_Cancelled, f4_Overlap;
    private ClassFlight cf1_Econ, cf2_Biz;
    private Seat s1_Booked, s2_Avail;
    private Passenger p1;
    private Booking b1_Unpaid, b2_Paid, b3_Resched;
    private AirportResponse arCGK, arDPS;
    private List<Flight> allFlights;
    private LocalDateTime now;

    @BeforeEach
    void setUp() {
        now = LocalDateTime.now();
        airlineGA = new Airline();
        airlineGA.setId("GA");
        airlineGA.setName("Garuda");
        airlineGA.setCountry("Indonesia");

        airplaneAP1 = new Airplane();
        airplaneAP1.setId("PK-GAA");
        airplaneAP1.setAirline(airlineGA);
        airplaneAP1.setModel("A330");
        airplaneAP1.setSeatCapacity(200);
        airplaneAP1.setIsDeleted(false);

        airplaneAP2_Inactive = new Airplane();
        airplaneAP2_Inactive.setId("PK-GAB");
        airplaneAP2_Inactive.setAirline(airlineGA);
        airplaneAP2_Inactive.setModel("B737");
        airplaneAP2_Inactive.setSeatCapacity(150);
        airplaneAP2_Inactive.setIsDeleted(true);

        f1_Sched = new Flight();
        f1_Sched.setId("GA123");
        f1_Sched.setAirline(airlineGA);
        f1_Sched.setAirplane(airplaneAP1);
        f1_Sched.setOriginAirportCode("CGK");
        f1_Sched.setDestinationAirportCode("DPS");
        f1_Sched.setDepartureTime(now.plusDays(1));
        f1_Sched.setArrivalTime(now.plusDays(1).plusHours(2));
        f1_Sched.setStatus(1); // Scheduled
        f1_Sched.setIsDeleted(false);
        f1_Sched.setClasses(new ArrayList<>());
        f1_Sched.setBookings(new ArrayList<>());

        f2_Finished = new Flight();
        f2_Finished.setId("GA456");
        f2_Finished.setAirline(airlineGA);
        f2_Finished.setAirplane(airplaneAP1);
        f2_Finished.setOriginAirportCode("DPS");
        f2_Finished.setDestinationAirportCode("CGK");
        f2_Finished.setDepartureTime(now.minusDays(1));
        f2_Finished.setArrivalTime(now.minusDays(1).plusHours(2));
        f2_Finished.setStatus(3); // Finished
        f2_Finished.setIsDeleted(false);
        f2_Finished.setClasses(new ArrayList<>());
        f2_Finished.setBookings(new ArrayList<>());
        
        f3_Cancelled = new Flight(); // Untuk tes cancel
        f3_Cancelled.setId("GA789");
        f3_Cancelled.setAirline(airlineGA);
        f3_Cancelled.setAirplane(airplaneAP1);
        f3_Cancelled.setOriginAirportCode("CGK");
        
        f3_Cancelled.setDestinationAirportCode("DPS"); 
        
        f3_Cancelled.setDepartureTime(now.plusDays(2));
        f3_Cancelled.setArrivalTime(now.plusDays(2).plusHours(2));
        f3_Cancelled.setStatus(1); // Scheduled
        f3_Cancelled.setIsDeleted(false);
        f3_Cancelled.setClasses(new ArrayList<>());
        f3_Cancelled.setBookings(new ArrayList<>());
        
        f4_Overlap = new Flight(); // Untuk tes overlap
        f4_Overlap.setId("GA999");
        f4_Overlap.setAirline(airlineGA);
        f4_Overlap.setAirplane(airplaneAP1); // Pesawat yg sama dgn f1_Sched
        f4_Overlap.setOriginAirportCode("CGK");
        f4_Overlap.setDestinationAirportCode("SIN");
        f4_Overlap.setDepartureTime(now.plusDays(1).plusHours(3)); // 1 jam stlh f1 landing
        f4_Overlap.setArrivalTime(now.plusDays(1).plusHours(5));
        f4_Overlap.setStatus(1);
        f4_Overlap.setIsDeleted(false);

        cf1_Econ = new ClassFlight();
        cf1_Econ.setId(1);
        cf1_Econ.setFlight(f1_Sched);
        cf1_Econ.setClassType("ECONOMY");
        cf1_Econ.setSeatCapacity(150);
        cf1_Econ.setAvailableSeats(148);
        cf1_Econ.setPrice(new BigDecimal("100"));
        cf1_Econ.setClassSeats(new ArrayList<>());

        cf2_Biz = new ClassFlight();
        cf2_Biz.setId(2);
        cf2_Biz.setFlight(f1_Sched);
        cf2_Biz.setClassType("BUSINESS");
        cf2_Biz.setSeatCapacity(50);
        cf2_Biz.setAvailableSeats(50);
        cf2_Biz.setPrice(new BigDecimal("300"));
        cf2_Biz.setClassSeats(new ArrayList<>());
        
        f1_Sched.getClasses().addAll(List.of(cf1_Econ, cf2_Biz));

        p1 = new Passenger();
        p1.setId("P1");
        p1.setFullName("Passenger Satu");
        p1.setSeatsList(new ArrayList<>());
        
        s1_Booked = new Seat();
        s1_Booked.setId(1);
        s1_Booked.setClassFlight(cf1_Econ);
        s1_Booked.setSeatCode("GA123-EC001");
        s1_Booked.setIsBooked(true);
        s1_Booked.setPassenger(p1);

        s2_Avail = new Seat();
        s2_Avail.setId(2);
        s2_Avail.setClassFlight(cf1_Econ);
        s2_Avail.setSeatCode("GA123-EC002");
        s2_Avail.setIsBooked(false);
        s2_Avail.setPassenger(null);
        
        cf1_Econ.getClassSeats().addAll(List.of(s1_Booked, s2_Avail));
        p1.getSeatsList().add(s1_Booked);
        
        b1_Unpaid = new Booking();
        b1_Unpaid.setId("B1");
        b1_Unpaid.setFlight(f1_Sched);
        b1_Unpaid.setStatus(1); 
        b1_Unpaid.setIsDeleted(false);

        b2_Paid = new Booking();
        b2_Paid.setId("B2");
        b2_Paid.setFlight(f1_Sched);
        b2_Paid.setStatus(2); // 2=Paid
        b2_Paid.setIsDeleted(false);
        
        b3_Resched = new Booking();
        b3_Resched.setId("B3");
        b3_Resched.setFlight(f1_Sched);
        b3_Resched.setStatus(4); // 4=Rescheduled
        b3_Resched.setIsDeleted(false);
        
        Booking b_bug_unpaid = new Booking(); b_bug_unpaid.setStatus(1); b_bug_unpaid.setIsDeleted(false);
        Booking b_bug_cancelled = new Booking(); b_bug_cancelled.setStatus(3); b_bug_cancelled.setIsDeleted(false);
        f3_Cancelled.getBookings().addAll(List.of(b_bug_unpaid, b_bug_cancelled));

        allFlights = List.of(f1_Sched, f2_Finished);

        arCGK = new AirportResponse();
        arCGK.setName("Soekarno-Hatta");
        arCGK.setCity("Jakarta");
        arCGK.setCountryName("Indonesia");
        
        arDPS = new AirportResponse();
        arDPS.setName("Ngurah Rai");
        arDPS.setCity("Denpasar");
        arDPS.setCountryName("Indonesia");
    }

    // --- Tes getAllFlights ---
    @Test
    void testGetAllFlights_NoFilters() {
        when(flightRepository.findAll()).thenReturn(allFlights);
        when(airportService.getAirportByCode(anyString())).thenReturn(arCGK);
        
        List<FlightResponse> result = flightService.getAllFlights(null, null, null, null, null, null, null);
        assertEquals(2, result.size());
    }

    @Test
    void testGetAllFlights_FilterOrigin() {
        when(flightRepository.findAll()).thenReturn(allFlights);
        when(airportService.getAirportByCode(anyString())).thenReturn(arCGK);
        
        List<FlightResponse> result = flightService.getAllFlights("DPS", null, null, null, null, null, null);
        assertEquals(1, result.size());
        assertEquals("GA456", result.get(0).getId());
    }
    
    
    // --- Tes getFlightById ---
    @Test
    void testGetFlightById_Success() {
        when(flightRepository.findById("GA123")).thenReturn(Optional.of(f1_Sched));
        when(airportService.getAirportByCode("CGK")).thenReturn(arCGK);
        when(airportService.getAirportByCode("DPS")).thenReturn(arDPS);

        FlightResponse result = flightService.getFlightById("GA123");
        
        assertNotNull(result);
        assertEquals("GA123", result.getId());
        assertEquals("Scheduled", result.getStatus());
        assertEquals(2, result.getClasses().size());
    }

    @Test
    void testGetFlightById_NotFound() {
        when(flightRepository.findById("NOT-FOUND")).thenReturn(Optional.empty());
        Exception e = assertThrows(RuntimeException.class, () -> flightService.getFlightById("NOT-FOUND"));
        assertEquals("Flight not found", e.getMessage());
    }

    @Test
    void testUpdateFlightStatus_Scheduled_NoChange() {
        f1_Sched.setStatus(1);
        f1_Sched.setDepartureTime(now.plusDays(1));
        when(flightRepository.findById("GA123")).thenReturn(Optional.of(f1_Sched));
        when(airportService.getAirportByCode(anyString())).thenReturn(arCGK);
        
        flightService.getFlightById("GA123");
        assertEquals(1, f1_Sched.getStatus());
        verify(flightRepository, never()).save(f1_Sched); 
    }

    @Test
    void testUpdateFlightStatus_ChangesToInFlight() {
        f1_Sched.setStatus(1);
        f1_Sched.setDepartureTime(now.minusHours(1));
        f1_Sched.setArrivalTime(now.plusHours(1));
        
        when(flightRepository.findById("GA123")).thenReturn(Optional.of(f1_Sched));
        when(airportService.getAirportByCode(anyString())).thenReturn(arCGK);

        flightService.getFlightById("GA123");
        
        assertEquals(2, f1_Sched.getStatus()); 
        verify(flightRepository, times(1)).save(f1_Sched); 
    }

    @Test
    void testUpdateFlightStatus_ChangesToFinished() {
        f1_Sched.setStatus(2); // Statusnya masih In Flight
        f1_Sched.setDepartureTime(now.minusHours(3)); // Tapi harusnya sudah Finished
        f1_Sched.setArrivalTime(now.minusHours(1));
        
        when(flightRepository.findById("GA123")).thenReturn(Optional.of(f1_Sched));
        when(airportService.getAirportByCode(anyString())).thenReturn(arCGK);

        flightService.getFlightById("GA123");
        
        assertEquals(3, f1_Sched.getStatus()); // Status diubah jadi 3 (Finished)
        verify(flightRepository, times(1)).save(f1_Sched);
    }
    

    // --- Tes createFlight ---
    @Test
    void testCreateFlight_Success() {
        ClassFlightRequest classEcon = new ClassFlightRequest("ECONOMY", 150, new BigDecimal("150"));
        ClassFlightRequest classBiz = new ClassFlightRequest("BUSINESS", 50, new BigDecimal("400"));
        
        FlightCreateRequest req = new FlightCreateRequest();
        req.setAirlineId("GA");
        req.setAirplaneId("PK-GAA");
        req.setOriginAirportCode("CGK");
        req.setDestinationAirportCode("DPS");
        req.setDepartureTime(now.plusDays(5));
        req.setArrivalTime(now.plusDays(5).plusHours(2));
        req.setClasses(List.of(classEcon, classBiz));
        
        when(airlineRepository.findById("GA")).thenReturn(Optional.of(airlineGA));
        when(airplaneRepository.findById("PK-GAA")).thenReturn(Optional.of(airplaneAP1));
        when(flightRepository.findAll()).thenReturn(Collections.emptyList()); // No overlap, No existing ID
        when(flightRepository.save(any(Flight.class))).thenAnswer(inv -> inv.getArgument(0));
        when(airportService.getAirportByCode(anyString())).thenReturn(arCGK);

        ArgumentCaptor<Flight> flightCaptor = ArgumentCaptor.forClass(Flight.class);
        flightService.createFlight(req);

        verify(flightRepository).save(flightCaptor.capture());
        Flight savedFlight = flightCaptor.getValue();

        assertNotNull(savedFlight);
        assertEquals("PK-GAA-001", savedFlight.getId());
        assertEquals(1, savedFlight.getStatus()); // Scheduled
        assertEquals(2, savedFlight.getClasses().size()); // 2 class
        
        ClassFlight savedEcon = savedFlight.getClasses().get(0);
        assertEquals("ECONOMY", savedEcon.getClassType());
        assertEquals(150, savedEcon.getSeatCapacity());
        assertEquals(150, savedEcon.getAvailableSeats());
        assertEquals(150, savedEcon.getClassSeats().size()); // Tes generateSeats
        // Tes getClassPrefix
        assertTrue(savedEcon.getClassSeats().get(0).getSeatCode().contains("-EC")); 
        
        ClassFlight savedBiz = savedFlight.getClasses().get(1);
        assertEquals("BUSINESS", savedBiz.getClassType());
        assertTrue(savedBiz.getClassSeats().get(0).getSeatCode().contains("-BU"));
    }

    @Test
    void testCreateFlight_Fail_InvalidTime() {
        FlightCreateRequest req = new FlightCreateRequest();
        req.setDepartureTime(now.plusHours(2));
        req.setArrivalTime(now.plusHours(1)); // Arrival before departure
        
        Exception e = assertThrows(RuntimeException.class, () -> flightService.createFlight(req));
        assertEquals("Departure time must be before arrival time", e.getMessage());
    }

    @Test
    void testCreateFlight_Fail_SameAirport() {
        FlightCreateRequest req = new FlightCreateRequest();
        req.setDepartureTime(now.plusHours(1));
        req.setArrivalTime(now.plusHours(2));
        req.setOriginAirportCode("CGK");
        req.setDestinationAirportCode("CGK"); // Same airport
        
        Exception e = assertThrows(RuntimeException.class, () -> flightService.createFlight(req));
        assertEquals("Origin and destination airports must be different", e.getMessage());
    }
    
    @Test
    void testCreateFlight_Fail_NoClasses() {
        FlightCreateRequest req = new FlightCreateRequest();
        req.setDepartureTime(now.plusHours(1));
        req.setArrivalTime(now.plusHours(2));
        req.setOriginAirportCode("CGK");
        req.setDestinationAirportCode("DPS");
        req.setClasses(Collections.emptyList()); // No classes
        
        Exception e = assertThrows(RuntimeException.class, () -> flightService.createFlight(req));
        assertEquals("At least one class configuration is required", e.getMessage());
    }

    @Test
    void testCreateFlight_Fail_AirplaneInactive() {
        FlightCreateRequest req = new FlightCreateRequest();
        req.setDepartureTime(now.plusHours(1)); req.setArrivalTime(now.plusHours(2)); req.setOriginAirportCode("CGK"); req.setDestinationAirportCode("DPS"); req.setClasses(List.of(new ClassFlightRequest()));
        req.setAirlineId("GA");
        req.setAirplaneId("PK-GAB"); // Inactive airplane
        
        when(airlineRepository.findById("GA")).thenReturn(Optional.of(airlineGA));
        when(airplaneRepository.findById("PK-GAB")).thenReturn(Optional.of(airplaneAP2_Inactive));
        
        Exception e = assertThrows(RuntimeException.class, () -> flightService.createFlight(req));
        assertEquals("Selected airplane is inactive", e.getMessage());
    }

    @Test
    void testCreateFlight_Fail_AirplaneOverlap() {
        FlightCreateRequest req = new FlightCreateRequest();
        req.setDepartureTime(now.plusDays(1)); 
        req.setArrivalTime(now.plusDays(1).plusHours(2));
        req.setOriginAirportCode("CGK"); req.setDestinationAirportCode("DPS"); req.setClasses(List.of(new ClassFlightRequest())); req.setAirlineId("GA");
        req.setAirplaneId("PK-GAA"); // Pesawat yg sama dgn f1_Sched
        
        when(airlineRepository.findById("GA")).thenReturn(Optional.of(airlineGA));
        when(airplaneRepository.findById("PK-GAA")).thenReturn(Optional.of(airplaneAP1));
        when(flightRepository.findAll()).thenReturn(List.of(f1_Sched, f4_Overlap)); 
        
        Exception e = assertThrows(RuntimeException.class, () -> flightService.createFlight(req));
        assertEquals("Airplane is already scheduled for another flight during this time", e.getMessage());
    }

    @Test
    void testCreateFlight_Fail_CapacityExceeded() {
        ClassFlightRequest classEcon = new ClassFlightRequest("ECONOMY", 201, new BigDecimal("150")); // Kapasitas AP1 = 200
        FlightCreateRequest req = new FlightCreateRequest();
        req.setDepartureTime(now.plusHours(1)); req.setArrivalTime(now.plusHours(2)); req.setOriginAirportCode("CGK"); req.setDestinationAirportCode("DPS");
        req.setAirlineId("GA");
        req.setAirplaneId("PK-GAA");
        req.setClasses(List.of(classEcon));
        
        when(airlineRepository.findById("GA")).thenReturn(Optional.of(airlineGA));
        when(airplaneRepository.findById("PK-GAA")).thenReturn(Optional.of(airplaneAP1));
        when(flightRepository.findAll()).thenReturn(Collections.emptyList());

        Exception e = assertThrows(RuntimeException.class, () -> flightService.createFlight(req));
        assertEquals("Total seat capacity (201) exceeds airplane limit (200)", e.getMessage());
    }

    // --- Tes updateFlight ---
    // @Test
    // void testUpdateFlight_Success_StatusChangesToDelayed() {
    //     FlightCreateRequest req = new FlightCreateRequest();
    //     req.setDepartureTime(now.plusDays(1).plusHours(1)); 
    //     req.setArrivalTime(now.plusDays(1).plusHours(3));
    //     req.setClasses(Collections.emptyList()); 
        
    //     // f1_Sched status awalnya 1 (Scheduled)
    //     assertEquals(1, f1_Sched.getStatus());
        
    //     when(flightRepository.findById("GA123")).thenReturn(Optional.of(f1_Sched));
    //     when(flightRepository.findAll()).thenReturn(allFlights); // Untuk cek overlap
    //     when(flightRepository.save(any(Flight.class))).thenAnswer(inv -> inv.getArgument(0));
    //     when(airportService.getAirportByCode(anyString())).thenReturn(arCGK);
        
    //     flightService.updateFlight("GA123", req);
        
    //     // Status harus berubah jadi 4 (Delayed)
    //     assertEquals(4, f1_Sched.getStatus());
    //     verify(flightRepository, times(1)).save(f1_Sched);
    // }

    // // --- Tes updateClassFlights (Private) ---
    // @Test
    // void testUpdateFlight_UpdateClasses_Success_Add_Remove_Update() {
    //     FlightCreateRequest req = new FlightCreateRequest();
    //     req.setDepartureTime(f1_Sched.getDepartureTime());
    //     req.setArrivalTime(f1_Sched.getArrivalTime());
        
        
    //     ClassFlightRequest updateEcon = new ClassFlightRequest("ECONOMY", 150, new BigDecimal("999"));
    //     ClassFlightRequest addFirst = new ClassFlightRequest("FIRST", 10, new BigDecimal("1000"));
        
    //     req.setClasses(List.of(updateEcon, addFirst));
        
    //     when(flightRepository.findById("GA123")).thenReturn(Optional.of(f1_Sched));
    //     when(flightRepository.findAll()).thenReturn(allFlights);
    //     when(flightRepository.save(any(Flight.class))).thenAnswer(inv -> inv.getArgument(0));
    //     when(airportService.getAirportByCode(anyString())).thenReturn(arCGK);

    //     flightService.updateFlight("GA123", req);
        
    //     assertEquals(2, f1_Sched.getClasses().size()); 
        
    //     ClassFlight econ = f1_Sched.getClasses().stream().filter(c -> c.getClassType().equals("ECONOMY")).findFirst().get();
    //     assertEquals(new BigDecimal("999"), econ.getPrice()); 
        
    //     ClassFlight first = f1_Sched.getClasses().stream().filter(c -> c.getClassType().equals("FIRST")).findFirst().get();
    //     assertNotNull(first);
    //     assertEquals(10, first.getSeatCapacity());
    //     assertEquals(10, first.getClassSeats().size());
    // }
    
    // @Test
    // void testUpdateFlight_UpdateClasses_Fail_ReduceSeats() {
    //     FlightCreateRequest req = new FlightCreateRequest();
    //     req.setDepartureTime(f1_Sched.getDepartureTime());
    //     req.setArrivalTime(f1_Sched.getArrivalTime());

    //     ClassFlightRequest updateEcon = new ClassFlightRequest("ECONOMY", 1, new BigDecimal("999"));
    //     req.setClasses(List.of(updateEcon));
        
    //     when(flightRepository.findById("GA123")).thenReturn(Optional.of(f1_Sched));
    //     when(flightRepository.findAll()).thenReturn(allFlights);
        
    //     Exception e = assertThrows(RuntimeException.class, () -> flightService.updateFlight("GA123", req));
    //     assertEquals("Cannot reduce seats below booked seats for class ECONOMY", e.getMessage());
    // }

    // --- Tes getFlightDetail ---
    @Test
    void testGetFlightDetail_Success() {
        when(flightRepository.findById("GA123")).thenReturn(Optional.of(f1_Sched));
        when(airportService.getAirportByCode("CGK")).thenReturn(arCGK);
        when(airportService.getAirportByCode("DPS")).thenReturn(arDPS);

        FlightDetailResponse result = flightService.getFlightDetail("GA123");
        
        assertNotNull(result);
        assertEquals("GA123", result.getId());
        assertEquals("Soekarno-Hatta", result.getOriginAirportName());
        assertEquals("Denpasar", result.getDestinationCity());
        assertEquals("2h 0m", result.getDuration()); // Tes durasi
        
        assertEquals(2, result.getClasses().size());
        FlightDetailResponse.ClassFlightDetailDTO econ = result.getClasses().get(0);
        assertEquals("ECONOMY", econ.getClassType());
        assertEquals(2, econ.getBookedSeats());
        assertEquals(148, econ.getAvailableSeats());
        assertEquals(2, econ.getSeats().size());
        
        FlightDetailResponse.SeatDTO seat = econ.getSeats().get(0);
        assertEquals("GA123-EC001", seat.getSeatCode());
        assertTrue(seat.getIsBooked());
        assertEquals("Passenger Satu", seat.getPassengerName()); // Tes passenger name
    }

    // --- Tes cancelFlight ---
    @Test
    void testCancelFlight_Fail_HasActiveBookings() {
        f3_Cancelled.setStatus(1); // Scheduled
        f3_Cancelled.setIsDeleted(false);

        Booking b_paid = new Booking();
        b_paid.setStatus(2); // 2 = Paid 
        b_paid.setIsDeleted(false);
        f3_Cancelled.setBookings(List.of(b_paid));

        when(flightRepository.findById("GA789")).thenReturn(Optional.of(f3_Cancelled));
        
        Exception e = assertThrows(RuntimeException.class, () -> flightService.cancelFlight("GA789"));
        assertTrue(e.getMessage().contains("active booking(s)"));
    }
    
    @Test
    void testCancelFlight_Success() {
        Booking b_unpaid_real = new Booking();
        b_unpaid_real.setStatus(1); 
        b_unpaid_real.setIsDeleted(false);

        Flight flightToCancel = new Flight(); 
        flightToCancel.setStatus(1); // Scheduled
        flightToCancel.setIsDeleted(false);
        flightToCancel.setBookings(List.of(b_unpaid_real));

        when(flightRepository.findById("GA789")).thenReturn(Optional.of(flightToCancel));

        flightService.cancelFlight("GA789");

        assertEquals(5, flightToCancel.getStatus()); // Cancelled
        assertTrue(flightToCancel.getIsDeleted());

        assertEquals(3, b_unpaid_real.getStatus()); 
        assertTrue(b_unpaid_real.getIsDeleted());

        verify(flightRepository, times(1)).save(flightToCancel);
    }

}