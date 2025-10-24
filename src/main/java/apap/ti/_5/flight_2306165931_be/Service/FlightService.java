package apap.ti._5.flight_2306165931_be.Service;

import apap.ti._5.flight_2306165931_be.Repository.AirlineRepository;
import apap.ti._5.flight_2306165931_be.Repository.AirplaneRepository;
import apap.ti._5.flight_2306165931_be.Repository.FlightRepository;
import apap.ti._5.flight_2306165931_be.model.Airline;
import apap.ti._5.flight_2306165931_be.model.Airplane;
import apap.ti._5.flight_2306165931_be.model.ClassFlight;
import apap.ti._5.flight_2306165931_be.model.Flight;
import apap.ti._5.flight_2306165931_be.model.Seat;
import apap.ti._5.flight_2306165931_be.restdto.request.Flight.FlightCreateRequest;
import apap.ti._5.flight_2306165931_be.restdto.response.AirportResponse;
import apap.ti._5.flight_2306165931_be.restdto.response.FlightResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FlightService {
    
    private final FlightRepository flightRepository;
    private final AirportService airportService;
    private final AirlineRepository airlineRepository;
    private final AirplaneRepository airplaneRepository;
    

    public List<FlightResponse> getAllFlights(
        String origin,
        String destination,
        String airlineId,
        Integer status,
        Boolean isDeleted,
        String search) {

        if (isDeleted == null) isDeleted = false;
        if (search == null) search = "";

        List<Flight> flights = flightRepository.findFlightsWithFilters(
            origin, destination, airlineId, status, isDeleted, search
        );

        flights.forEach(this::updateFlightStatusIfNeeded);

        return flights.stream()
                .map(this::mapToFlightResponse)
                .collect(Collectors.toList());
    }




    public FlightResponse getFlightById(String id) {
        Flight flight = flightRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Flight not found"));

        updateFlightStatusIfNeeded(flight);

        return mapToFlightResponse(flight);
    }




    // CREATE FLIGHT
    public FlightResponse createFlight(FlightCreateRequest request) {
        // Validations
        validateFlightRequest(request);
        
        // Get airline and airplane
        Airline airline = airlineRepository.findById(request.getAirlineId())
                .orElseThrow(() -> new RuntimeException("Airline not found"));
        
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
                .mapToInt(FlightCreateRequest.ClassFlightRequest::getSeatCapacity)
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
        List<ClassFlight> classFights = new ArrayList<>();
        for (FlightCreateRequest.ClassFlightRequest classReq : request.getClasses()) {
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
            
            classFights.add(classFlight);
        }
        
        flight.setClasses(classFights);
        
        // Save flight
        Flight savedFlight = flightRepository.save(flight);
        
        return mapToFlightResponse(savedFlight);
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
            }
        }

        if (updated) {
            flightRepository.save(flight);
        }
        return flight;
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
        List<FlightResponse.ClassFlightDTO> classes = flight.getClasses().stream()
                .map(cf -> FlightResponse.ClassFlightDTO.builder()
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




    public FlightResponse updateFlight(String flightId, FlightCreateRequest request) {
        // Ambil flight yang ada
        Flight flight = flightRepository.findById(flightId)
                .orElseThrow(() -> new RuntimeException("Flight not found"));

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

        // Update flight attributes (kecuali ID, airline, airplane, origin/destination)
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

        // Scheduled → Delayed jika departure baru lebih lambat
        if (flight.getStatus() == 1 && request.getDepartureTime().isAfter(oldDeparture)) {
            flight.setStatus(4); // Delayed
        }

        // Scheduled/Delayed → In Flight jika sekarang di antara departure dan arrival
        if (now.isAfter(flight.getDepartureTime()) && now.isBefore(flight.getArrivalTime())) {
            flight.setStatus(2); // In Flight
        }

        // In Flight → Finished jika sekarang sudah lewat arrival
        if (now.isAfter(flight.getArrivalTime())) {
            flight.setStatus(3); // Finished
        }

        // Simpan
        Flight savedFlight = flightRepository.save(flight);
        return mapToFlightResponse(savedFlight);
    }


    private boolean isAirplaneOverlapping(String airplaneId, LocalDateTime departure, LocalDateTime arrival, String currentFlightId) {
        return flightRepository.findAll().stream()
                .filter(f -> f.getAirplane().getId().equals(airplaneId))
                .filter(f -> !f.getIsDeleted())
                .filter(f -> !f.getId().equals(currentFlightId)) // skip current flight
                .anyMatch(f -> !(arrival.isBefore(f.getDepartureTime()) || departure.isAfter(f.getArrivalTime())));
    }


    private void updateClassFlights(Flight flight, List<FlightCreateRequest.ClassFlightRequest> classRequests) {
        List<ClassFlight> existingClasses = flight.getClasses();

        // Remove classes yang dihapus (jika allowed)
        existingClasses.removeIf(cf -> classRequests.stream().noneMatch(req -> req.getClassType().equals(cf.getClassType())));

        for (FlightCreateRequest.ClassFlightRequest req : classRequests) {
            ClassFlight cf = existingClasses.stream()
                    .filter(c -> c.getClassType().equals(req.getClassType()))
                    .findFirst()
                    .orElse(null);

            if (cf != null) {
                // Update kapasitas dan harga
                int bookedSeats = cf.getSeatCapacity() - cf.getAvailableSeats();
                if (req.getSeatCapacity() < bookedSeats) {
                    throw new RuntimeException("Cannot reduce seats below booked seats for class " + cf.getClassType());
                }
                cf.setSeatCapacity(req.getSeatCapacity());
                cf.setAvailableSeats(req.getSeatCapacity() - bookedSeats);
                cf.setPrice(req.getPrice());
            } else {
                // Tambah class baru
                ClassFlight newClass = ClassFlight.builder()
                        .flight(flight)
                        .classType(req.getClassType())
                        .seatCapacity(req.getSeatCapacity())
                        .availableSeats(req.getSeatCapacity())
                        .price(req.getPrice())
                        .classSeats(generateSeats(null, flight.getId(), req.getClassType(), req.getSeatCapacity()))
                        .build();
                existingClasses.add(newClass);
            }
        }

        flight.setClasses(existingClasses);
    }

}