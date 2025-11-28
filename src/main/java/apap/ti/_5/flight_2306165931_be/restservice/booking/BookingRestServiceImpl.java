package apap.ti._5.flight_2306165931_be.restservice.booking;

import apap.ti._5.flight_2306165931_be.repository.*;
import apap.ti._5.flight_2306165931_be.model.*;
import apap.ti._5.flight_2306165931_be.restdto.request.Bill.CreateBillRequestDTO;
import apap.ti._5.flight_2306165931_be.restdto.request.Booking.BookingCreateRequest;
import apap.ti._5.flight_2306165931_be.restdto.request.Booking.BookingUpdateRequest;
import apap.ti._5.flight_2306165931_be.restdto.response.BookingResponse;
import apap.ti._5.flight_2306165931_be.restdto.response.stats.BookingStatsResponse;
import apap.ti._5.flight_2306165931_be.restdto.response.stats.FlightRevenueChartItem;
import apap.ti._5.flight_2306165931_be.restservice.bill.BillService;
import apap.ti._5.flight_2306165931_be.restdto.request.Booking.PassengerBookingRequest;
import lombok.RequiredArgsConstructor;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.core.Authentication;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Month;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class BookingRestServiceImpl implements BookingRestService{
    
    private final BookingRepository bookingRepository;
    private final FlightRepository flightRepository;
    private final ClassFlightRepository classFlightRepository;
    private final SeatRepository seatRepository;
    private final PassengerRepository passengerRepository;
    private final BookingPassengerRepository bookingPassengerRepository;

    private final BillService billService;


    @Override
    public List<BookingResponse> getAllBookings(
            String flightNumber,
            Integer status,
            String email,
            Boolean isDeleted, 
            String search) {

        List<Booking> allBookings = bookingRepository.findAll();

        final String searchTerm = (search != null && !search.trim().isEmpty()) 
                                    ? search.trim().toLowerCase() 
                                    : null;

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String currentRole = auth.getAuthorities().iterator().next().getAuthority();

        String currentUserId = "";
        if (auth.getPrincipal() instanceof apap.ti._5.flight_2306165931_be.security.CustomUserDetails) {
             var user = (apap.ti._5.flight_2306165931_be.security.CustomUserDetails) auth.getPrincipal();
             currentUserId = user.getId();
        } else {
             currentUserId = auth.getName(); // Fallback
        }

        final String finalCurrentUserId = currentUserId;

        List<Booking> filteredBookings = allBookings.stream()
                
                .filter(b -> {
                    if ("Customer".equals(currentRole)) {
                        return b.getUserId() != null && b.getUserId().equals(finalCurrentUserId);
                    }
                    return true; // Admin boleh lihat semua
                })

                .filter(b -> flightNumber == null || flightNumber.trim().isEmpty() ||
                        (b.getFlight() != null && b.getFlight().getId() != null &&
                                b.getFlight().getId().toLowerCase().contains(flightNumber.toLowerCase())))

                .filter(b -> status == null || (b.getStatus() != null && b.getStatus().equals(status)))

                .filter(b -> {
                    if ("Customer".equals(currentRole)) return true;
                    
                    return email == null || email.isEmpty() || 
                           (b.getContactEmail() != null && b.getContactEmail().toLowerCase().contains(email.toLowerCase()));
                })

                .filter(b -> {
                    if ("Customer".equals(currentRole)) {
                        return true;
                    }

                    if (Boolean.TRUE.equals(isDeleted)) {
                        return Boolean.TRUE.equals(b.getIsDeleted());
                    }
                    
                    return Boolean.FALSE.equals(b.getIsDeleted());
                })

                .filter(b -> searchTerm == null ||
                        (b.getId() != null && b.getId().toLowerCase().contains(searchTerm)) ||
                        (b.getFlight() != null && b.getFlight().getId() != null && 
                         b.getFlight().getId().toLowerCase().contains(searchTerm)) ||
                        (b.getContactEmail() != null && b.getContactEmail().toLowerCase().contains(searchTerm)) ||
                        (b.getContactPhone() != null && b.getContactPhone().toLowerCase().contains(searchTerm))
                )

                // SORTING BY NEWEST
                .sorted(Comparator.comparing(Booking::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .collect(Collectors.toList());

        return filteredBookings.stream()
                .map(this::mapToBookingResponse)
                .collect(Collectors.toList());
    }


  
    @Override
    public BookingResponse getBookingById(String id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        if (Boolean.TRUE.equals(booking.getIsDeleted()) && booking.getStatus() != 3) {
            throw new RuntimeException("Booking not found");
        }

        Flight flight = booking.getFlight();
        BookingResponse response = mapToBookingResponse(booking);

        // warning jika flight sudah dibatalkan
        if (flight.getStatus() == 5) { // 5 = Cancelled
            response.setFlightWarning("Flight has been cancelled");
        }

        // Jika flight selesai, kursi tetap ditampilkan sebagai riwayat
        if (flight.getStatus() == 3) { // 3 = Finished
            response.setFlightStatus("Finished");
        }

        return response;
    }



    @Override
    @Transactional
    public BookingResponse createBooking(BookingCreateRequest request) {
        
        // Validasi Flight & Class Flight 
        Flight flight = flightRepository.findById(request.getFlightId())
                .orElseThrow(() -> new RuntimeException("Flight not found: " + request.getFlightId()));
        
        if (flight.getStatus() != 1) { // 1 = Scheduled
            throw new RuntimeException("Can only book scheduled flights. Current status: " + getStatusString(flight.getStatus()));
        }
        if (flight.getIsDeleted()) {
            throw new RuntimeException("Cannot book a cancelled flight");
        }
        
        ClassFlight classFlight = classFlightRepository.findById(request.getClassFlightId())
                .orElseThrow(() -> new RuntimeException("Class Flight not found: " + request.getClassFlightId()));
        if (!classFlight.getFlight().getId().equals(flight.getId())) {
            throw new RuntimeException("Class Flight " + classFlight.getId() + " does not belong to Flight " + flight.getId());
        }

        // count passengerCount DARI LIST 
        int passengerCount = request.getPassengers().size();
        
        // Validasi available seats 
        long availableCount = seatRepository.countByClassFlight_IdAndIsBookedFalse(request.getClassFlightId());
        if (availableCount < passengerCount) { 
            throw new RuntimeException("Not enough available seats. Available: " + availableCount + ", Requested: " + passengerCount);
        }

        if (passengerCount > 10) {
            throw new RuntimeException("Maximum 10 passengers per booking");
        }

        List<String> seatCodes = new ArrayList<>();
        List<String> passengerIds = new ArrayList<>();

        for (PassengerBookingRequest pr : request.getPassengers()) {
                seatCodes.add(pr.getSeatCode());
                passengerIds.add(pr.getPassengerId()); 
            }
        
        // Cek duplikat seat
        if (seatCodes.size() != seatCodes.stream().distinct().count()) {
            throw new RuntimeException("Duplicate seat codes detected");
        }
        
        // Cek duplikat penumpang (1 penumpang gaboleh di-book 2x di 1 flight)
        if (passengerIds.size() != passengerIds.stream().distinct().count()) {
            throw new RuntimeException("Duplicate passenger IDs detected");
        }
        
        List<Passenger> passengerList = new ArrayList<>(); 
        
        for (PassengerBookingRequest pr : request.getPassengers()) {
                Passenger passenger = passengerRepository.findById(pr.getPassengerId()) 
                        .orElseThrow(() -> new RuntimeException("Passenger not found: " + pr.getPassengerId()));
            
            passengerList.add(passenger); 

            // validasi Seat
            Seat seat = seatRepository.findBySeatCodeAndClassFlight(pr.getSeatCode(), classFlight)
                .orElseThrow(() -> new RuntimeException("Seat " + pr.getSeatCode() + " not found in class " + classFlight.getClassType()));

            if (seat.getIsBooked()) { throw new RuntimeException("Seat already booked: " + pr.getSeatCode()); }
        }
        
        // Generate Booking ID & Total Price
        String bookingId = generateBookingId(flight);
        BigDecimal totalPrice = classFlight.getPrice().multiply(BigDecimal.valueOf(passengerCount));


        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String currentUserId = null;

        if (auth.getPrincipal() instanceof apap.ti._5.flight_2306165931_be.security.CustomUserDetails) {
            var user = (apap.ti._5.flight_2306165931_be.security.CustomUserDetails) auth.getPrincipal();
            currentUserId = user.getId();
        } else {
            currentUserId = auth.getName();
        }

        // Buat Booking
        Booking booking = Booking.builder()
                .id(bookingId)
                .flight(flight)
                .classFlight(classFlight)
                .contactEmail(request.getContactEmail())
                .contactPhone(request.getContactPhone())
                .passengerCount(passengerCount)
                .status(1) // Unpaid
                .totalPrice(totalPrice)
                .isDeleted(false)
                .bookingPassengers(new ArrayList<>()) // list join table
                .userId(currentUserId)
                .build();
        
        Booking savedBooking = bookingRepository.save(booking);
        
        //Loop PassengerRequest, Buat Passenger, Link Seat, Buat Link Join Table
        for (PassengerBookingRequest pr : request.getPassengers()) {
            
                Passenger savedPassenger = passengerRepository.findById(pr.getPassengerId()).get();
                
                // assign seat
                Seat seat = seatRepository.findBySeatCodeAndClassFlight(pr.getSeatCode(), classFlight)
                .orElseThrow(() -> new RuntimeException("Seat not found: " + pr.getSeatCode())); 
                
                seat.setPassenger(savedPassenger);
                seat.setIsBooked(true);
                seatRepository.save(seat);

                // Simpan relasi ke tabel booking_passenger 
                BookingPassenger bpLink = BookingPassenger.builder()
                        .booking(savedBooking)
                        .passenger(savedPassenger)
                        .build();

                savedBooking.getBookingPassengers().add(bpLink);
            }
        
        // update available seats
        long remainingSeats = seatRepository.countByClassFlight_IdAndIsBookedFalse(classFlight.getId());
        classFlight.setAvailableSeats((int) remainingSeats);
        classFlightRepository.save(classFlight);

     try {
            String customerIdForBill = currentUserId;

            if (customerIdForBill == null || customerIdForBill.equals("anonymousUser")) {
                customerIdForBill = request.getContactEmail();
            }

            CreateBillRequestDTO billRequest = new CreateBillRequestDTO();
            billRequest.setCustomerId(customerIdForBill); // UUID Masuk Sini
            billRequest.setServiceName(ServiceName.FLIGHT);
            billRequest.setServiceReferenceId(savedBooking.getId());
            billRequest.setDescription("Flight Booking " + flight.getId() + " (" + flight.getOriginAirportCode() + "-" + flight.getDestinationAirportCode() + ")");
            billRequest.setAmount(totalPrice.longValue()); 
            // billRequest.setDueDate(LocalDate.now().plusDays(1)); 

            billService.createBill(billRequest);
            
            System.out.println("Bill created successfully for Booking ID: " + savedBooking.getId());

        } catch (Exception e) {
            System.err.println("Failed to create Bill: " + e.getMessage());
        }
        
        return mapToBookingResponse(savedBooking); 
    }



    @Override
    public void cancelBooking(String bookingId) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        Flight flight = booking.getFlight();

        // Jika Flight sudah di-cancel, cancel semua booking aktif
        if (Boolean.TRUE.equals(flight.getIsDeleted())) {
            List<Booking> activeBookings = bookingRepository.findByFlight_IdAndStatusIn(
                    flight.getId(),
                    List.of(1, 2) // 1=Unpaid, 2=Paid
            );
            for (Booking b : activeBookings) {
                cancelSingleBooking(b);
            }
            return;
        }

        cancelSingleBooking(booking);
    }

    private void cancelSingleBooking(Booking booking) {
        // Validasi Booking
        if (booking.getStatus() == 3) throw new RuntimeException("Booking is already cancelled");
        if (booking.getStatus() == 4) throw new RuntimeException("Cannot cancel a rescheduled booking");

        // Validasi jika Paid
        if (booking.getStatus() == 2) { // 2 = Paid
            throw new RuntimeException("Cannot cancel a Paid booking without refund policy");
        }

        // Validasi Flight
        Flight flight = booking.getFlight();
        Integer flightStatus = flight.getStatus();
        if (flightStatus == 2 || flightStatus == 3) {
            throw new RuntimeException("Cannot cancel booking: Flight is already In-Flight or Finished.");
        }

        // Release semua seat
        ClassFlight classFlight = booking.getClassFlight();
        List<Seat> seatsToRelease = new ArrayList<>();
        for (BookingPassenger bp : booking.getBookingPassengers()) {
            List<Seat> oldSeats = seatRepository.findSeatsByPassengerAndFlight(bp.getPassenger(), flight);
            for (Seat oldSeat : oldSeats) {
                oldSeat.setPassenger(null);
                oldSeat.setIsBooked(false);
                seatsToRelease.add(oldSeat);
            }
        }
        seatRepository.saveAll(seatsToRelease);
        updateAvailableSeatCount(classFlight);

        // Soft delete booking
        booking.setStatus(3); // Cancelled
        booking.setIsDeleted(true);
        bookingRepository.save(booking);
    }





    @Override
    @Transactional
    public BookingResponse updateBooking(String bookingId, BookingUpdateRequest request) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
        
        if (booking.getStatus() == 3 || booking.getStatus() == 4) {
            throw new RuntimeException("Cannot update a Cancelled or Rescheduled booking");
        }

        Flight flight = booking.getFlight();

        if (flight.getStatus() == 2 || flight.getStatus() == 3 || flight.getStatus() == 4) { 
        throw new RuntimeException("Cannot update booking for a flight that is In Flight, Finished, or Cancelled");
        }

        ClassFlight newClassFlight = classFlightRepository.findById(request.getClassFlightId())
                .orElseThrow(() -> new RuntimeException("New Class Flight not found"));

        if (!newClassFlight.getFlight().getId().equals(flight.getId())) {
            throw new RuntimeException("New class does not belong to this flight");
        }

        List<PassengerBookingRequest> newPassengerRequests = request.getPassengers();
        int newPassengerCount = newPassengerRequests.size();
        if (newPassengerCount > newClassFlight.getAvailableSeats()) {
            throw new RuntimeException("Not enough available seats in selected class");
        }


        // Cek duplikat di request baru
        long distinctPassengers = newPassengerRequests.stream().map(PassengerBookingRequest::getPassengerId).distinct().count();
        if (distinctPassengers < newPassengerCount) {
            throw new RuntimeException("Duplicate passengers in update request");
        }
        long distinctSeats = newPassengerRequests.stream().map(PassengerBookingRequest::getSeatCode).distinct().count();
        if (distinctSeats < newPassengerCount) {
            throw new RuntimeException("Duplicate seats in update request");
        }


        // release kursi yg lama
        ClassFlight oldClassFlight = booking.getClassFlight();
        List<BookingPassenger> oldPassengerLinks = new ArrayList<>(booking.getBookingPassengers());
        
        // Hapus relasi join table dulu
        booking.getBookingPassengers().clear();
        bookingPassengerRepository.deleteAll(oldPassengerLinks);
        bookingPassengerRepository.flush(); // mastiin perubahan join table dieksekusi

        List<Seat> seatsToRelease = new ArrayList<>();
        for (BookingPassenger bp : oldPassengerLinks) {
            
            List<Seat> oldSeats = seatRepository.findSeatsByPassengerAndFlight(bp.getPassenger(), flight);
            
            // loop semua kursi yang ditemukan
            for (Seat oldSeat : oldSeats) { 
                oldSeat.setPassenger(null);
                oldSeat.setIsBooked(false);
                seatsToRelease.add(oldSeat);
            }
        }
        seatRepository.saveAll(seatsToRelease); // save semua kursi yg direlease

        // VALIDASI & PESAN KURSI BARU
        List<Seat> seatsToBook = new ArrayList<>();
        List<BookingPassenger> newPassengerLinks = new ArrayList<>();

        for (PassengerBookingRequest pr : newPassengerRequests) {
            Passenger passenger = passengerRepository.findById(pr.getPassengerId())
                    .orElseThrow(() -> new RuntimeException("Passenger not found: " + pr.getPassengerId()));

            Seat newSeat = seatRepository.findBySeatCodeAndClassFlight(pr.getSeatCode(), newClassFlight)
                    .orElseThrow(() -> new RuntimeException("Seat " + pr.getSeatCode() + " not found in selected class"));

            if (newSeat.getIsBooked()) {
                throw new RuntimeException("Seat " + newSeat.getSeatCode() + " is already booked by someone else.");
            }
            if (!newSeat.getClassFlight().getId().equals(newClassFlight.getId())) {
                throw new RuntimeException("Seat " + newSeat.getSeatCode() + " does not belong to selected class " + newClassFlight.getClassType());
            }

            newSeat.setPassenger(passenger);
            newSeat.setIsBooked(true);
            seatsToBook.add(newSeat);

            newPassengerLinks.add(BookingPassenger.builder()
                    .booking(booking)
                    .passenger(passenger)
                    .build());
        }

        // UPDATE DATA BOOKING
        BigDecimal newTotalPrice = newClassFlight.getPrice().multiply(BigDecimal.valueOf(newPassengerCount));
        
        booking.setContactEmail(request.getContactEmail());
        booking.setContactPhone(request.getContactPhone());
        booking.setClassFlight(newClassFlight);
        booking.setPassengerCount(newPassengerCount);
        booking.setTotalPrice(newTotalPrice);
        booking.getBookingPassengers().addAll(newPassengerLinks); 

        seatRepository.saveAll(seatsToBook); // Simpan semua kursi yg dipesen
        Booking updatedBooking = bookingRepository.save(booking); // Simpan booking yg terupdate

        // update avail seats
        updateAvailableSeatCount(oldClassFlight);
        if (!oldClassFlight.getId().equals(newClassFlight.getId())) {
            updateAvailableSeatCount(newClassFlight);
        }

        //UPDATE BILL AMOUNT 
        try {
            if (updatedBooking.getStatus() == 1) { // 1 = Unpaid
                
                billService.updateBillAmount(
                    ServiceName.FLIGHT,     
                    updatedBooking.getId(),   
                    newTotalPrice.longValue() 
                );
            }
        } catch (Exception e) {
            System.err.println("Failed to update Bill amount: " + e.getMessage());
        }

        return mapToBookingResponse(updatedBooking);
    }

    private void updateAvailableSeatCount(ClassFlight classFlight) {
        long remainingSeats = seatRepository.countByClassFlight_IdAndIsBookedFalse(classFlight.getId());
        classFlight.setAvailableSeats((int) remainingSeats);
        classFlightRepository.save(classFlight);
    }



    @Override
    public BookingStatsResponse getBookingStats(Integer month, Integer year) {
        LocalDate now = LocalDate.now();
        int currentMonth = (month == null) ? now.getMonthValue() : month;
        int currentYear = (year == null) ? now.getYear() : year;
        String periodName = Month.of(currentMonth).name() + " " + currentYear;

        // Ambil booking dari DB langsung dengan filter status Paid/Unpaid
        List<Integer> validStatuses = List.of(1, 2); // 1=Unpaid, 2=Paid
        List<Booking> filteredBookings = bookingRepository
                .findByMonthYearAndStatusIn(currentMonth, currentYear, validStatuses);

        int totalBookings = filteredBookings.size();
        BigDecimal totalRevenue = filteredBookings.stream()
                .map(Booking::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Kelompokkan per flight
        Map<String, List<Booking>> bookingsByFlight = filteredBookings.stream()
                .collect(Collectors.groupingBy(b -> b.getFlight().getId()));

        List<FlightRevenueChartItem> chartData = new ArrayList<>();
        Flight topFlight = null;
        long maxBookings = 0;

        for (Map.Entry<String, List<Booking>> entry : bookingsByFlight.entrySet()) {
            List<Booking> flightBookings = entry.getValue();
            Booking sampleBooking = flightBookings.get(0);
            Flight flight = sampleBooking.getFlight();

            int bookingCount = flightBookings.size();
            BigDecimal revenueForFlight = flightBookings.stream()
                    .map(Booking::getTotalPrice)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            // Simpan chart data lengkap sesuai PBI
            chartData.add(new FlightRevenueChartItem(
                    flight.getId(),
                    revenueForFlight,
                    flight.getAirline().getName(),
                    flight.getOriginAirportCode(),
                    flight.getDestinationAirportCode(),
                    bookingCount
            ));

            // Tentukan top performer
            if (bookingCount > maxBookings) {
                maxBookings = bookingCount;
                topFlight = flight;
            }
        }

        String topPerformer = (topFlight == null) ? "N/A" :
                String.format("%s (%d bookings)", topFlight.getId(), maxBookings);

        return BookingStatsResponse.builder()
                .period(periodName)
                .totalBookings(totalBookings)
                .totalRevenue(totalRevenue)
                .topPerformingFlight(topPerformer)
                .revenueChartData(chartData)
                .build();
    }




    


    private String generateBookingId(Flight flight) {
        String prefix = String.format("%s-%s-%s-", 
            flight.getId(),
            flight.getOriginAirportCode(),
            flight.getDestinationAirportCode()
        );
        
        long count = bookingRepository.countByIdStartingWith(prefix); 
        
        return String.format("%s%03d", prefix, count + 1); 
    }
    
    private BookingResponse mapToBookingResponse(Booking booking) {
        Flight flight = booking.getFlight();
        
        List<BookingResponse.PassengerDTO> passengers = booking.getBookingPassengers().stream()
                .map(bp -> {
                    
                    Passenger p = bp.getPassenger(); 
                    
                    // cari SeatCode yg benar
                    // cari di list kursi milik penumpang (p.getSeatsList()),
                    // kursi mana yg flight-nya sama dengan flight di booking ini.
                    String seatCode = p.getSeatsList().stream()
                            .filter(seat -> seat.getClassFlight() != null && 
                                        seat.getClassFlight().getFlight() != null &&
                                        seat.getClassFlight().getFlight().getId().equals(flight.getId()))
                            .findFirst() // Ambil kursi pertama
                            .map(Seat::getSeatCode) // Ambil kodenya
                            .orElse("-"); // Default kl tidak ketemu

                    return BookingResponse.PassengerDTO.builder()
                            .id(p.getId())
                            .fullName(p.getFullName())
                            .birthDate(p.getBirthDate())
                            .gender(getGenderString(p.getGender()))
                            .idPassport(p.getIdPassport())
                            .seatCode(seatCode) 
                            .build();
                })
                .collect(Collectors.toList());
        
        return BookingResponse.builder()
                .id(booking.getId())
                .flightId(flight.getId())
                .flightNumber(flight.getId())
                .originAirportCode(flight.getOriginAirportCode())
                .destinationAirportCode(flight.getDestinationAirportCode())
                .classType(booking.getClassFlight().getClassType())

                .contactEmail(booking.getContactEmail())
                .contactPhone(booking.getContactPhone())
                .passengerCount(booking.getPassengerCount())

                .status(getStatusString(booking.getStatus()))
                .totalPrice(booking.getTotalPrice())
                .departureTime(flight.getDepartureTime())
                .createdAt(booking.getCreatedAt())
                .updatedAt(booking.getUpdatedAt())
                .passengers(passengers)

                .airlineName(flight.getAirline().getName())
                .aircraftType(flight.getAirplane().getModel()) 
                .arrivalTime(flight.getArrivalTime())
                .terminal(flight.getTerminal())
                .gate(flight.getGate())
                .baggageAllowance(flight.getBaggageAllowance())
                .flightStatus(getFlightStatusString(flight.getStatus())) 

                .build();
    }
    
    private String getStatusString(Integer status) {
        switch (status) {
            case 1: return "Unpaid";
            case 2: return "Paid";
            case 3: return "Cancelled";
            case 4: return "Rescheduled";
            default: return "Unknown";
        }
    }
    
    private String getGenderString(Integer gender) {
        switch (gender) {
            case 1: return "Male";
            case 2: return "Female";
            case 3: return "Other";
            default: return "Unknown";
        }
    }

    private String getFlightStatusString(Integer status) {
        switch (status) {
            case 1: return "Scheduled";
            case 2: return "In Flight";
            case 3: return "Finished";
            case 4: return "Cancelled";
            default: return "Unknown";
        }
    }


    @Override
    public void updateStatusToPaid(String bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
        
        if (booking.getStatus() == 1) { // 1 = Unpaid
            booking.setStatus(2); // 2 = Paid
            bookingRepository.save(booking);
            System.out.println("LOG: Booking " + bookingId + " status updated to PAID.");
        } else {
            System.out.println("LOG: Booking " + bookingId + " status is already " + getStatusString(booking.getStatus()) + ". No update needed.");
        }
    }
}