package apap.ti._5.flight_2306165931_be.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import apap.ti._5.flight_2306165931_be.model.Booking;

@Repository
public interface BookingRepository extends JpaRepository<Booking, String> {
    @Query("""
        SELECT COUNT(b) 
        FROM Booking b 
        WHERE b.isDeleted = false 
          AND FUNCTION('DATE', b.createdAt) = CURRENT_DATE
    """)
    Long countBookingsCreatedToday();
}

