package apap.ti._5.flight_2306165931_be.restservice.booking;

import java.util.List;

import apap.ti._5.flight_2306165931_be.restdto.request.Booking.BookingCreateRequest;
import apap.ti._5.flight_2306165931_be.restdto.request.Booking.BookingUpdateRequest;
import apap.ti._5.flight_2306165931_be.restdto.response.BookingResponse;
import apap.ti._5.flight_2306165931_be.restdto.response.stats.BookingStatsResponse;

public interface BookingRestService {
    

    List<BookingResponse> getAllBookings(
            String flightNumber,
            Integer status,
            String email,
            Boolean isDeleted,
            String search);

    BookingResponse getBookingById(String id);

    BookingResponse createBooking(BookingCreateRequest request);

    void cancelBooking(String bookingId);

    BookingResponse updateBooking(String bookingId, BookingUpdateRequest request);

    BookingStatsResponse getBookingStats(Integer month, Integer year);


    void updateStatusToPaid(String bookingId);
}
