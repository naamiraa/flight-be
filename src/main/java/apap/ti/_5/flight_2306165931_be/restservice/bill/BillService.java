package apap.ti._5.flight_2306165931_be.restservice.bill;

import apap.ti._5.flight_2306165931_be.model.ServiceName;
import apap.ti._5.flight_2306165931_be.model.Status;
import apap.ti._5.flight_2306165931_be.restdto.request.Bill.CreateBillRequestDTO;
import apap.ti._5.flight_2306165931_be.restdto.request.Bill.PayBillRequestDTO;
import apap.ti._5.flight_2306165931_be.restdto.response.BillResponseDTO;

import java.util.List;

public interface BillService {
    BillResponseDTO createBill(CreateBillRequestDTO request);
    BillResponseDTO getBillById(String billId);
    List<BillResponseDTO> getAllBills(String customerId, ServiceName serviceName, Status status);
    List<BillResponseDTO> getBillsByCustomer(String customerId, Status status, String sort);
    List<BillResponseDTO> getBillsByService(ServiceName serviceName, Status status, String customerId);
    
    BillResponseDTO payBill(String billId, PayBillRequestDTO request, String token);

    void updateBillAmount(ServiceName serviceName, String serviceReferenceId, Long newAmount);;
}