package apap.ti._5.flight_2306165931_be.restdto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

import apap.ti._5.flight_2306165931_be.model.Bill;
import apap.ti._5.flight_2306165931_be.model.ServiceName;
import apap.ti._5.flight_2306165931_be.model.Status;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BillResponseDTO {
    private String billId;
    private String customerId;
    private ServiceName serviceName;
    private String serviceReferenceId;
    private String description;
    private Long amount;
    private Status status;
    private LocalDate dueDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime paymentTimestamp;

    public static BillResponseDTO fromEntity(Bill bill) {
        return BillResponseDTO.builder()
                .billId(bill.getBillId())
                .customerId(bill.getCustomerId())
                .serviceName(bill.getServiceName())
                .serviceReferenceId(bill.getServiceReferenceId())
                .description(bill.getDescription())
                .amount(bill.getAmount())
                .status(bill.getStatus())
                // .dueDate(bill.getDueDate())
                .createdAt(bill.getCreatedAt())
                .updatedAt(bill.getUpdatedAt())
                .paymentTimestamp(bill.getPaymentTimestamp())
                .build();
    }
}