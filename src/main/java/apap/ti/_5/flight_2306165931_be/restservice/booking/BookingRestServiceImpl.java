package apap.ti._5.flight_2306165931_be.restservice.booking;

import apap.ti._5.flight_2306165931_be.repository.*;
import apap.ti._5.flight_2306165931_be.model.*;
import apap.ti._5.flight_2306165931_be.restdto.request.Booking.BookingCreateRequest;
import apap.ti._5.flight_2306165931_be.restdto.request.Booking.BookingUpdateRequest;
import apap.ti._5.flight_2306165931_be.restdto.response.BookingResponse;
import apap.ti._5.flight_2306165931_be.restdto.response.stats.BookingStatsResponse;
import apap.ti._5.flight_2306165931_be.restdto.response.stats.FlightRevenueChartItem;
import apap.ti._5.flight_2306165931_be.restdto.request.Booking.PassengerBookingRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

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
    
    @Override
    public List<BookingResponse> getAllBookings(
            String flightNumber,
            Integer status,
            String email,
            Boolean isDeleted,
            String search) {

        List<Booking> allBookings = bookingRepository.findAll();

        final Boolean effectiveIsDeleted = (isDeleted != null) ? isDeleted : null;
        final String searchTerm = (search != null && !search.trim().isEmpty()) ? search.trim().toLowerCase() : null;

        List<Booking> filteredBookings = allBookings.stream()
                // filter flightNumber
                .filter(b -> flightNumber == null || flightNumber.trim().isEmpty() ||
                        (b.getFlight() != null && b.getFlight().getId() != null &&
                                b.getFlight().getId().toLowerCase().contains(flightNumber.toLowerCase())))

                // filter status
                .filter(b -> status == null || (b.getStatus() != null && b.getStatus().equals(status)))

                // filter email
                .filter(b -> email == null || email.trim().isEmpty() ||
                        (b.getContactEmail() != null && b.getContactEmail().toLowerCase().contains(email.toLowerCase())))

                // filter isDeleted
                .filter(b -> effectiveIsDeleted == null ||
                        (b.getIsDeleted() != null && b.getIsDeleted().equals(effectiveIsDeleted)))

                // filter search
                .filter(b -> searchTerm == null ||
                        (b.getId() != null && b.getId().toLowerCase().contains(searchTerm)) ||
                        (b.getContactEmail() != null && b.getContactEmail().toLowerCase().contains(searchTerm)) ||
                        (b.getContactPhone() != null && b.getContactPhone().toLowerCase().contains(searchTerm)))

                // urutkan dari yang terbaru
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
        return mapToBookingResponse(booking);
    }
  


    @Override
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
        
        // pdate available seats
        long remainingSeats = seatRepository.countByClassFlight_IdAndIsBookedFalse(classFlight.getId());
        classFlight.setAvailableSeats((int) remainingSeats);
        classFlightRepository.save(classFlight);
        
        return mapToBookingResponse(savedBooking); 
    }


    @Override
    public void cancelBooking(String bookingId) {
        
        // validate BOOKING!!
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
        
        // Validasi Status Booking
        if (booking.getStatus() == 3) { // 3 = Cancelled
            throw new RuntimeException("Booking is already cancelled");
        }
        if (booking.getStatus() == 4) { // 4 = Rescheduled
            throw new RuntimeException("Cannot cancel a rescheduled booking");
        }

        // validasi FLIGHT
        Flight flight = booking.getFlight();
        
        // // Validasi Status Flight
        // if (flight.getStatus() == 2) { // 2 = In Flight
        //     throw new RuntimeException("Cannot cancel booking: flight is in-flight");
        // }
        // if (flight.getStatus() == 3) { // 3 = Finished
        //     throw new RuntimeException("Cannot cancel booking: flight is finished");
        // }

        // Validasi Status Flight
    Integer flightStatus = flight.getStatus();

        // Asumsi: 2=In Flight, 3=Finished, 5=Cancelled
        // (Ganti '5' jika status 'Cancelled' Anda angka lain)
    if (flightStatus == 2 || flightStatus == 3 || flightStatus == 5 || flight.getIsDeleted()) {
    throw new RuntimeException("Cannot cancel booking: Flight is already In-Flight, Finished, or Cancelled.");
    }

        // release bangku
        ClassFlight classFlight = booking.getClassFlight();
        List<Seat> seatsToRelease = new ArrayList<>();

        // Loop melalui semua penumpang di booking ini
        for (BookingPassenger bp : booking.getBookingPassengers()) {
            // Cari semua kursi yang dipegang penumpang ini DI FLIGHT INI
            // (Kita pakai List untuk menangani data korup jika ada)
            List<Seat> oldSeats = seatRepository.findSeatsByPassengerAndFlight(bp.getPassenger(), flight);
            
            for (Seat oldSeat : oldSeats) {
                oldSeat.setPassenger(null);  // Hapus relasi dari Seat ke Passenger
                oldSeat.setIsBooked(false); // flag kursi sebagai tersedia
                seatsToRelease.add(oldSeat);
            }
        }
        seatRepository.saveAll(seatsToRelease); 

        // update avail seats count
        updateAvailableSeatCount(classFlight); 

        // soft delete
        booking.setStatus(3); // 3 = Cancelled
        booking.setIsDeleted(true);
        bookingRepository.save(booking);


    }




    @Override
    public BookingResponse updateBooking(String bookingId, BookingUpdateRequest request) {
        
        // VALIDASI BOOKING & FLIGHT 
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
        
        if (booking.getStatus() == 3 || booking.getStatus() == 4) {
            throw new RuntimeException("Cannot update a Cancelled or Rescheduled booking");
        }

        // Flight flight = booking.getFlight();
        // if (flight.getStatus() == 3 || flight.getStatus() == 4) { // 3=Finished, 4=Cancelled
        //     throw new RuntimeException("Cannot update booking for a Finished or Cancelled flight");
        // }

        Flight flight = booking.getFlight();

        // Tambahkan 'flight.getStatus() == 2' (untuk In Flight)
        if (flight.getStatus() == 2 || flight.getStatus() == 3 || flight.getStatus() == 4) { 
        throw new RuntimeException("Cannot update booking for a flight that is In Flight, Finished, or Cancelled");
        }

        // VALIDASI DATA REQUEST BARU
        ClassFlight newClassFlight = classFlightRepository.findById(request.getClassFlightId())
                .orElseThrow(() -> new RuntimeException("New Class Flight not found"));

        if (!newClassFlight.getFlight().getId().equals(flight.getId())) {
            throw new RuntimeException("New class does not belong to this flight");
        }

        List<PassengerBookingRequest> newPassengerRequests = request.getPassengers();
        int newPassengerCount = newPassengerRequests.size();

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

        return mapToBookingResponse(updatedBooking);
    }

    private void updateAvailableSeatCount(ClassFlight classFlight) {
        long remainingSeats = seatRepository.countByClassFlight_IdAndIsBookedFalse(classFlight.getId());
        classFlight.setAvailableSeats((int) remainingSeats);
        classFlightRepository.save(classFlight);
    }





    @Override
    public BookingStatsResponse getBookingStats(Integer month, Integer year) {
        // tentuin Periode Waktu
        LocalDate now = LocalDate.now();
        int currentMonth = (month == null) ? now.getMonthValue() : month;
        int currentYear = (year == null) ? now.getYear() : year;
        String periodName = Month.of(currentMonth).name() + " " + currentYear;

        List<Booking> allBookings = bookingRepository.findAll();

        // Filter booking berdasarkan periode (createdAt) DAN status (Paid/Unpaid)
        List<Booking> filteredBookings = allBookings.stream()
                .filter(b -> b.getCreatedAt().getMonthValue() == currentMonth &&
                             b.getCreatedAt().getYear() == currentYear)
                .filter(b -> b.getStatus() == 1 || b.getStatus() == 2) // 1=Unpaid, 2=Paid
                .collect(Collectors.toList());

        // itung (Stat Cards)
        int totalBookings = filteredBookings.size();
        
        BigDecimal totalRevenue = filteredBookings.stream()
                .map(Booking::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Hitung Data Chart (Revenue per Flight) dan Top Performer
        // kelompokkan booking berdasarkan Flight ID
        Map<String, List<Booking>> bookingsByFlight = filteredBookings.stream()
                .collect(Collectors.groupingBy(b -> b.getFlight().getId()));

        List<FlightRevenueChartItem> chartData = new ArrayList<>();
        String topFlightId = "N/A";
        long maxBookings = 0;

        for (Map.Entry<String, List<Booking>> entry : bookingsByFlight.entrySet()) {
            String flightId = entry.getKey();
            List<Booking> flightBookings = entry.getValue();
            int bookingCount = flightBookings.size();

            // Hitung total revenue untuk flight ini
            BigDecimal revenueForFlight = flightBookings.stream()
                    .map(Booking::getTotalPrice)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            // Tambahkan ke data chart
            chartData.add(new FlightRevenueChartItem(flightId, revenueForFlight));

            // Cek apakah ini top performer (berdasarkan jumlah booking)
            if (bookingCount > maxBookings) {
                maxBookings = bookingCount;
                topFlightId = flightId;
            }
        }

        String topPerformer = (maxBookings == 0) ? "N/A" : 
                String.format("%d bookings - %s", maxBookings, topFlightId);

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
}