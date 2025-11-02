package apap.ti._5.flight_2306165931_be.repository;

import apap.ti._5.flight_2306165931_be.model.BookingPassenger;
import apap.ti._5.flight_2306165931_be.model.BookingPassengerId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingPassengerRepository extends JpaRepository<BookingPassenger, BookingPassengerId> {
}
