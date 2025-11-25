package apap.ti._5.flight_2306165931_be.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import apap.ti._5.flight_2306165931_be.model.Booking;
import apap.ti._5.flight_2306165931_be.model.Passenger;

@Repository
public interface BookingRepository extends JpaRepository<Booking, String> {
    @Query("""
        SELECT COUNT(b) 
        FROM Booking b 
        WHERE b.isDeleted = false 
          AND FUNCTION('DATE', b.createdAt) = CURRENT_DATE
    """)
    Long countBookingsCreatedToday();


    // Find all active bookings
    List<Booking> findByIsDeletedFalse();
    
    // Find bookings by flight
    List<Booking> findByFlight_IdAndIsDeletedFalse(String flightId);
    
    // Count bookings by flight
    long countByFlight_IdStartingWith(String flightPrefix);
    
    @Query("SELECT b FROM Booking b WHERE " +
           "(:flightNumber IS NULL OR b.flight.id LIKE CONCAT('%', :flightNumber, '%')) AND " +
           "(:status IS NULL OR b.status = :status) AND " +
           "(:email IS NULL OR LOWER(b.contactEmail) LIKE LOWER(CONCAT('%', :email, '%'))) AND " +
           "(:isDeleted IS NULL OR b.isDeleted = :isDeleted) AND " +
           "(LOWER(b.id) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(b.contactEmail) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(b.contactPhone) LIKE LOWER(CONCAT('%', :search, '%'))) " +
           "ORDER BY b.createdAt DESC")
    List<Booking> findBookingsWithFilters(
        @Param("flightNumber") String flightNumber,
        @Param("status") Integer status,
        @Param("email") String email,
        @Param("isDeleted") Boolean isDeleted,
        @Param("search") String search
    );



    // Menghitung booking berdasarkan awalan ID (booking.id)
    long countByIdStartingWith(String prefix);



    @Query("SELECT b FROM Booking b JOIN b.bookingPassengers bp " +
           "WHERE bp.passenger = :passenger " +
           "AND (b.status = 1 OR b.status = 2) " + // 1=Unpaid, 2=Paid
           "AND b.isDeleted = false")
    List<Booking> findActiveBookingsByPassenger(@Param("passenger") Passenger passenger);



    // Cari semua booking untuk flight tertentu dengan status tertentu
    List<Booking> findByFlight_IdAndStatusIn(String flightId, List<Integer> statuses);



    @Query("SELECT b FROM Booking b " +
       "WHERE MONTH(b.createdAt) = :month AND YEAR(b.createdAt) = :year " +
       "AND b.status IN :statuses")
    List<Booking> findByMonthYearAndStatusIn(@Param("month") int month,
                                            @Param("year") int year,
                                            @Param("statuses") List<Integer> statuses);




    
}

