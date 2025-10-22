package apap.ti._5.flight_2306165931_be.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import apap.ti._5.flight_2306165931_be.model.Airplane;
import apap.ti._5.flight_2306165931_be.model.Flight;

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
    
    // @Query("""
    //     SELECT f
    //     FROM Flight f
    //     WHERE f.airplane.id = :airplaneId
    //       AND f.status IN (1, 2, 4)
    //       AND f.isDeleted = false
    // """)
    // List<Flight> findActiveFlightsByAirplane(@Param("airplaneId") String airplaneId);

    List<Flight> findActiveFlightsByAirplane(Airplane airplane);



    // Find all active flights
    List<Flight> findByIsDeletedFalse();
    
    // Find all flights (including inactive)
    List<Flight> findAll();
    
    // Find by origin and destination
    List<Flight> findByOriginAirportCodeAndDestinationAirportCodeAndIsDeletedFalse(
        String origin, String destination);
    
    // Complex filter query
    @Query("SELECT f FROM Flight f WHERE " +
           "(:origin IS NULL OR f.originAirportCode = :origin) AND " +
           "(:destination IS NULL OR f.destinationAirportCode = :destination) AND " +
           "(:airlineId IS NULL OR f.airline.id = :airlineId) AND " +
           "(:status IS NULL OR f.status = :status) AND " +
           "(:isDeleted IS NULL OR f.isDeleted = :isDeleted) AND " +
           "(LOWER(f.id) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(f.airline.name) LIKE LOWER(CONCAT('%', :search, '%'))) " +
           "ORDER BY f.departureTime ASC")
    List<Flight> findFlightsWithFilters(
        @Param("origin") String origin,
        @Param("destination") String destination,
        @Param("airlineId") String airlineId,
        @Param("status") Integer status,
        @Param("isDeleted") Boolean isDeleted,
        @Param("search") String search
    );

}