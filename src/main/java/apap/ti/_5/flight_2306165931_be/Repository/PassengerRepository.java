package apap.ti._5.flight_2306165931_be.repository;

import apap.ti._5.flight_2306165931_be.model.Passenger;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface PassengerRepository extends JpaRepository<Passenger, String> {
    
    // Find passengers by booking
    // List<Passenger> findByBooking_Id(String bookingId);
}