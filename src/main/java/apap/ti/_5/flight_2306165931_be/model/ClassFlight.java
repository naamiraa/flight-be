package apap.ti._5.flight_2306165931_be.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Entity
@Table(name = "class_flight")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class ClassFlight {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "flight_id", nullable = false)
    private Flight flight;
    
    @Column(nullable = false, length = 20)
    private String classType;
    
    @Column(nullable = false)
    private Integer seatCapacity;
    
    @Column(nullable = false)
    private Integer availableSeats;
    
    @Column(nullable = false)
    private java.math.BigDecimal price;
    
    @OneToMany(mappedBy = "classFlight", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Seat> classSeats;
}
