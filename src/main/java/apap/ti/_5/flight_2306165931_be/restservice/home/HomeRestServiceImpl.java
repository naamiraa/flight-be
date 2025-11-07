package apap.ti._5.flight_2306165931_be.restservice.home; 

import apap.ti._5.flight_2306165931_be.repository.AirlineRepository;
import apap.ti._5.flight_2306165931_be.repository.BookingRepository;
import apap.ti._5.flight_2306165931_be.repository.FlightRepository;
import apap.ti._5.flight_2306165931_be.restdto.response.HomeResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service; 


@Service 
@RequiredArgsConstructor
public class HomeRestServiceImpl implements HomeRestService { 

    private final FlightRepository flightRepository;
    private final BookingRepository bookingRepository;
    private final AirlineRepository airlineRepository;

    @Override 
    public HomeResponseDTO getDashboardData() {
        Long activeFlightsToday = flightRepository.countActiveFlightsToday();
        Long bookingsToday = bookingRepository.countBookingsCreatedToday();
        Long totalAirlines = airlineRepository.count();


        return HomeResponseDTO.builder()
                .activeFlightsToday(activeFlightsToday != null ? activeFlightsToday : 0L) 
                .bookingsToday(bookingsToday != null ? bookingsToday : 0L)
                .totalAirlines(totalAirlines != null ? totalAirlines : 0L)
                .lastUpdated("Just now") 
                .build();
    }
}