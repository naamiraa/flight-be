package apap.ti._5.flight_2306165931_be.repository;

import apap.ti._5.flight_2306165931_be.model.ClassFlight;
import apap.ti._5.flight_2306165931_be.model.Flight;
import apap.ti._5.flight_2306165931_be.model.Passenger;
import apap.ti._5.flight_2306165931_be.model.Seat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SeatRepository extends JpaRepository<Seat, Integer> {
    
    // Find available seats by class flight
    List<Seat> findByClassFlight_IdAndIsBookedFalse(Integer classFlightId);

    // Untuk validasi jumlah kursi yang tersedia
    long countByClassFlight_IdAndIsBookedFalse(Integer classFlightId);

    int countByClassFlight_IdAndIsBookedTrue(Integer classFlightId);
    
    // Find seat by code
    // Seat findBySeatCode(String seatCode);
    // Optional<Seat> findBySeatCode(String seatCode);
    Optional<Seat> findBySeatCodeAndClassFlight(String seatCode, ClassFlight classFlight);

    // long countByClassFlightIdAndIsBookedFalse(Integer classFlightId);

    List<Seat> findByClassFlight_IdOrderBySeatCodeAsc(Integer classFlightId);

    /*
     * ambil SEMUA kursi (booked atau tidak) 
     * berdasarkan ID ClassFlight.
     */
    List<Seat> findByClassFlight_Id(Integer classFlightId);

    /*
     * cari kursi yang diduduki oleh seorang penumpang PADA penerbangan tertentu.
     */
    // Optional<Seat> findByPassengerAndClassFlight_Flight(Passenger passenger, Flight flight);

    // pake ini ga error
    @Query("SELECT s FROM Seat s WHERE s.passenger = :passenger AND s.classFlight.flight = :flight")
    List<Seat> findSeatsByPassengerAndFlight(@Param("passenger") Passenger passenger, @Param("flight") Flight flight);
    

}