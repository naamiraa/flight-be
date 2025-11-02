package apap.ti._5.flight_2306165931_be.repository;

import apap.ti._5.flight_2306165931_be.model.ClassFlight;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ClassFlightRepository extends JpaRepository<ClassFlight, Integer> {
    
    // Find classes by flight
    List<ClassFlight> findByFlight_Id(String flightId);
}