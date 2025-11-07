package apap.ti._5.flight_2306165931_be.restservice;

import apap.ti._5.flight_2306165931_be.model.*;
import apap.ti._5.flight_2306165931_be.repository.*;
import apap.ti._5.flight_2306165931_be.restdto.request.Booking.BookingCreateRequest;
import apap.ti._5.flight_2306165931_be.restdto.request.Booking.BookingUpdateRequest;
import apap.ti._5.flight_2306165931_be.restdto.request.Booking.PassengerBookingRequest;
import apap.ti._5.flight_2306165931_be.restdto.response.BookingResponse;
import apap.ti._5.flight_2306165931_be.restdto.response.stats.BookingStatsResponse;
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
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceImplTest {

    @Mock private BookingRepository bookingRepository;
    @Mock private FlightRepository flightRepository;
    @Mock private ClassFlightRepository classFlightRepository;
    @Mock private SeatRepository seatRepository;
    @Mock private PassengerRepository passengerRepository;
    @Mock private BookingPassengerRepository bookingPassengerRepository;

    @InjectMocks
    private BookingRestServiceImpl bookingService;

    private Flight flightGA123_Scheduled;
    private Flight flightSQ456_Finished;
    private ClassFlight cfEcon, cfBiz;
    private Passenger p1, p2;
    private Seat s1A, s1B, s2A_Biz;
    private Booking b1_Unpaid, b2_Paid, b3_Cancelled;
    private BookingPassenger bp1, bp2;
    private List<Booking> allBookings;

    @BeforeEach
    void setUp() {
        Airline airline = new Airline();
        airline.setId("GA");
        airline.setName("Garuda");

        Airplane airplane = new Airplane();
        airplane.setModel("A330");

        flightGA123_Scheduled = new Flight();
        flightGA123_Scheduled.setId("GA123");
        flightGA123_Scheduled.setAirline(airline);
        flightGA123_Scheduled.setAirplane(airplane);
        flightGA123_Scheduled.setOriginAirportCode("CGK");
        flightGA123_Scheduled.setDestinationAirportCode("DPS");
        flightGA123_Scheduled.setStatus(1); // 1 = Scheduled
        flightGA123_Scheduled.setIsDeleted(false);
        flightGA123_Scheduled.setDepartureTime(LocalDateTime.now().plusDays(1));
        flightGA123_Scheduled.setArrivalTime(LocalDateTime.now().plusDays(1).plusHours(2));

        flightSQ456_Finished = new Flight();
        flightSQ456_Finished.setId("SQ456");
        flightSQ456_Finished.setAirline(airline);
        flightSQ456_Finished.setAirplane(airplane);
        flightSQ456_Finished.setOriginAirportCode("SIN");
        flightSQ456_Finished.setDestinationAirportCode("CGK");
        flightSQ456_Finished.setStatus(3); // 3 = Finished
        flightSQ456_Finished.setIsDeleted(false);
        
        cfEcon = new ClassFlight();
        cfEcon.setId(1);
        cfEcon.setFlight(flightGA123_Scheduled);
        cfEcon.setClassType("Economy");
        cfEcon.setPrice(new BigDecimal("100"));

        cfBiz = new ClassFlight();
        cfBiz.setId(2);
        cfBiz.setFlight(flightGA123_Scheduled);
        cfBiz.setClassType("Business");
        cfBiz.setPrice(new BigDecimal("300"));

        p1 = new Passenger();
        p1.setId("P1");
        p1.setFullName("Pass Satu");
        p1.setGender(1); // Male
        p1.setSeatsList(new ArrayList<>()); 

        p2 = new Passenger();
        p2.setId("P2");
        p2.setFullName("Pass Dua");
        p2.setGender(2); // Female
        p2.setSeatsList(new ArrayList<>());

        s1A = new Seat();
        s1A.setId(1);
        s1A.setSeatCode("1A");
        s1A.setClassFlight(cfEcon);
        s1A.setIsBooked(true);
        s1A.setPassenger(p1);
        p1.getSeatsList().add(s1A); 

        s1B = new Seat();
        s1B.setId(2);
        s1B.setSeatCode("1B");
        s1B.setClassFlight(cfEcon);
        s1B.setIsBooked(true);
        s1B.setPassenger(p2);
        p2.getSeatsList().add(s1B);

        s2A_Biz = new Seat(); 
        s2A_Biz.setId(3);
        s2A_Biz.setSeatCode("2A");
        s2A_Biz.setClassFlight(cfBiz);
        s2A_Biz.setIsBooked(false);

        b1_Unpaid = new Booking();
        b1_Unpaid.setId("GA123-CGK-DPS-001");
        b1_Unpaid.setFlight(flightGA123_Scheduled);
        b1_Unpaid.setClassFlight(cfEcon);
        b1_Unpaid.setContactEmail("test@email.com");
        b1_Unpaid.setContactPhone("123456");
        b1_Unpaid.setStatus(1); // Unpaid
        b1_Unpaid.setIsDeleted(false);
        b1_Unpaid.setPassengerCount(2);
        b1_Unpaid.setTotalPrice(new BigDecimal("200"));
        b1_Unpaid.setCreatedAt(LocalDateTime.now());
        b1_Unpaid.setBookingPassengers(new ArrayList<>());

        b2_Paid = new Booking(); // Booking untuk stats
        b2_Paid.setId("GA123-CGK-DPS-002");
        b2_Paid.setFlight(flightGA123_Scheduled);
        b2_Paid.setClassFlight(cfBiz);
        b2_Paid.setContactEmail("paid@email.com");
        b2_Paid.setStatus(2); // Paid
        b2_Paid.setIsDeleted(false);
        b2_Paid.setPassengerCount(1);
        b2_Paid.setTotalPrice(new BigDecimal("300"));
        b2_Paid.setCreatedAt(LocalDateTime.now()); // Bulan ini
        b2_Paid.setBookingPassengers(new ArrayList<>());
        
        b3_Cancelled = new Booking(); // Booking untuk stats
        b3_Cancelled.setId("GA123-CGK-DPS-003");
        b3_Cancelled.setFlight(flightGA123_Scheduled);
        b3_Cancelled.setClassFlight(cfEcon);
        b3_Cancelled.setContactEmail("cancel@email.com");
        b3_Cancelled.setStatus(3); // Cancelled
        b3_Cancelled.setIsDeleted(true);
        b3_Cancelled.setPassengerCount(1);
        b3_Cancelled.setTotalPrice(new BigDecimal("100"));
        b3_Cancelled.setCreatedAt(LocalDateTime.now()); // Bulan ini
        b3_Cancelled.setBookingPassengers(new ArrayList<>());

        bp1 = BookingPassenger.builder()
                .booking(b1_Unpaid)
                .passenger(p1)
                .build();
                
        bp2 = BookingPassenger.builder()
                .booking(b1_Unpaid)
                .passenger(p2)
                .build();

        b1_Unpaid.getBookingPassengers().addAll(List.of(bp1, bp2));

        allBookings = List.of(b1_Unpaid, b2_Paid, b3_Cancelled);
    }

    // --- Tes getAllBookings ---
    @Test
    void testGetAllBookings_NoFilters() {
        when(bookingRepository.findAll()).thenReturn(allBookings);
        List<BookingResponse> result = bookingService.getAllBookings(null, null, null, null, null);
        assertEquals(3, result.size());
    }
    
    @Test
    void testGetAllBookings_FilterByFlightNumber() {
        when(bookingRepository.findAll()).thenReturn(allBookings);
        List<BookingResponse> result = bookingService.getAllBookings("GA123", null, null, null, null);
        assertEquals(3, result.size());
    }

    @Test
    void testGetAllBookings_FilterByStatus() {
        when(bookingRepository.findAll()).thenReturn(allBookings);
        List<BookingResponse> result = bookingService.getAllBookings(null, 1, null, null, null); // Unpaid
        assertEquals(1, result.size());
        assertEquals("Unpaid", result.get(0).getStatus());
    }
    
    @Test
    void testGetAllBookings_FilterByEmail() {
        when(bookingRepository.findAll()).thenReturn(allBookings);
        List<BookingResponse> result = bookingService.getAllBookings(null, null, "test@email.com", null, null);
        assertEquals(1, result.size());
    }
    
    @Test
    void testGetAllBookings_FilterByIsDeletedTrue() {
        when(bookingRepository.findAll()).thenReturn(allBookings);
        List<BookingResponse> result = bookingService.getAllBookings(null, null, null, true, null);
        assertEquals(1, result.size());
        assertEquals("Cancelled", result.get(0).getStatus());
    }

    @Test
    void testGetAllBookings_FilterByIsDeletedFalse() {
        when(bookingRepository.findAll()).thenReturn(allBookings);
        List<BookingResponse> result = bookingService.getAllBookings(null, null, null, false, null);
        assertEquals(2, result.size()); // Unpaid dan Paid
    }

    @Test
    void testGetAllBookings_FilterBySearchId() {
        when(bookingRepository.findAll()).thenReturn(allBookings);
        List<BookingResponse> result = bookingService.getAllBookings(null, null, null, null, "DPS-001");
        assertEquals(1, result.size());
    }

    @Test
    void testGetAllBookings_FilterBySearchEmail() {
        when(bookingRepository.findAll()).thenReturn(allBookings);
        List<BookingResponse> result = bookingService.getAllBookings(null, null, null, null, "paid@email");
        assertEquals(1, result.size());
    }
    
    @Test
    void testGetAllBookings_FilterBySearchPhone() {
        when(bookingRepository.findAll()).thenReturn(allBookings);
        List<BookingResponse> result = bookingService.getAllBookings(null, null, null, null, "123456");
        assertEquals(1, result.size());
    }

    // --- Tes getBookingById ---
    @Test
    void testGetBookingById_Success() {
        when(bookingRepository.findById("GA123-CGK-DPS-001")).thenReturn(Optional.of(b1_Unpaid));
        
        BookingResponse result = bookingService.getBookingById("GA123-CGK-DPS-001");
        
        assertNotNull(result);
        assertEquals("GA123-CGK-DPS-001", result.getId());
        assertEquals("Unpaid", result.getStatus());
        assertEquals(2, result.getPassengers().size());
        // Tes logika mapping seatCode
        assertEquals("1A", result.getPassengers().get(0).getSeatCode());
        assertEquals("1B", result.getPassengers().get(1).getSeatCode());
    }

    @Test
    void testGetBookingById_NotFound() {
        when(bookingRepository.findById(anyString())).thenReturn(Optional.empty());
        
        Exception e = assertThrows(RuntimeException.class, () -> {
            bookingService.getBookingById("NOT-FOUND");
        });
        assertEquals("Booking not found", e.getMessage());
    }

    @Test
    void testHelperStringMethods() {
        b1_Unpaid.setStatus(99); // Default
        flightGA123_Scheduled.setStatus(99); // Default
        p1.setGender(99); // Default
        
        when(bookingRepository.findById("B1")).thenReturn(Optional.of(b1_Unpaid));
        BookingResponse res = bookingService.getBookingById("B1");
        
        assertEquals("Unknown", res.getStatus());
        assertEquals("Unknown", res.getFlightStatus());
        assertEquals("Unknown", res.getPassengers().get(0).getGender());

        p2.setGender(3); // Other
        flightGA123_Scheduled.setStatus(2); // In Flight
        BookingResponse res2 = bookingService.getBookingById("B1");
        assertEquals("Other", res2.getPassengers().get(1).getGender());
        assertEquals("In Flight", res2.getFlightStatus());
    }

    // --- Tes createBooking ---
    @Test
    void testCreateBooking_Success() {
        PassengerBookingRequest pr1 = new PassengerBookingRequest();
        pr1.setPassengerId("P1");
        pr1.setSeatCode("1A");
        BookingCreateRequest req = new BookingCreateRequest();
        req.setFlightId("GA123");
        req.setClassFlightId(1);
        req.setContactEmail("new@mail.com");
        req.setContactPhone("987");
        req.setPassengers(List.of(pr1));

        Seat newSeat1A = new Seat();
        newSeat1A.setId(10); 
        newSeat1A.setClassFlight(cfEcon);
        newSeat1A.setSeatCode("1A");
        newSeat1A.setIsBooked(false);
        newSeat1A.setPassenger(null);

        when(flightRepository.findById("GA123")).thenReturn(Optional.of(flightGA123_Scheduled));
        when(classFlightRepository.findById(1)).thenReturn(Optional.of(cfEcon));
        when(seatRepository.countByClassFlight_IdAndIsBookedFalse(1)).thenReturn(10L);
        when(passengerRepository.findById("P1")).thenReturn(Optional.of(p1));
        when(seatRepository.findBySeatCodeAndClassFlight("1A", cfEcon)).thenReturn(Optional.of(newSeat1A));
        when(bookingRepository.countByIdStartingWith(anyString())).thenReturn(0L); 
        when(bookingRepository.save(any(Booking.class))).thenAnswer(inv -> inv.getArgument(0)); 
        when(passengerRepository.findById("P1")).thenReturn(Optional.of(p1)); 
        when(seatRepository.findBySeatCodeAndClassFlight("1A", cfEcon)).thenReturn(Optional.of(newSeat1A)); 
        when(seatRepository.save(any(Seat.class))).thenReturn(newSeat1A); // Simpan seat
        when(seatRepository.countByClassFlight_IdAndIsBookedFalse(1)).thenReturn(9L); // Sisa 9
        when(classFlightRepository.save(any(ClassFlight.class))).thenReturn(cfEcon);

        BookingResponse result = bookingService.createBooking(req);

        assertNotNull(result);
        assertEquals("new@mail.com", result.getContactEmail());
        assertEquals(1, result.getPassengerCount());
        assertEquals("Unpaid", result.getStatus());
        assertEquals(new BigDecimal("100"), result.getTotalPrice());
        
        assertTrue(newSeat1A.getIsBooked());
        assertEquals(p1, newSeat1A.getPassenger());
        assertEquals(9, cfEcon.getAvailableSeats());
        
        verify(seatRepository, times(1)).save(newSeat1A);
        verify(classFlightRepository, times(1)).save(cfEcon);
        verify(bookingRepository, times(1)).save(any(Booking.class));
    }
    
    @Test
    void testCreateBooking_Fail_FlightNotFound() {
        BookingCreateRequest req = new BookingCreateRequest();
        req.setFlightId("NOT-FOUND");
        when(flightRepository.findById("NOT-FOUND")).thenReturn(Optional.empty());
        
        Exception e = assertThrows(RuntimeException.class, () -> bookingService.createBooking(req));
        assertEquals("Flight not found: NOT-FOUND", e.getMessage());
    }

    @Test
    void testCreateBooking_Fail_FlightNotScheduled() {
        BookingCreateRequest req = new BookingCreateRequest();
        req.setFlightId("SQ456");
        when(flightRepository.findById("SQ456")).thenReturn(Optional.of(flightSQ456_Finished));
        
        Exception e = assertThrows(RuntimeException.class, () -> bookingService.createBooking(req));
        assertEquals("Can only book scheduled flights. Current status: Cancelled", e.getMessage());    }

    @Test
    void testCreateBooking_Fail_FlightIsDeleted() {
        BookingCreateRequest req = new BookingCreateRequest();
        req.setFlightId("GA123");
        flightGA123_Scheduled.setIsDeleted(true);
        when(flightRepository.findById("GA123")).thenReturn(Optional.of(flightGA123_Scheduled));
        
        Exception e = assertThrows(RuntimeException.class, () -> bookingService.createBooking(req));
        assertEquals("Cannot book a cancelled flight", e.getMessage());
        flightGA123_Scheduled.setIsDeleted(false); // reset
    }

    @Test
    void testCreateBooking_Fail_ClassFlightNotFound() {
        BookingCreateRequest req = new BookingCreateRequest();
        req.setFlightId("GA123");
        req.setClassFlightId(99);
        when(flightRepository.findById("GA123")).thenReturn(Optional.of(flightGA123_Scheduled));
        when(classFlightRepository.findById(99)).thenReturn(Optional.empty());
        
        Exception e = assertThrows(RuntimeException.class, () -> bookingService.createBooking(req));
        assertEquals("Class Flight not found: 99", e.getMessage());
    }

    @Test
    void testCreateBooking_Fail_ClassFlightMismatch() {
        BookingCreateRequest req = new BookingCreateRequest();
        req.setFlightId("GA123");
        req.setClassFlightId(1);
        cfEcon.setFlight(flightSQ456_Finished); 
        when(flightRepository.findById("GA123")).thenReturn(Optional.of(flightGA123_Scheduled));
        when(classFlightRepository.findById(1)).thenReturn(Optional.of(cfEcon));
        
        Exception e = assertThrows(RuntimeException.class, () -> bookingService.createBooking(req));
        assertEquals("Class Flight 1 does not belong to Flight GA123", e.getMessage());
        cfEcon.setFlight(flightGA123_Scheduled); 
    }

@Test
    void testCreateBooking_Fail_NotEnoughSeats() {
        BookingCreateRequest req = new BookingCreateRequest();
        req.setFlightId("GA123");
        req.setClassFlightId(1);
        
        PassengerBookingRequest pr1 = new PassengerBookingRequest();
        pr1.setPassengerId("P1");
        pr1.setSeatCode("1A");

        PassengerBookingRequest pr2 = new PassengerBookingRequest();
        pr2.setPassengerId("P2");
        pr2.setSeatCode("1B");
        
        req.setPassengers(List.of(pr1, pr2)); 
        
        when(flightRepository.findById("GA123")).thenReturn(Optional.of(flightGA123_Scheduled));
        when(classFlightRepository.findById(1)).thenReturn(Optional.of(cfEcon));
        when(seatRepository.countByClassFlight_IdAndIsBookedFalse(1)).thenReturn(1L); 
        
        Exception e = assertThrows(RuntimeException.class, () -> bookingService.createBooking(req));
        assertEquals("Not enough available seats. Available: 1, Requested: 2", e.getMessage());
    }
    
    @Test
    void testCreateBooking_Fail_DuplicateSeatsInRequest() {
        BookingCreateRequest req = new BookingCreateRequest();
        req.setFlightId("GA123");
        req.setClassFlightId(1);

        PassengerBookingRequest pr1 = new PassengerBookingRequest();
        pr1.setPassengerId("P1");
        pr1.setSeatCode("1A");

        PassengerBookingRequest pr2 = new PassengerBookingRequest();
        pr2.setPassengerId("P2");
        pr2.setSeatCode("1A");
        
        req.setPassengers(List.of(pr1, pr2));
        
        when(flightRepository.findById("GA123")).thenReturn(Optional.of(flightGA123_Scheduled));
        when(classFlightRepository.findById(1)).thenReturn(Optional.of(cfEcon));
        when(seatRepository.countByClassFlight_IdAndIsBookedFalse(1)).thenReturn(10L);
        
        Exception e = assertThrows(RuntimeException.class, () -> bookingService.createBooking(req));
        assertEquals("Duplicate seat codes detected", e.getMessage());
    }

    @Test
    void testCreateBooking_Fail_DuplicatePassengerInRequest() {
        BookingCreateRequest req = new BookingCreateRequest();
        req.setFlightId("GA123");
        req.setClassFlightId(1);

        PassengerBookingRequest pr1 = new PassengerBookingRequest();
        pr1.setPassengerId("P1");
        pr1.setSeatCode("1A");

        PassengerBookingRequest pr2 = new PassengerBookingRequest();
        pr2.setPassengerId("P1"); 
        pr2.setSeatCode("1B");
        
        req.setPassengers(List.of(pr1, pr2));
        
        when(flightRepository.findById("GA123")).thenReturn(Optional.of(flightGA123_Scheduled));
        when(classFlightRepository.findById(1)).thenReturn(Optional.of(cfEcon));
        when(seatRepository.countByClassFlight_IdAndIsBookedFalse(1)).thenReturn(10L);
        
        Exception e = assertThrows(RuntimeException.class, () -> bookingService.createBooking(req));
        assertEquals("Duplicate passenger IDs detected", e.getMessage());
    }
    
    @Test
    void testCreateBooking_Fail_PassengerNotFound() {
        BookingCreateRequest req = new BookingCreateRequest();
        req.setFlightId("GA123");
        req.setClassFlightId(1);
        
        PassengerBookingRequest pr1 = new PassengerBookingRequest();
        pr1.setPassengerId("P-NOT-FOUND");
        pr1.setSeatCode("1A");
        
        req.setPassengers(List.of(pr1));
        
        when(flightRepository.findById("GA123")).thenReturn(Optional.of(flightGA123_Scheduled));
        when(classFlightRepository.findById(1)).thenReturn(Optional.of(cfEcon));
        when(seatRepository.countByClassFlight_IdAndIsBookedFalse(1)).thenReturn(10L);
        when(passengerRepository.findById("P-NOT-FOUND")).thenReturn(Optional.empty()); 

        Exception e = assertThrows(RuntimeException.class, () -> bookingService.createBooking(req));
        assertEquals("Passenger not found: P-NOT-FOUND", e.getMessage());
    }
    
    @Test
    void testCreateBooking_Fail_SeatNotFound() {
        BookingCreateRequest req = new BookingCreateRequest();
        req.setFlightId("GA123");
        req.setClassFlightId(1);

        PassengerBookingRequest pr1 = new PassengerBookingRequest();
        pr1.setPassengerId("P1");
        pr1.setSeatCode("99Z"); 

        req.setPassengers(List.of(pr1));
        
        when(flightRepository.findById("GA123")).thenReturn(Optional.of(flightGA123_Scheduled));
        when(classFlightRepository.findById(1)).thenReturn(Optional.of(cfEcon));
        when(seatRepository.countByClassFlight_IdAndIsBookedFalse(1)).thenReturn(10L);
        when(passengerRepository.findById("P1")).thenReturn(Optional.of(p1));
        when(seatRepository.findBySeatCodeAndClassFlight("99Z", cfEcon)).thenReturn(Optional.empty()); 
        
        Exception e = assertThrows(RuntimeException.class, () -> bookingService.createBooking(req));
        assertEquals("Seat 99Z not found in class Economy", e.getMessage());
    }

    @Test
    void testCreateBooking_Fail_SeatAlreadyBooked() {
        BookingCreateRequest req = new BookingCreateRequest();
        req.setFlightId("GA123");
        req.setClassFlightId(1);

        PassengerBookingRequest pr1 = new PassengerBookingRequest();
        pr1.setPassengerId("P1");
        pr1.setSeatCode("1A");
        
        req.setPassengers(List.of(pr1));
        
        Seat bookedSeat = new Seat();
        bookedSeat.setId(10);
        bookedSeat.setClassFlight(cfEcon);
        bookedSeat.setSeatCode("1A");
        bookedSeat.setIsBooked(true);
        bookedSeat.setPassenger(p2);

        when(flightRepository.findById("GA123")).thenReturn(Optional.of(flightGA123_Scheduled));
        when(classFlightRepository.findById(1)).thenReturn(Optional.of(cfEcon));
        when(seatRepository.countByClassFlight_IdAndIsBookedFalse(1)).thenReturn(10L);
        when(passengerRepository.findById("P1")).thenReturn(Optional.of(p1));
        when(seatRepository.findBySeatCodeAndClassFlight("1A", cfEcon)).thenReturn(Optional.of(bookedSeat)); // Kursi sudah di-book
        
        Exception e = assertThrows(RuntimeException.class, () -> bookingService.createBooking(req));
        assertEquals("Seat already booked: 1A", e.getMessage());
    }

    // --- Tes cancelBooking ---
    @Test
    void testCancelBooking_Success() {
        when(bookingRepository.findById("GA123-CGK-DPS-001")).thenReturn(Optional.of(b1_Unpaid));
        when(seatRepository.findSeatsByPassengerAndFlight(p1, flightGA123_Scheduled)).thenReturn(List.of(s1A));
        when(seatRepository.findSeatsByPassengerAndFlight(p2, flightGA123_Scheduled)).thenReturn(List.of(s1B));
        
        when(seatRepository.countByClassFlight_IdAndIsBookedFalse(cfEcon.getId())).thenReturn(2L); // 2 kursi akan kosong
        
        assertTrue(s1A.getIsBooked());
        assertEquals(p1, s1A.getPassenger());
        assertEquals(1, b1_Unpaid.getStatus());
        
        bookingService.cancelBooking("GA123-CGK-DPS-001");
        
        assertFalse(s1A.getIsBooked());
        assertNull(s1A.getPassenger());
        assertFalse(s1B.getIsBooked());
        assertNull(s1B.getPassenger());
        assertEquals(3, b1_Unpaid.getStatus()); // Cancelled
        assertTrue(b1_Unpaid.getIsDeleted());
        assertEquals(2, cfEcon.getAvailableSeats());
        
        // Verify
        verify(seatRepository, times(1)).saveAll(List.of(s1A, s1B));
        verify(classFlightRepository, times(1)).save(cfEcon);
        verify(bookingRepository, times(1)).save(b1_Unpaid);
    }
    
    @Test
    void testCancelBooking_Fail_NotFound() {
        when(bookingRepository.findById("NOT-FOUND")).thenReturn(Optional.empty());
        Exception e = assertThrows(RuntimeException.class, () -> bookingService.cancelBooking("NOT-FOUND"));
        assertEquals("Booking not found", e.getMessage());
    }
    
    @Test
    void testCancelBooking_Fail_AlreadyCancelled() {
        when(bookingRepository.findById("B3")).thenReturn(Optional.of(b3_Cancelled));
        Exception e = assertThrows(RuntimeException.class, () -> bookingService.cancelBooking("B3"));
        assertEquals("Booking is already cancelled", e.getMessage());
    }

    @Test
    void testCancelBooking_Fail_Rescheduled() {
        b1_Unpaid.setStatus(4); // Rescheduled
        when(bookingRepository.findById("B1")).thenReturn(Optional.of(b1_Unpaid));
        Exception e = assertThrows(RuntimeException.class, () -> bookingService.cancelBooking("B1"));
        assertEquals("Cannot cancel a rescheduled booking", e.getMessage());
    }
    
    

    // --- Tes updateBooking ---
    @Test
    void testUpdateBooking_Success_ChangeClassAndPassenger() {
        PassengerBookingRequest newPR = new PassengerBookingRequest();
        newPR.setPassengerId("P1");
        newPR.setSeatCode("2A");
        BookingUpdateRequest req = new BookingUpdateRequest();
        req.setClassFlightId(cfBiz.getId());
        req.setContactEmail("updated@mail.com");
        req.setContactPhone("111");
        req.setPassengers(List.of(newPR));

        when(bookingRepository.findById("GA123-CGK-DPS-001")).thenReturn(Optional.of(b1_Unpaid));
        when(classFlightRepository.findById(cfBiz.getId())).thenReturn(Optional.of(cfBiz));
        
        // Release old seats (1A, 1B)
        when(seatRepository.findSeatsByPassengerAndFlight(p1, flightGA123_Scheduled)).thenReturn(List.of(s1A));
        when(seatRepository.findSeatsByPassengerAndFlight(p2, flightGA123_Scheduled)).thenReturn(List.of(s1B));

        // Book new seat (2A)
        when(passengerRepository.findById("P1")).thenReturn(Optional.of(p1));
        when(seatRepository.findBySeatCodeAndClassFlight("2A", cfBiz)).thenReturn(Optional.of(s2A_Biz));
        
        // Update counts
        when(seatRepository.countByClassFlight_IdAndIsBookedFalse(cfEcon.getId())).thenReturn(2L); // 2 kursi kosong di Econ
        when(seatRepository.countByClassFlight_IdAndIsBookedFalse(cfBiz.getId())).thenReturn(0L); // 0 kursi kosong di Biz

        when(bookingRepository.save(any(Booking.class))).thenAnswer(inv -> inv.getArgument(0));

        assertEquals(2, b1_Unpaid.getPassengerCount());
        assertEquals(cfEcon, b1_Unpaid.getClassFlight());
        assertTrue(s1A.getIsBooked());
        assertFalse(s2A_Biz.getIsBooked());

        BookingResponse result = bookingService.updateBooking("GA123-CGK-DPS-001", req);

        assertEquals(1, b1_Unpaid.getPassengerCount());
        assertEquals(cfBiz, b1_Unpaid.getClassFlight());
        assertEquals("updated@mail.com", b1_Unpaid.getContactEmail());
        assertEquals(new BigDecimal("300"), b1_Unpaid.getTotalPrice());
        
        assertFalse(s1A.getIsBooked()); // Kursi lama ke-release
        assertFalse(s1B.getIsBooked());
        assertTrue(s2A_Biz.getIsBooked()); // Kursi baru ke-book
        assertEquals(p1, s2A_Biz.getPassenger());
        
        assertEquals(2, cfEcon.getAvailableSeats()); // count Econ di-update
        assertEquals(0, cfBiz.getAvailableSeats()); // count Biz di-update

        // Verify
        verify(bookingPassengerRepository, times(1)).deleteAll(anyList());
        verify(seatRepository, times(1)).saveAll(List.of(s1A, s1B)); // release
        verify(seatRepository, times(1)).saveAll(List.of(s2A_Biz)); // book
        verify(classFlightRepository, times(1)).save(cfEcon);
        verify(classFlightRepository, times(1)).save(cfBiz);
    }
    

    @Test
    void testUpdateBooking_Fail_BookingCancelled() {
        BookingUpdateRequest req = new BookingUpdateRequest();
        when(bookingRepository.findById("B3")).thenReturn(Optional.of(b3_Cancelled));
        
        Exception e = assertThrows(RuntimeException.class, () -> bookingService.updateBooking("B3", req));
        assertEquals("Cannot update a Cancelled or Rescheduled booking", e.getMessage());
    }

    // --- Tes getBookingStats ---
    @Test
    void testGetBookingStats_Success() {
      
        Booking b4_Paid_OtherFlight = new Booking();
        b4_Paid_OtherFlight.setId("SQ456-SIN-CGK-001");
        b4_Paid_OtherFlight.setFlight(flightSQ456_Finished); // Flight SQ456
        b4_Paid_OtherFlight.setStatus(2); // Paid
        b4_Paid_OtherFlight.setTotalPrice(new BigDecimal("500"));
        b4_Paid_OtherFlight.setCreatedAt(LocalDateTime.now());
        
        Booking b5_LastMonth = new Booking();
        b5_LastMonth.setFlight(flightGA123_Scheduled);
        b5_LastMonth.setStatus(2);
        b5_LastMonth.setTotalPrice(new BigDecimal("1000"));
        b5_LastMonth.setCreatedAt(LocalDateTime.now().minusMonths(1));

        List<Booking> statsBookings = List.of(b1_Unpaid, b2_Paid, b3_Cancelled, b4_Paid_OtherFlight, b5_LastMonth);
        when(bookingRepository.findAll()).thenReturn(statsBookings);

        LocalDate now = LocalDate.now();
        BookingStatsResponse result = bookingService.getBookingStats(now.getMonthValue(), now.getYear());


        assertEquals(3, result.getTotalBookings()); 
        assertEquals(new BigDecimal("1000"), result.getTotalRevenue());
        
        assertEquals(String.format("2 bookings - %s", flightGA123_Scheduled.getId()), result.getTopPerformingFlight());
        
        // Chart data
        assertEquals(2, result.getRevenueChartData().size());
        // Revenue GA123 = 200 + 300 = 500
        assertTrue(result.getRevenueChartData().stream()
            .anyMatch(item -> item.getFlightId().equals("GA123") && item.getTotalRevenue().equals(new BigDecimal("500"))));
        // Revenue SQ456 = 500
        assertTrue(result.getRevenueChartData().stream()
            .anyMatch(item -> item.getFlightId().equals("SQ456") && item.getTotalRevenue().equals(new BigDecimal("500"))));
    }
    
    @Test
    void testGetBookingStats_NoData() {
        when(bookingRepository.findAll()).thenReturn(Collections.emptyList());
        
        LocalDate now = LocalDate.now();
        BookingStatsResponse result = bookingService.getBookingStats(now.getMonthValue(), now.getYear());

        assertEquals(0, result.getTotalBookings());
        assertEquals(BigDecimal.ZERO, result.getTotalRevenue());
        assertEquals("N/A", result.getTopPerformingFlight());
        assertTrue(result.getRevenueChartData().isEmpty());
    }

    @Test
    void testGetBookingStats_UsesCurrentMonthYearIfNull() {
        when(bookingRepository.findAll()).thenReturn(Collections.emptyList());
        
        BookingStatsResponse result = bookingService.getBookingStats(null, null); 
        
        LocalDate now = LocalDate.now();
        String expectedPeriod = now.getMonth().name() + " " + now.getYear();
        assertEquals(expectedPeriod, result.getPeriod());
    }
}