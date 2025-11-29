package apap.ti._5.flight_2306165931_be.restservice.bill;

import apap.ti._5.flight_2306165931_be.restdto.request.Bill.CreateBillRequestDTO;
import apap.ti._5.flight_2306165931_be.restdto.request.Bill.PayBillRequestDTO;
import apap.ti._5.flight_2306165931_be.restdto.response.BillResponseDTO;

import java.util.List;

public interface BillService {
    BillResponseDTO createBill(CreateBillRequestDTO request);
    BillResponseDTO getBillById(String billId);
    
    // UBAH TIPE INPUT
    List<BillResponseDTO> getAllBills(String customerId, String serviceName, Integer status);
    
    // UBAH TIPE INPUT
    List<BillResponseDTO> getBillsByCustomer(String customerId, Integer status, String sort);
    
    // UBAH TIPE INPUT
    List<BillResponseDTO> getBillsByService(String serviceName, Integer status, String customerId);
    
    BillResponseDTO payBill(String billId, PayBillRequestDTO request, String token);

    // UBAH TIPE INPUT
    void updateBillAmount(String serviceName, String serviceReferenceId, Long newAmount);
}