package apap.ti._5.flight_2306165931_be.Service;

import apap.ti._5.flight_2306165931_be.restdto.response.HomeResponseDTO;
import apap.ti._5.flight_2306165931_be.Repository.AirlineRepository;
import apap.ti._5.flight_2306165931_be.Repository.BookingRepository;
import apap.ti._5.flight_2306165931_be.Repository.FlightRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class HomeService {
    
    private final FlightRepository flightRepository;
    private final BookingRepository bookingRepository;
    private final AirlineRepository airlineRepository;
    
    public HomeResponseDTO getDashboardData() {
        Long activeFlightsToday = flightRepository.countActiveFlightsToday();
        Long bookingsToday = bookingRepository.countBookingsCreatedToday();
        Long totalAirlines = (long) airlineRepository.findAll().size();
        
        return HomeResponseDTO.builder()
                .activeFlightsToday(activeFlightsToday)
                .bookingsToday(bookingsToday)
                .totalAirlines(totalAirlines)
                .lastUpdated("Just now")
                .build();
    }
}