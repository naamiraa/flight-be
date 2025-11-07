package apap.ti._5.flight_2306165931_be.restservice.passenger;

import apap.ti._5.flight_2306165931_be.model.Passenger;
import apap.ti._5.flight_2306165931_be.repository.PassengerRepository;
import apap.ti._5.flight_2306165931_be.restdto.request.Passenger.PassengerCreateRequest;
import apap.ti._5.flight_2306165931_be.restdto.response.PassengerResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PassengerRestServiceImpl implements PassengerRestService {

    private final PassengerRepository passengerRepository;

    @Override
    public PassengerResponseDTO createPassenger(PassengerCreateRequest request) {
        Passenger passenger = Passenger.builder()
                .fullName(request.getFullName())
                .birthDate(request.getBirthDate())
                .gender(request.getGender())
                .idPassport(request.getIdPassport())
                .build();
        
        Passenger savedPassenger = passengerRepository.save(passenger);
        return mapToResponseDTO(savedPassenger);
    }

    @Override
    public List<PassengerResponseDTO> getAllPassengers(String search) {
        List<Passenger> passengers;
        if (search != null && !search.trim().isEmpty()) {
            passengers = passengerRepository.findByFullNameContainingIgnoreCaseOrIdPassportContainingIgnoreCase(search, search);
        } else {
            passengers = passengerRepository.findAll();
        }
        
        return passengers.stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    private PassengerResponseDTO mapToResponseDTO(Passenger p) {
        return PassengerResponseDTO.builder()
                .id(p.getId())
                .fullName(p.getFullName())
                .birthDate(p.getBirthDate())
                .gender(getGenderString(p.getGender()))
                .idPassport(p.getIdPassport())
                .build();
    }

    private String getGenderString(Integer gender) {
        switch (gender) {
            case 1: return "Male";
            case 2: return "Female";
            case 3: return "Other";
            default: return "Unknown";
        }
    }


}