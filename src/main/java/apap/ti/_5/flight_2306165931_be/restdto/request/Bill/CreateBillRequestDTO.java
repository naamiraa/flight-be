package apap.ti._5.flight_2306165931_be.restdto.request.Bill;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


import apap.ti._5.flight_2306165931_be.model.ServiceName;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateBillRequestDTO {


    @NotBlank(message = "Customer ID is required")
    private String customerId;

    @NotNull(message = "Service Name is required")
    private ServiceName serviceName; 

    @NotBlank(message = "Service Reference ID is required")
    private String serviceReferenceId;

    @NotBlank(message = "Description is required")
    private String description;

    @NotNull(message = "Amount is required")
    @Min(value = 1, message = "Amount must be greater than 0")
    private Long amount;

    // @NotNull(message = "Due Date is required")
    // @FutureOrPresent(message = "Due date must be today or in the future")
    // private LocalDate dueDate;
}