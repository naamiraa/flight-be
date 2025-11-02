package apap.ti._5.flight_2306165931_be.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "passenger")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class Passenger {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    // @ManyToOne(fetch = FetchType.LAZY)
    // @JoinColumn(name = "booking_id", nullable = false)
    // @ToString.Exclude
    // @EqualsAndHashCode.Exclude
    // private Booking booking;

    @Column(nullable = false)
    private String fullName;

    @Column(nullable = false)
    private java.time.LocalDate birthDate;

    @Column(nullable = false)
    private Integer gender;

    @Column(nullable = false)
    private String idPassport;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "passenger", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @Builder.Default
    private List<Seat> seatsList = new ArrayList<>();

    @OneToMany(mappedBy = "passenger", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @Builder.Default
    private List<BookingPassenger> bookingBookings = new ArrayList<>();
}
