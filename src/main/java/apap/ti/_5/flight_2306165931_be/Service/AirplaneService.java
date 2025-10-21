package apap.ti._5.flight_2306165931_be.Service;


import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import apap.ti._5.flight_2306165931_be.Repository.AirlineRepository;
import apap.ti._5.flight_2306165931_be.Repository.AirplaneRepository;
import apap.ti._5.flight_2306165931_be.Repository.FlightRepository;
import apap.ti._5.flight_2306165931_be.model.Airline;
import apap.ti._5.flight_2306165931_be.model.Airplane;
import apap.ti._5.flight_2306165931_be.model.Flight;
import apap.ti._5.flight_2306165931_be.restdto.request.Airplane.AirplaneCreateRequest;
import apap.ti._5.flight_2306165931_be.restdto.request.Airplane.AirplaneUpdateRequest;
import apap.ti._5.flight_2306165931_be.restdto.response.AirplaneResponse;

import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;
import java.util.Comparator;


@Service
@RequiredArgsConstructor
public class AirplaneService {
    
    private final AirplaneRepository airplaneRepository;
    private final AirlineRepository airlineRepository;
    private final FlightRepository flightRepository;
    
    public List<AirplaneResponse> getAllAirplanes(String airlineId, String model,
                                                Integer manufactureYear, Boolean isDeleted) {
        List<Airplane> airplanes = airplaneRepository.findAll();

        List<Airplane> filtered = airplanes.stream()
            .filter(a -> airlineId == null || a.getAirline().getId().equals(airlineId))
            .filter(a -> model == null || a.getModel().toLowerCase().contains(model.toLowerCase()))
            .filter(a -> manufactureYear == null || a.getManufactureYear().equals(manufactureYear))
            .filter(a -> isDeleted == null || a.getIsDeleted().equals(isDeleted))
            .sorted(Comparator.comparing(Airplane::getId))
            .collect(Collectors.toList());

        return filtered.stream()
            .map(this::convertToResponse)
            .collect(Collectors.toList());
    }



    public AirplaneResponse getAirplaneById(String id) {
        Airplane airplane = airplaneRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Airplane not found with id: " + id));
        return convertToResponse(airplane);
    }
    
    // @Transactional
    public AirplaneResponse createAirplane(AirplaneCreateRequest dto) {
        Airline airline = airlineRepository.findById(dto.getAirlineId())
                .orElseThrow(() -> new RuntimeException("Airline not found with id: " + dto.getAirlineId()));
        
        String registrationNumber = generateRegistrationNumber(airline.getId());
        
        Airplane airplane = Airplane.builder()
                .id(registrationNumber)
                .airline(airline)
                .model(dto.getModel())
                .seatCapacity(dto.getSeatCapacity())
                .manufactureYear(dto.getManufactureYear())
                .isDeleted(false)
                .build();
        
        Airplane savedAirplane = airplaneRepository.save(airplane);
        return convertToResponse(savedAirplane);
    }
    
    // @Transactional
    public AirplaneResponse updateAirplane(AirplaneUpdateRequest dto) {
        Airplane airplane = airplaneRepository.findById(dto.getId())
                .orElseThrow(() -> new RuntimeException("Airplane not found with id: " + dto.getId()));
        
        airplane.setModel(dto.getModel());
        airplane.setManufactureYear(dto.getManufactureYear());

        // Update airline
        Airline airline = airlineRepository.findById(dto.getAirlineId())
                .orElseThrow(() -> new RuntimeException("Airline not found with id: " + dto.getAirlineId()));
        airplane.setAirline(airline);

        Airplane updatedAirplane = airplaneRepository.save(airplane);
        return convertToResponse(updatedAirplane);
    }

    
    // @Transactional
    // public void deleteAirplane(String id) {
    //     Airplane airplane = airplaneRepository.findById(id)
    //             .orElseThrow(() -> new RuntimeException("Airplane not found with id: " + id));
        
    //     List<Flight> activeFlights = flightRepository.findActiveFlightsByAirplane(id);
        
    //     if (!activeFlights.isEmpty()) {
    //         throw new RuntimeException("Cannot deactivate airplane. It is still in use by active flights.");
    //     }
        
    //     airplane.setIsDeleted(true);
    //     airplaneRepository.save(airplane);
    // }


    public void deleteAirplane(String id) {
        // Cari dulu objek pesawat berdasarkan id
        Airplane airplane = airplaneRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Airplane not found with id: " + id));

        // Cari semua flight aktif berdasarkan objek Airplane
        List<Flight> activeFlights = flightRepository.findActiveFlightsByAirplane(airplane);

        if (!activeFlights.isEmpty()) {
            throw new RuntimeException("Cannot deactivate airplane. It is still in use by active flights.");
        }

        // Soft delete pesawat
        airplane.setIsDeleted(true);
        airplaneRepository.save(airplane);
    }


    public void activateAirplane(String id) {
        Airplane airplane = airplaneRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Airplane not found with id: " + id));

        if (!airplane.getIsDeleted()) {
            throw new RuntimeException("Airplane is already active.");
        }

        airplane.setIsDeleted(false);
        airplaneRepository.save(airplane);
    }




    
    private AirplaneResponse convertToResponse(Airplane airplane) {
        return AirplaneResponse.builder()
                .id(airplane.getId())
                .airlineId(airplane.getAirline().getId())
                .airlineName(airplane.getAirline().getName())
                .model(airplane.getModel())
                .seatCapacity(airplane.getSeatCapacity())
                .manufactureYear(airplane.getManufactureYear())
                .isDeleted(airplane.getIsDeleted())
                .status(airplane.getIsDeleted() ? "Inactive" : "Active")
                .createdAt(airplane.getCreatedAt())
                .updatedAt(airplane.getUpdatedAt())
                .build();
    }
    
    private String generateRegistrationNumber(String airlineId) {
        String randomChars = generateRandomString(3);
        return airlineId + "-" + randomChars;
    }
    
    private String generateRandomString(int length) {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        Random random = new Random();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }
}