package apap.ti._5.flight_2306165931_be.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import apap.ti._5.flight_2306165931_be.model.Airline;

@Repository
public interface AirlineRepository extends JpaRepository<Airline, String> {
}