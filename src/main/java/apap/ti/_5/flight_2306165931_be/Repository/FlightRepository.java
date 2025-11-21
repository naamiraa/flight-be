package apap.ti._5.flight_2306165931_be.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import apap.ti._5.flight_2306165931_be.model.Airplane;
import apap.ti._5.flight_2306165931_be.model.Flight;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface FlightRepository extends JpaRepository<Flight, String> {
    
    @Query("""
        SELECT COUNT(f)
        FROM Flight f
        WHERE f.isDeleted = false
          AND (f.status = 1 OR f.status = 2)
          AND FUNCTION('DATE', f.departureTime) = CURRENT_DATE
    """)
    Long countActiveFlightsToday();

    List<Flight> findActiveFlightsByAirplane(Airplane airplane);

    // Find all active flights
    List<Flight> findByIsDeletedFalse();
    
    // Find all flights (including inactive)
    List<Flight> findAll();



    @Query("SELECT f FROM Flight f WHERE f.isDeleted = false " +
       "AND (f.status = 1 OR f.status = 4) " + // <--- Filter Scheduled & Delayed
       "AND f.departureTime > :now AND f.departureTime <= :endTime")
    List<Flight> findUpcomingFlights(@Param("now") LocalDateTime now, @Param("endTime") LocalDateTime endTime);
    

}