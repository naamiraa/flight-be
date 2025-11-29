package apap.ti._5.flight_2306165931_be.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "bill")
public class Bill {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String billId;

    @NotNull
    @Column(name = "customer_id", nullable = false)
    private String customerId; 

    @NotNull
    // @Enumerated(EnumType.STRING)
    @Column(name = "service_name", nullable = false)
    private String serviceName;

    @NotNull
    @Column(name = "service_reference_id", nullable = false)
    private String serviceReferenceId; 

    @Column(name = "description")
    private String description;

    @NotNull
    @Column(name = "amount", nullable = false)
    private Long amount;

    @NotNull
    // @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private Integer status;

    // @NotNull
    // @Column(name = "due_date", nullable = false)
    // private LocalDate dueDate;

    @Column(name = "payment_timestamp")
    private LocalDateTime paymentTimestamp; // Null saat UNPAID

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}