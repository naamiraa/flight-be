package apap.ti._5.flight_2306165931_be.model;

import lombok.*;
import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookingPassengerId implements Serializable {
    private String booking;  
    private String passenger;
}
