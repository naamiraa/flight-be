package apap.ti._5.flight_2306165931_be.repository;

import apap.ti._5.flight_2306165931_be.model.Seat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SeatRepository extends JpaRepository<Seat, Integer> {
    
    // Find available seats by class flight
    List<Seat> findByClassFlight_IdAndIsBookedFalse(Integer classFlightId);
    
    // Find seat by code
    Seat findBySeatCode(String seatCode);

    long countByClassFlightIdAndIsBookedFalse(Integer classFlightId);


    /**
     * Mengambil SEMUA kursi (booked atau tidak) 
     * berdasarkan ID ClassFlight.
     */
    List<Seat> findByClassFlight_Id(Integer classFlightId);

}