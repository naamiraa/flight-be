package apap.ti._5.flight_2306165931_be.restservice.flight; 

import apap.ti._5.flight_2306165931_be.model.*; 
import apap.ti._5.flight_2306165931_be.repository.AirlineRepository;
import apap.ti._5.flight_2306165931_be.repository.AirplaneRepository;
import apap.ti._5.flight_2306165931_be.repository.FlightRepository;
import apap.ti._5.flight_2306165931_be.repository.SeatRepository;
import apap.ti._5.flight_2306165931_be.restdto.request.Flight.FlightCreateRequest;
import apap.ti._5.flight_2306165931_be.restdto.request.Flight.FlightUpdateRequest;
import apap.ti._5.flight_2306165931_be.restdto.request.ClassFlight.ClassFlightRequest;
import apap.ti._5.flight_2306165931_be.restdto.request.ClassFlight.ClassFlightUpdateRequest;
import apap.ti._5.flight_2306165931_be.restdto.response.AirportResponse;
import apap.ti._5.flight_2306165931_be.restdto.response.BookingSummaryDTO;
import apap.ti._5.flight_2306165931_be.restdto.response.ClassFlightResponseDTO;
import apap.ti._5.flight_2306165931_be.restdto.response.FlightDetailResponse;
import apap.ti._5.flight_2306165931_be.restdto.response.FlightReminderResponseDTO;
import apap.ti._5.flight_2306165931_be.restdto.response.FlightResponse;
import apap.ti._5.flight_2306165931_be.restdto.response.PassengerResponseDTO;
import apap.ti._5.flight_2306165931_be.restservice.airport.AirportRestService;
import lombok.RequiredArgsConstructor;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import org.springframework.security.core.Authentication;

import java.util.stream.Collectors;


import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service 
@RequiredArgsConstructor
public class FlightRestServiceImpl implements FlightRestService { 

    private final FlightRepository flightRepository;
    private final AirportRestService airportService;
    private final AirlineRepository airlineRepository;
    private final AirplaneRepository airplaneRepository;
    private final SeatRepository seatRepository;


    @Override
    public List<FlightResponse> getAllFlights(
            String origin,
            String destination,
            LocalDateTime departureTime_gte,
            String airlineId,
            Integer status,
            Boolean isDeleted, 
            String search) {

        List<Flight> allFlights = flightRepository.findAll();

        final String searchTerm = (search != null && !search.trim().isEmpty()) ? search.trim().toLowerCase() : null;

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean canViewDeleted = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("Superadmin") || a.getAuthority().equals("FlightAirline"));


        List<Flight> filteredFlights = allFlights.stream()
            .filter(f -> origin == null || origin.trim().isEmpty() ||
                         (f.getOriginAirportCode() != null && f.getOriginAirportCode().equals(origin)))

            .filter(f -> destination == null || destination.trim().isEmpty() ||
                         (f.getDestinationAirportCode() != null && f.getDestinationAirportCode().equals(destination)))

            .filter(f -> departureTime_gte == null || 
                         (f.getDepartureTime() != null && !f.getDepartureTime().isBefore(departureTime_gte)))

            .filter(f -> airlineId == null || airlineId.trim().isEmpty() ||
                         (f.getAirline() != null && f.getAirline().getId().equals(airlineId)))

            .filter(f -> status == null || (f.getStatus() != null && f.getStatus().equals(status)))


            .filter(f -> {
                if (!canViewDeleted) {
                    return Boolean.FALSE.equals(f.getIsDeleted());
                }

                if (isDeleted != null) {
                    return f.getIsDeleted().equals(isDeleted);
                }

                return Boolean.FALSE.equals(f.getIsDeleted());
            })

            .filter(f -> searchTerm == null ||
                         (f.getId() != null && f.getId().toLowerCase().contains(searchTerm)) ||
                         (f.getAirline() != null && f.getAirline().getName() != null && f.getAirline().getName().toLowerCase().contains(searchTerm)) )
            
            // ORDER BY DEPARTURE TIME ASC
            .sorted(Comparator.comparing(Flight::getDepartureTime, Comparator.nullsLast(Comparator.naturalOrder()))) 
            .collect(Collectors.toList());


        filteredFlights.forEach(this::updateFlightStatusIfNeeded);

        return filteredFlights.stream()
                .map(this::mapToFlightResponse)
                .collect(Collectors.toList());
    }


    @Override
    public FlightResponse getFlightById(String id) {
        Flight flight = flightRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Flight not found"));

        updateFlightStatusIfNeeded(flight);

        return mapToFlightResponse(flight);
    }



    @Override
    public FlightResponse createFlight(FlightCreateRequest request) {
        // Validations
        validateFlightRequest(request);

        // Get airline and airplane
        Airline airline = airlineRepository.findById(request.getAirlineId())
                .orElseThrow(() -> new RuntimeException("Airline not found"));

        if (airline.getIsDeleted()) {
            throw new RuntimeException("Airline is inactive");
        }

        Airplane airplane = airplaneRepository.findById(request.getAirplaneId())
                .orElseThrow(() -> new RuntimeException("Airplane not found"));

        if (airplane.getIsDeleted()) {
            throw new RuntimeException("Selected airplane is inactive");
        }

        // Check airplane availability
        if (isAirplaneOverlapping(request.getAirplaneId(), request.getDepartureTime(), request.getArrivalTime())) {
            throw new RuntimeException("Airplane is already scheduled for another flight during this time");
        }

        // Generate flight ID
        String flightId = generateFlightId(request.getAirplaneId());

        // Calculate total capacity
        int totalCapacity = request.getClasses().stream()
                .mapToInt(ClassFlightRequest::getSeatCapacity)
                .sum();

        if (totalCapacity > airplane.getSeatCapacity()) {
            throw new RuntimeException("Total seat capacity (" + totalCapacity + ") exceeds airplane limit (" + airplane.getSeatCapacity() + ")");
        }

        // Create flight entity
        Flight flight = Flight.builder()
                .id(flightId)
                .airline(airline)
                .airplane(airplane)
                .originAirportCode(request.getOriginAirportCode())
                .destinationAirportCode(request.getDestinationAirportCode())
                .departureTime(request.getDepartureTime())
                .arrivalTime(request.getArrivalTime())
                .terminal(request.getTerminal())
                .gate(request.getGate())
                .baggageAllowance(request.getBaggageAllowance())
                .facilities(request.getFacilities())
                .status(1) // Scheduled
                .isDeleted(false)
                .build();

        // Create class flights and seats
        List<ClassFlight> classFlights = new ArrayList<>(); 
        for (ClassFlightRequest classReq : request.getClasses()) {
            ClassFlight classFlight = ClassFlight.builder()
                    .flight(flight)
                    .classType(classReq.getClassType())
                    .seatCapacity(classReq.getSeatCapacity())
                    .availableSeats(classReq.getSeatCapacity())
                    .price(classReq.getPrice())
                    .build();

            // Generate seats
            List<Seat> seats = generateSeats(classFlight, flightId, classReq.getClassType(), classReq.getSeatCapacity());
            classFlight.setClassSeats(seats);

            classFlights.add(classFlight);
        }

        flight.setClasses(classFlights);

        // Save flight
        Flight savedFlight = flightRepository.save(flight);

        return mapToFlightResponse(savedFlight);
    }



    
    @Override
    public FlightResponse updateFlight(String flightId, FlightUpdateRequest request) {
        // Ambil flight yang ada
        Flight flight = flightRepository.findById(flightId)
                .orElseThrow(() -> new RuntimeException("Flight not found"));
        
        if (flight.getIsDeleted()) {
            throw new RuntimeException("Cannot update a deleted flight");
        }


        Integer status = flight.getStatus();
        if (status == 3 || status == 5) {
            throw new RuntimeException("Cannot update a flight that is already Finished or Cancelled.");
        }

        if (status != 1 && status != 4) {
            throw new RuntimeException("Only flights with status Scheduled or Delayed can be updated");
        }


        // Simpan jadwal lama
        LocalDateTime oldDeparture = flight.getDepartureTime();
        LocalDateTime oldArrival = flight.getArrivalTime();

        // Validasi jadwal
        if (!request.getDepartureTime().isBefore(request.getArrivalTime())) {
            throw new RuntimeException("Departure time must be before arrival time");
        }
        if (request.getDepartureTime().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Departure time cannot be in the past");
        }

        // Cek overlapping airplane
        if (isAirplaneOverlapping(flight.getAirplane().getId(), request.getDepartureTime(), request.getArrivalTime(), flightId)) {
            throw new RuntimeException("Airplane is already scheduled for another flight during this time");
        }

        // Update flight attributes 
        flight.setDepartureTime(request.getDepartureTime());
        flight.setArrivalTime(request.getArrivalTime());
        flight.setTerminal(request.getTerminal());
        flight.setGate(request.getGate());
        flight.setBaggageAllowance(request.getBaggageAllowance());
        flight.setFacilities(request.getFacilities());

        // Update classes
        updateClassFlights(flight, request.getClasses());

        // Update status
        LocalDateTime now = LocalDateTime.now();

        // Scheduled -> Delayed jika departure baru lebih lambat
        if (flight.getStatus() == 1 && request.getDepartureTime().isAfter(oldDeparture)) {
            flight.setStatus(4); // Delayed
        }

        // Scheduled/Delayed -> In Flight jika sekarang di antara departure dan arrival
        if (now.isAfter(flight.getDepartureTime()) && now.isBefore(flight.getArrivalTime())) {
            flight.setStatus(2); // In Flight
        }

        // In Flight -> Finished jika sekarang sudah lewat arrival
        if (now.isAfter(flight.getArrivalTime())) {
            flight.setStatus(3); // Finished
        }

        Flight savedFlight = flightRepository.save(flight);
        return mapToFlightResponse(savedFlight);
    }



    @Override
    public FlightDetailResponse getFlightDetail(String id) {
        Flight flight = flightRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Flight not found"));

        if (flight.getIsDeleted()) {
            throw new RuntimeException("This flight has been deleted and cannot be viewed");
        }

        updateFlightStatusIfNeeded(flight);
        return mapToFlightDetailResponse(flight);
    }


    
    @Override
    public void cancelFlight(String flightId) {
        Flight flight = flightRepository.findById(flightId)
                .orElseThrow(() -> new RuntimeException("Flight not found"));
        
        // Validate flight status
        if (flight.getStatus() == 2) { // In Flight
            throw new RuntimeException("Cannot cancel a flight that is currently in progress");
        }
        
        if (flight.getStatus() == 3) { // Finished
            throw new RuntimeException("Cannot cancel a flight that has already finished");
        }
        
        if (flight.getIsDeleted()) {
            throw new RuntimeException("Flight is already cancelled");
        }
        
        // Check for active bookings (Paid or Rescheduled)
        long activeBookingsCount = flight.getBookings().stream()
                .filter(b -> b.getStatus() == 2 || b.getStatus() == 4) // Paid or Rescheduled
                .filter(b -> !b.getIsDeleted())
                .count();
        
        if (activeBookingsCount > 0) {
            throw new RuntimeException("Cannot cancel flight with " + activeBookingsCount + " active booking(s). Please handle bookings first.");
        }
        
        // Cancel unpaid bookings automatically
        flight.getBookings().stream()
                .filter(b -> b.getStatus() == 1) // Unpaid
                .filter(b -> !b.getIsDeleted())
                .forEach(booking -> {
                    booking.setStatus(3); // Cancelled
                    // booking.setIsDeleted(true);
                });
                
        
        // releaseAllSeatsForFlight(flight);

        // Update flight status to Cancelled and soft delete
        flight.setStatus(5); // Cancelled
        flight.setIsDeleted(true);
        
        flightRepository.save(flight);
    }




    @Override
    public List<FlightReminderResponseDTO> getFlightReminders(Integer interval, String userRole, String userId) {
        int hours;
    
        if (interval == null || interval <= 0) {
            hours = 3; // Default
        } else if (interval == 999) {
            hours = 2 * 365 * 24; // Contoh: Set ke 2 tahun (sebagai "semua yang akan datang")
        } else {
            hours = interval;
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime endTime = now.plusHours(hours);

        // Ambil Flight (Scheduled=1 atau Delayed=4)
        List<Flight> upcomingFlights = flightRepository.findUpcomingFlights(now, endTime);

        List<FlightReminderResponseDTO> reminders = new ArrayList<>();

        for (Flight flight : upcomingFlights) {
            // Hitung Statistik Booking (Paid/Unpaid)
            long paidCount = 0;
            long unpaidCount = 0;
            boolean isCustomerBookedAndPaid = false;

            if (flight.getBookings() != null) {
                for (Booking booking : flight.getBookings()) {
                    if (booking.getIsDeleted()) continue;

                    if (booking.getStatus() == 2) { // PAID
                        paidCount++;
                        
                        if ("Customer".equals(userRole)) {
                            if (booking.getUserId() != null && booking.getUserId().equals(userId)) {
                                isCustomerBookedAndPaid = true;
                            }
                        }
                    } else if (booking.getStatus() == 1) { // UNPAID
                        unpaidCount++;
                    }
                }
            }


            if ("Customer".equals(userRole) && !isCustomerBookedAndPaid) {
                continue; 
            }

            // Hitung Sisa Waktu (Remaining Time)
            long minutesBetween = java.time.Duration.between(now, flight.getDepartureTime()).toMinutes();
            long hrs = minutesBetween / 60;
            long mins = minutesBetween % 60;
            String remainingTimeStr = String.format("%d hours %d mins", hrs, mins);

            reminders.add(FlightReminderResponseDTO.builder()
                    .flightNumber(flight.getId())
                    .airline(flight.getAirline().getName())
                    .origin(flight.getOriginAirportCode())
                    .destination(flight.getDestinationAirportCode())
                    .departureTime(flight.getDepartureTime())
                    .remainingTime(remainingTimeStr)
                    .status(getStatusString(flight.getStatus())) 
                    .totalPaidBookings(paidCount)
                    .totalUnpaidBookings(unpaidCount)
                    .build());
        }

        return reminders;
    }






    private FlightDetailResponse mapToFlightDetailResponse(Flight flight) {
        // Get airport details
        AirportResponse origin = airportService.getAirportByCode(flight.getOriginAirportCode());
        AirportResponse destination = airportService.getAirportByCode(flight.getDestinationAirportCode());
        
        // Calculate duration
        Duration duration = Duration.between(flight.getDepartureTime(), flight.getArrivalTime());
        long hours = duration.toHours();
        long minutes = duration.toMinutes() % 60;
        String durationStr = String.format("%dh %dm", hours, minutes);
        
        // Map status
        String statusStr = getStatusString(flight.getStatus());

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String role = auth.getAuthorities().iterator().next().getAuthority();
        boolean isAdmin = role.equals("Superadmin") || role.equals("FlightAirline");
        
        // Map classes with seats
        List<FlightDetailResponse.ClassFlightDetailDTO> classes = flight.getClasses().stream()
                .map(cf -> {
                    int bookedSeats = cf.getSeatCapacity() - cf.getAvailableSeats();
                    double occupancyRate = (bookedSeats / (double) cf.getSeatCapacity()) * 100;
                    
                    // Map seats
                    List<FlightDetailResponse.SeatDTO> seats = cf.getClassSeats().stream()
                            .map(seat -> FlightDetailResponse.SeatDTO.builder()
                                    .id(seat.getId())
                                    .seatCode(seat.getSeatCode())
                                    .isBooked(seat.getIsBooked())
                                    .passengerName(
                                        isAdmin && seat.getPassenger() != null 
                                                ? seat.getPassenger().getFullName()
                                                : null
                                )
                                    .build())
                            .collect(Collectors.toList());

                    
                    
                    return FlightDetailResponse.ClassFlightDetailDTO.builder()
                            .id(cf.getId())
                            .classType(cf.getClassType())
                            .seatCapacity(cf.getSeatCapacity())
                            .availableSeats(cf.getAvailableSeats())
                            .bookedSeats(bookedSeats)
                            .occupancyRate(occupancyRate)
                            .price(cf.getPrice())
                            .seats(seats)
                            .build();
                })
                .collect(Collectors.toList());

            List<BookingSummaryDTO> bookings = flight.getBookings() != null
                    ? flight.getBookings().stream()
                        .map(this::mapToBookingDTO) 
                        .collect(Collectors.toList())
                    : null; 


        
        return FlightDetailResponse.builder()
                .id(flight.getId())
                .airlineId(flight.getAirline().getId())
                .airlineName(flight.getAirline().getName())
                .airplaneId(flight.getAirplane().getId())
                .airplaneModel(flight.getAirplane().getModel())
                .airplaneSeatCapacity(flight.getAirplane().getSeatCapacity())
                .airplaneManufactureYear(flight.getAirplane().getManufactureYear())
                .originAirportCode(flight.getOriginAirportCode())
                .originAirportName(origin.getName())
                .originCity(origin.getCity())
                .originCountry(origin.getCountryName())
                .destinationAirportCode(flight.getDestinationAirportCode())
                .destinationAirportName(destination.getName())
                .destinationCity(destination.getCity())
                .destinationCountry(destination.getCountryName())
                .departureTime(flight.getDepartureTime())
                .arrivalTime(flight.getArrivalTime())
                .duration(durationStr)
                .terminal(flight.getTerminal())
                .gate(flight.getGate())
                .baggageAllowance(flight.getBaggageAllowance())
                .facilities(flight.getFacilities())
                .status(statusStr)
                .isDeleted(flight.getIsDeleted())
                .createdAt(flight.getCreatedAt())
                .updatedAt(flight.getUpdatedAt())
                .classes(classes)
                .bookings(bookings)
                .build();
    }


    private BookingSummaryDTO mapToBookingDTO(Booking booking) {
        List<PassengerResponseDTO> passengerDTOs = booking.getBookingPassengers() != null 
            ? booking.getBookingPassengers().stream()
                .map(bp -> {
                            Passenger p = bp.getPassenger(); 

                            String seatCode = p.getSeatsList().stream()
                                .filter(seat -> seat.getClassFlight().getId().equals(booking.getClassFlight().getId()))
                                .findFirst()
                                .map(seat -> seat.getSeatCode())
                                .orElse(null);

                            return PassengerResponseDTO.builder()
                                .id(p.getId())
                                .fullName(p.getFullName())
                                .birthDate(p.getBirthDate())
                                
                                .gender(getGenderString(p.getGender())) 
                                
                                .idPassport(p.getIdPassport())
                                .seatCode(seatCode)
                                .build();
                        })
                .collect(Collectors.toList())
            : new ArrayList<>();

        return BookingSummaryDTO.builder()
            .id(booking.getId())
            .classType(booking.getClassFlight().getClassType())
            .contactEmail(booking.getContactEmail())
            
            .status(getBookingStatusString(booking.getStatus())) 
            
            .passengerCount(booking.getBookingPassengers() != null ? booking.getBookingPassengers().size() : 0)
            .passengers(passengerDTOs)
            .build();
    }


    private void validateFlightRequest(FlightCreateRequest request) {
        // Validate departure < arrival
        if (!request.getDepartureTime().isBefore(request.getArrivalTime())) {
            throw new RuntimeException("Departure time must be before arrival time");
        }
        
        // Validate origin != destination
        if (request.getOriginAirportCode().equals(request.getDestinationAirportCode())) {
            throw new RuntimeException("Origin and destination airports must be different");
        }
        
        // Validate at least one class
        if (request.getClasses().isEmpty()) {
            throw new RuntimeException("At least one class configuration is required");
        }
    }
    
    private boolean isAirplaneOverlapping(String airplaneId, LocalDateTime departureTime, LocalDateTime arrivalTime) {
        List<Flight> existingFlights = flightRepository.findAll().stream()
                .filter(f -> f.getAirplane().getId().equals(airplaneId))
                .filter(f -> !f.getIsDeleted())
                .filter(f -> f.getStatus() == 1 || f.getStatus() == 2) // Scheduled or In Flight
                .collect(Collectors.toList());
        
        for (Flight flight : existingFlights) {
            // Check if times overlap
            if (!(arrivalTime.isBefore(flight.getDepartureTime()) || departureTime.isAfter(flight.getArrivalTime()))) {
                return true;
            }
        }
        
        return false;
    }
    
    private String generateFlightId(String airplaneId) {
        // Get last flight number for this airplane
        List<Flight> flights = flightRepository.findAll().stream()
                .filter(f -> f.getId().startsWith(airplaneId))
                .collect(Collectors.toList());
        
        int nextNumber = flights.size() + 1;
        return String.format("%s-%03d", airplaneId, nextNumber);
    }
    
    private List<Seat> generateSeats(ClassFlight classFlight, String flightId, String classType, int capacity) {
        List<Seat> seats = new ArrayList<>();
        String classPrefix = getClassPrefix(classType);
        
        for (int i = 1; i <= capacity; i++) {
            String seatCode = String.format("%s-%s%03d", flightId, classPrefix, i);
            Seat seat = Seat.builder()
                    .classFlight(classFlight)
                    .seatCode(seatCode)
                    .passenger(null)
                    .isBooked(false)
                    .build();
            seats.add(seat);
        }
        
        return seats;
    }
    
    private String getClassPrefix(String classType) {
        switch (classType.toUpperCase()) {
            case "ECONOMY":
                return "EC";
            case "BUSINESS":
                return "BU";
            case "FIRST":
                return "FI";
            default:
                return "XX";
        }
    }





    private Flight updateFlightStatusIfNeeded(Flight flight) {
        LocalDateTime now = LocalDateTime.now();
        boolean updated = false;

        if (flight.getStatus() == 4 || flight.getStatus() == 5) {
            return flight;
        }

        if (now.isBefore(flight.getDepartureTime())) {
            if (flight.getStatus() != 1) {
                flight.setStatus(1); // Scheduled
                updated = true;
            }
        } else if (!now.isBefore(flight.getDepartureTime()) && now.isBefore(flight.getArrivalTime())) {
            if (flight.getStatus() != 2) {
                flight.setStatus(2); // In Flight
                updated = true;
            }
        } else if (now.isAfter(flight.getArrivalTime())) {
            if (flight.getStatus() != 3) {
                flight.setStatus(3); // Finished
                updated = true;
                releaseAllSeatsForFlight(flight);
            }
        }

        if (updated) {
            flightRepository.save(flight);
        }
        return flight;
    }


   // release pas cancelled atau finished
    private void releaseAllSeatsForFlight(Flight flight) {
        if (flight.getClasses() == null) return;

        List<Seat> seatsToRelease = new ArrayList<>();

        // Iterasi tiap ClassFlight
        for (ClassFlight classFlight : flight.getClasses()) {
            if (classFlight.getClassSeats() == null) continue;

            // Iterasi tiap kursi di class tersebut
            for (Seat seat : classFlight.getClassSeats()) {
                // Jika kursi sedang ditempati penumpang
                if (seat.getPassenger() != null) {
                    seat.setPassenger(null);
                    seat.setIsBooked(false); // Set kursi jadi tersedia
                    seatsToRelease.add(seat);
                }
            }
        }

        if (!seatsToRelease.isEmpty()) {
            seatRepository.saveAll(seatsToRelease);
        }
    }




    
    private FlightResponse mapToFlightResponse(Flight flight) {
        // Get airport details
        AirportResponse origin = airportService.getAirportByCode(flight.getOriginAirportCode());
        AirportResponse destination = airportService.getAirportByCode(flight.getDestinationAirportCode());
        
        // Calculate duration
        Duration duration = Duration.between(flight.getDepartureTime(), flight.getArrivalTime());
        long hours = duration.toHours();
        long minutes = duration.toMinutes() % 60;
        String durationStr = String.format("%dh %dm", hours, minutes);
        
        // Map status
        String statusStr = getStatusString(flight.getStatus());
        
        // Map classes
        List<ClassFlightResponseDTO> classes = flight.getClasses().stream()
                .map(cf -> ClassFlightResponseDTO.builder()
                        .id(cf.getId())
                        .classType(cf.getClassType())
                        .seatCapacity(cf.getSeatCapacity())
                        .availableSeats(cf.getAvailableSeats())
                        .price(cf.getPrice())
                        .build())
                .collect(Collectors.toList());
        
        return FlightResponse.builder()
                .id(flight.getId())
                .airlineId(flight.getAirline().getId())
                .airlineName(flight.getAirline().getName())
                .airplaneId(flight.getAirplane().getId())
                .airplaneModel(flight.getAirplane().getModel())
                .airplaneSeatCapacity(flight.getAirplane().getSeatCapacity())
                .originAirportCode(flight.getOriginAirportCode())
                .originAirportName(origin.getName())
                .originCity(origin.getCity())
                .originCountry(origin.getCountryName())
                .destinationAirportCode(flight.getDestinationAirportCode())
                .destinationAirportName(destination.getName())
                .destinationCity(destination.getCity())
                .destinationCountry(destination.getCountryName())
                .departureTime(flight.getDepartureTime())
                .arrivalTime(flight.getArrivalTime())
                .duration(durationStr)
                .terminal(flight.getTerminal())
                .gate(flight.getGate())
                .baggageAllowance(flight.getBaggageAllowance())
                .facilities(flight.getFacilities())
                .status(statusStr)
                .isDeleted(flight.getIsDeleted())
                .createdAt(flight.getCreatedAt())
                .updatedAt(flight.getUpdatedAt())
                .classes(classes)
                .build();
    }
    
    private String getStatusString(Integer status) {
        switch (status) {
            case 1: return "Scheduled";
            case 2: return "In Flight";
            case 3: return "Finished";
            case 4: return "Delayed";
            case 5: return "Cancelled";
            default: return "Unknown";
        }
    }


    private String getBookingStatusString(Integer status) {
        if (status == null) return "Unknown";
        switch (status) {
            case 1: return "Unpaid";
            case 2: return "Paid";
            case 3: return "Cancelled";
            case 4: return "Rescheduled";
            default: return "Unknown (" + status + ")";
        }
    }

    private String getGenderString(Integer gender) {
        if (gender == null) return "Unknown";
        switch (gender) {
            case 1: return "Male";
            case 2: return "Female";
            default: return "Other";
        }
    }





    private boolean isAirplaneOverlapping(String airplaneId, LocalDateTime departure, LocalDateTime arrival, String currentFlightId) {
        return flightRepository.findAll().stream()
                .filter(f -> f.getAirplane().getId().equals(airplaneId))
                .filter(f -> !f.getIsDeleted())
                .filter(f -> !f.getId().equals(currentFlightId)) // skip current flight
                .anyMatch(f -> !(arrival.isBefore(f.getDepartureTime()) || departure.isAfter(f.getArrivalTime())));
    }



    private void updateClassFlights(Flight flight, List<ClassFlightUpdateRequest> classRequests) {

        List<ClassFlight> existingClasses = flight.getClasses();

        // Remove class yang tidak ada di request update
        existingClasses.removeIf(cf ->
                classRequests.stream().noneMatch(req -> req.getClassType().equals(cf.getClassType()))
        );

        for (ClassFlightUpdateRequest req : classRequests) {

            ClassFlight cf = existingClasses.stream()
                    .filter(c -> c.getClassType().equals(req.getClassType()))
                    .findFirst()
                    .orElse(null);

            if (cf != null) {

                int bookedSeats = seatRepository.countByClassFlight_IdAndIsBookedTrue(cf.getId());

                if (req.getSeatCapacity() < bookedSeats) {
                    throw new RuntimeException("Cannot reduce seat capacity below booked seats for class " + cf.getClassType());
                }

                int oldCapacity = cf.getSeatCapacity();
                int newCapacity = req.getSeatCapacity();

                // Update price
                cf.setPrice(req.getPrice());
                cf.setSeatCapacity(newCapacity);

                // Tambah kapasitas kursi
                if (newCapacity > oldCapacity) {
                    int seatsToAdd = newCapacity - oldCapacity;
                    List<Seat> newSeats = generateSeats(cf, flight.getId(), cf.getClassType(), seatsToAdd);
                    cf.getClassSeats().addAll(newSeats);
                }

                // Kurangi kapasitas
                if (newCapacity < oldCapacity) {
                    List<Seat> removable = cf.getClassSeats().stream()
                            .filter(s -> !s.getIsBooked())
                            .sorted((a, b) -> b.getSeatCode().compareTo(a.getSeatCode()))
                            .toList();

                    int canRemove = oldCapacity - newCapacity;

                    if (removable.size() < canRemove) {
                        throw new RuntimeException("Cannot reduce seat capacity because some seats are booked");
                    }

                    for (int i = 0; i < canRemove; i++) {
                        Seat seatToRemove = removable.get(i);
                        cf.getClassSeats().remove(seatToRemove);
                        seatRepository.delete(seatToRemove);
                    }
                }

                // Update available seats
                int updatedBooked = seatRepository.countByClassFlight_IdAndIsBookedTrue(cf.getId());
                cf.setAvailableSeats(cf.getSeatCapacity() - updatedBooked);

            } else {
                // Class baru
                ClassFlight newClass = ClassFlight.builder()
                        .flight(flight)
                        .classType(req.getClassType())
                        .seatCapacity(req.getSeatCapacity())
                        .availableSeats(req.getSeatCapacity())
                        .price(req.getPrice())
                        .build();

                List<Seat> newSeats = generateSeats(newClass, flight.getId(), req.getClassType(), req.getSeatCapacity());
                newClass.setClassSeats(newSeats);

                existingClasses.add(newClass);
            }
        }

        flight.setClasses(existingClasses);
    }


}