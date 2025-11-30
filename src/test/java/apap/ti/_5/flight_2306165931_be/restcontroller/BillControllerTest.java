package apap.ti._5.flight_2306165931_be.restcontroller;

import apap.ti._5.flight_2306165931_be.restdto.request.Bill.CreateBillRequestDTO;
import apap.ti._5.flight_2306165931_be.restdto.request.Bill.PayBillRequestDTO;
import apap.ti._5.flight_2306165931_be.restdto.request.Bill.UpdateBillRequestDTO;
import apap.ti._5.flight_2306165931_be.restdto.response.BaseResponseDTO;
import apap.ti._5.flight_2306165931_be.restdto.response.BillResponseDTO;
import apap.ti._5.flight_2306165931_be.restservice.bill.BillService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BillControllerTest {

    @Mock
    private BillService billService;

    @Mock
    private BindingResult bindingResult;

    @InjectMocks
    private BillController billController;

    private BillResponseDTO billResponseDTO;

    @BeforeEach
    void setUp() {
        billResponseDTO = new BillResponseDTO();
        billResponseDTO.setBillId("bill-1");
        billResponseDTO.setCustomerId("cust-1");
        billResponseDTO.setAmount(1000L);
    }

    // ==========================================
    // 1. CREATE BILL TESTS
    // ==========================================

    @Test
    void testCreateBill_Success() {
        CreateBillRequestDTO request = new CreateBillRequestDTO();
        
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(billService.createBill(request)).thenReturn(billResponseDTO);

        ResponseEntity<BaseResponseDTO<?>> response = billController.createBill(request, bindingResult);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals("Bill created successfully", response.getBody().getMessage());
        assertEquals(billResponseDTO, response.getBody().getData());
    }

    @Test
    void testCreateBill_ValidationError() {
        // Simulasi error validasi
        FieldError fieldError = new FieldError("createBillRequestDTO", "amount", "Amount is required");
        when(bindingResult.hasFieldErrors()).thenReturn(true);
        when(bindingResult.getFieldErrors()).thenReturn(Collections.singletonList(fieldError));

        ResponseEntity<BaseResponseDTO<?>> response = billController.createBill(new CreateBillRequestDTO(), bindingResult);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        // Logic controller memotong 2 karakter terakhir "; "
        assertEquals("Amount is required", response.getBody().getMessage());
        assertNull(response.getBody().getData());
        
        // Pastikan service TIDAK dipanggil
        verify(billService, never()).createBill(any());
    }

    @Test
    void testCreateBill_ServiceException() {
        CreateBillRequestDTO request = new CreateBillRequestDTO();
        when(bindingResult.hasFieldErrors()).thenReturn(false);
        when(billService.createBill(request)).thenThrow(new RuntimeException("Service Error"));

        ResponseEntity<BaseResponseDTO<?>> response = billController.createBill(request, bindingResult);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Service Error", response.getBody().getMessage());
    }

    // ==========================================
    // 2. GET BILL BY ID TESTS
    // ==========================================

    @Test
    void testGetBillById_Success() {
        when(billService.getBillById("bill-1")).thenReturn(billResponseDTO);

        ResponseEntity<BaseResponseDTO<?>> response = billController.getBillById("bill-1");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Success", response.getBody().getMessage());
        assertEquals(billResponseDTO, response.getBody().getData());
    }

    @Test
    void testGetBillById_NotFound() {
        when(billService.getBillById("unknown")).thenThrow(new RuntimeException("Bill not found"));

        ResponseEntity<BaseResponseDTO<?>> response = billController.getBillById("unknown");

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Bill not found", response.getBody().getMessage());
    }

    // ==========================================
    // 3. GET ALL BILLS TESTS
    // ==========================================

    @Test
    void testGetAllBills_SuccessWithData() {
        List<BillResponseDTO> list = Collections.singletonList(billResponseDTO);
        when(billService.getAllBills(null, null, null)).thenReturn(list);

        ResponseEntity<BaseResponseDTO<?>> response = billController.getAllBills(null, null, null);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Success", response.getBody().getMessage());
        assertEquals(list, response.getBody().getData());
    }

    @Test
    void testGetAllBills_SuccessEmpty() {
        // Menguji ternary operator: message = isEmpty ? "No bills..." : "Success"
        when(billService.getAllBills(null, null, null)).thenReturn(new ArrayList<>());

        ResponseEntity<BaseResponseDTO<?>> response = billController.getAllBills(null, null, null);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("No bills found", response.getBody().getMessage());
    }

    @Test
    void testGetAllBills_Exception() {
        when(billService.getAllBills(any(), any(), any())).thenThrow(new RuntimeException("Internal DB Error"));

        ResponseEntity<BaseResponseDTO<?>> response = billController.getAllBills(null, null, null);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("Internal DB Error", response.getBody().getMessage());
    }

    // ==========================================
    // 4. GET CUSTOMER BILLS TESTS
    // ==========================================

    @Test
    void testGetCustomerBills_Success() {
        List<BillResponseDTO> list = Collections.singletonList(billResponseDTO);
        when(billService.getBillsByCustomer("cust-1", null, null)).thenReturn(list);

        ResponseEntity<BaseResponseDTO<?>> response = billController.getCustomerBills("cust-1", null, null);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Success", response.getBody().getMessage());
    }

    @Test
    void testGetCustomerBills_Empty() {
        when(billService.getBillsByCustomer("cust-1", null, null)).thenReturn(new ArrayList<>());

        ResponseEntity<BaseResponseDTO<?>> response = billController.getCustomerBills("cust-1", null, null);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("No bills found for customer cust-1", response.getBody().getMessage());
    }

    @Test
    void testGetCustomerBills_Exception() {
        when(billService.getBillsByCustomer(anyString(), any(), any())).thenThrow(new RuntimeException("Error"));

        ResponseEntity<BaseResponseDTO<?>> response = billController.getCustomerBills("cust-1", null, null);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("Error", response.getBody().getMessage());
    }

    // ==========================================
    // 5. GET SERVICE BILLS TESTS
    // ==========================================

    @Test
    void testGetServiceBills_Success() {
        List<BillResponseDTO> list = Collections.singletonList(billResponseDTO);
        when(billService.getBillsByService("FLIGHT", null, null)).thenReturn(list);

        ResponseEntity<BaseResponseDTO<?>> response = billController.getServiceBills("FLIGHT", null, null);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Success", response.getBody().getMessage());
    }

    @Test
    void testGetServiceBills_Empty() {
        when(billService.getBillsByService("FLIGHT", null, null)).thenReturn(new ArrayList<>());

        ResponseEntity<BaseResponseDTO<?>> response = billController.getServiceBills("FLIGHT", null, null);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("No bills found for service FLIGHT", response.getBody().getMessage());
    }

    @Test
    void testGetServiceBills_Exception() {
        when(billService.getBillsByService(anyString(), any(), any())).thenThrow(new RuntimeException("Error"));

        ResponseEntity<BaseResponseDTO<?>> response = billController.getServiceBills("FLIGHT", null, null);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    // ==========================================
    // 6. PAY BILL TESTS
    // ==========================================

    @Test
    void testPayBill_Success() {
        PayBillRequestDTO request = new PayBillRequestDTO();
        String fullToken = "Bearer validTokenString";
        String extractedToken = "validTokenString";

        when(billService.payBill("bill-1", request, extractedToken)).thenReturn(billResponseDTO);

        ResponseEntity<BaseResponseDTO<?>> response = billController.payBill("bill-1", request, fullToken);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Payment successful", response.getBody().getMessage());
        assertEquals(billResponseDTO, response.getBody().getData());
    }

    @Test
    void testPayBill_Exception() {
        // Token logic: substring(7) assumes "Bearer " prefix
        String fullToken = "Bearer token";
        
        when(billService.payBill(anyString(), any(), anyString())).thenThrow(new RuntimeException("Insufficient Balance"));

        ResponseEntity<BaseResponseDTO<?>> response = billController.payBill("bill-1", null, fullToken);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Insufficient Balance", response.getBody().getMessage());
    }
    
    // ==========================================
    // 7. UPDATE BILL AMOUNT TESTS
    // ==========================================

    @Test
    void testUpdateBillAmount_Success() {
        UpdateBillRequestDTO request = new UpdateBillRequestDTO();
        request.setServiceName("FLIGHT");
        request.setServiceReferenceId("ref-1");
        request.setAmount(5000L);

        // doNothing() is default for void methods in mockito, but making it explicit
        doNothing().when(billService).updateBillAmount("FLIGHT", "ref-1", 5000L);

        ResponseEntity<BaseResponseDTO<?>> response = billController.updateBillAmount(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Bill amount updated successfully", response.getBody().getMessage());
    }

    @Test
    void testUpdateBillAmount_Exception() {
        UpdateBillRequestDTO request = new UpdateBillRequestDTO();
        
        doThrow(new RuntimeException("Update failed")).when(billService)
                .updateBillAmount(any(), any(), any());

        ResponseEntity<BaseResponseDTO<?>> response = billController.updateBillAmount(request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Update failed", response.getBody().getMessage());
    }
}