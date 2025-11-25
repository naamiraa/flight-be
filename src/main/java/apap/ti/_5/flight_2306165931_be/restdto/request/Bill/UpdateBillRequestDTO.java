package apap.ti._5.flight_2306165931_be.restdto.request.Bill;

import apap.ti._5.flight_2306165931_be.model.ServiceName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateBillRequestDTO {
    private ServiceName serviceName;
    private String serviceReferenceId; 
    private Long amount;
}