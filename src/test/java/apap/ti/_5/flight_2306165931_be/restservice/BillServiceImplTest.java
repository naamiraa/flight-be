package apap.ti._5.flight_2306165931_be.restservice;

import apap.ti._5.flight_2306165931_be.model.Bill;
import apap.ti._5.flight_2306165931_be.repository.BillRepository;
import apap.ti._5.flight_2306165931_be.restdto.request.Bill.CreateBillRequestDTO;
import apap.ti._5.flight_2306165931_be.restdto.request.Bill.PayBillRequestDTO;
import apap.ti._5.flight_2306165931_be.restdto.response.BillResponseDTO;
import apap.ti._5.flight_2306165931_be.restdto.external.ProfileResponseDTO;
import apap.ti._5.flight_2306165931_be.restdto.external.loyalty.UseCouponResponseDTO;
import apap.ti._5.flight_2306165931_be.restservice.bill.BillServiceImpl;
import apap.ti._5.flight_2306165931_be.restservice.external.LoyaltyExternalService;
import apap.ti._5.flight_2306165931_be.restservice.external.ProfileExternalService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BillServiceImplTest {

    @Mock
    private BillRepository billRepository;
    @Mock
    private RestTemplate restTemplate;
    @Mock
    private LoyaltyExternalService loyaltyExternalService;
    @Mock
    private ProfileExternalService profileExternalService;

    @InjectMocks
    private BillServiceImpl billService;

    private Bill bill;
    private ProfileResponseDTO profile;

    @BeforeEach
    void setUp() {
        // Setup default Bill
        bill = new Bill();
        bill.setBillId("bill-1");
        bill.setCustomerId("cust-1");
        bill.setServiceName("FLIGHT");
        bill.setServiceReferenceId("ref-1");
        bill.setAmount(1000L);
        bill.setStatus(0); // UNPAID
        bill.setCreatedAt(LocalDateTime.now());

        // Setup default Profile
        profile = new ProfileResponseDTO();
        profile.setId("cust-1");
        profile.setSaldo(5000L);

        // Inject @Value properties manually
        ReflectionTestUtils.setField(billService, "flightBaseUrl", "http://flight-url/");
        ReflectionTestUtils.setField(billService, "vehicleApiKey", "veh-key");
        ReflectionTestUtils.setField(billService, "vehicleBaseUrl", "http://vehicle-url");
        ReflectionTestUtils.setField(billService, "accommodationApiKey", "acc-key");
        ReflectionTestUtils.setField(billService, "accommodationBaseUrl", "http://acc-url");
        ReflectionTestUtils.setField(billService, "tourPackageBaseUrl", "http://tour-url");
        ReflectionTestUtils.setField(billService, "tourPackageApiKey", "tour-key");
        ReflectionTestUtils.setField(billService, "insuranceApiKey", "ins-key");
        ReflectionTestUtils.setField(billService, "insuranceBaseUrl", "http://insurance-url");
    }

    // --- CREATE BILL TESTS ---

    @Test
    void testCreateBill_ValidService() {
        CreateBillRequestDTO req = new CreateBillRequestDTO();
        req.setCustomerId("cust-1");
        req.setServiceName("FLIGHT"); // Case insensitive check in impl? Impl converts toUpper
        req.setServiceReferenceId("ref-1");
        req.setDescription("desc");
        req.setAmount(1000L);

        when(billRepository.save(any())).thenReturn(bill);

        BillResponseDTO result = billService.createBill(req);

        assertEquals("cust-1", result.getCustomerId());
        verify(billRepository).save(any());
    }

    @Test
    void testCreateBill_InvalidService_ThrowsException() {
        CreateBillRequestDTO req = new CreateBillRequestDTO();
        req.setCustomerId("cust-1");
        req.setServiceName("INVALID_SERVICE"); // Not in VALID_SERVICES
        req.setServiceReferenceId("ref-1");
        req.setAmount(1000L);

        assertThrows(ResponseStatusException.class, () -> billService.createBill(req));
    }

    // --- GET BILL BY ID TESTS ---

    @Test
    void testGetBillById_Found() {
        when(billRepository.findById("bill-1")).thenReturn(Optional.of(bill));
        BillResponseDTO result = billService.getBillById("bill-1");
        assertEquals("bill-1", result.getBillId());
    }

    @Test
    void testGetBillById_NotFound() {
        when(billRepository.findById("bill-1")).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> billService.getBillById("bill-1"));
    }

    // --- GET ALL BILLS TESTS (Complex Filtering) ---

    @Test
    void testGetAllBills_NoFilter() {
        when(billRepository.findAll()).thenReturn(Arrays.asList(bill));
        List<BillResponseDTO> result = billService.getAllBills(null, null, null);
        assertEquals(1, result.size());
    }

    @Test
    void testGetAllBills_FilterMatch() {
        when(billRepository.findAll()).thenReturn(Arrays.asList(bill));
        // Matching filters
        List<BillResponseDTO> result = billService.getAllBills("cust-1", "FLIGHT", 0);
        assertEquals(1, result.size());
    }

    @Test
    void testGetAllBills_FilterNoMatch() {
        when(billRepository.findAll()).thenReturn(Arrays.asList(bill));
        
        // Mismatch Customer
        List<BillResponseDTO> res1 = billService.getAllBills("other-cust", null, null);
        assertEquals(0, res1.size());

        // Mismatch Service
        List<BillResponseDTO> res2 = billService.getAllBills(null, "HOTEL", null);
        assertEquals(0, res2.size());

        // Mismatch Status
        List<BillResponseDTO> res3 = billService.getAllBills(null, null, 1);
        assertEquals(0, res3.size());
    }

    // --- GET BILLS BY CUSTOMER & SORTING TESTS ---

    @Test
    void testGetBillsByCustomer_SortingCreatedAt() {
        Bill bill2 = new Bill();
        bill2.setCreatedAt(LocalDateTime.now().minusDays(1)); // Older
        
        when(billRepository.findByCustomerId("cust-1")).thenReturn(new ArrayList<>(Arrays.asList(bill, bill2)));

        // Sort DESC (Newest first)
        List<BillResponseDTO> result = billService.getBillsByCustomer("cust-1", null, "createdAt,desc");
        assertEquals(2, result.size());
        // Verify order logic handled by list sort, assuming mock returns valid objects
    }
    
    @Test
    void testGetBillsByCustomer_SortingServiceNameAsc() {
        Bill bill2 = new Bill();
        bill2.setServiceName("Z_SERVICE");
        bill.setServiceName("A_SERVICE");
        
        when(billRepository.findByCustomerId("cust-1")).thenReturn(new ArrayList<>(Arrays.asList(bill2, bill)));

        // Sort ASC
        List<BillResponseDTO> result = billService.getBillsByCustomer("cust-1", null, "serviceName,asc");
        assertEquals(2, result.size());
        assertEquals("A_SERVICE", result.get(0).getServiceName());
    }

    @Test
    void testGetBillsByCustomer_InvalidSort_TriggersCatchBlock() {
        // Setup bill with NULL createdAt to trigger NPE inside Comparator when sorting
        bill.setCreatedAt(null); 
        when(billRepository.findByCustomerId("cust-1")).thenReturn(new ArrayList<>(Arrays.asList(bill)));

        // This will cause exception inside sort logic, ensuring catch block is covered
        // The method should catch exception and return unsorted list
        List<BillResponseDTO> result = billService.getBillsByCustomer("cust-1", null, "createdAt,asc");
        
        assertEquals(1, result.size());
    }
    
    @Test
    void testGetBillsByCustomer_FilterStatus() {
        bill.setStatus(0);
        when(billRepository.findByCustomerId("cust-1")).thenReturn(Arrays.asList(bill));
        
        // Match
        assertEquals(1, billService.getBillsByCustomer("cust-1", 0, null).size());
        // No Match
        assertEquals(0, billService.getBillsByCustomer("cust-1", 1, null).size());
    }

    // --- GET BILLS BY SERVICE TESTS ---

    @Test
    void testGetBillsByService_Filtering() {
        when(billRepository.findByServiceName("FLIGHT")).thenReturn(Arrays.asList(bill));
        
        // Match All
        assertEquals(1, billService.getBillsByService("FLIGHT", 0, "cust-1").size());
        
        // Mismatch Status
        assertEquals(0, billService.getBillsByService("FLIGHT", 1, "cust-1").size());
        
        // Mismatch Customer
        assertEquals(0, billService.getBillsByService("FLIGHT", 0, "other").size());
    }

    // --- PAY BILL & CALLBACK TESTS (CRITICAL FOR COVERAGE) ---

    @Test
    void testPayBill_Flight_Success() {
        // Flight uses restTemplate.put()
        when(billRepository.findById("bill-1")).thenReturn(Optional.of(bill));
        when(profileExternalService.getUserProfile(anyString())).thenReturn(profile);
        when(billRepository.save(any())).thenReturn(bill);

        billService.payBill("bill-1", null, "token");

        // Verify Status Updated
        assertEquals(1, bill.getStatus());
        // Verify Callback: Flight uses PUT
        verify(restTemplate).put(eq("http://flight-url/ref-1/payment-success"), isNull());
    }

    @Test
    void testPayBill_Vehicle_Success() {
        bill.setServiceName("VEHICLE_RENTAL");
        
        when(billRepository.findById("bill-1")).thenReturn(Optional.of(bill));
        when(profileExternalService.getUserProfile(anyString())).thenReturn(profile);
        when(billRepository.save(any())).thenReturn(bill);

        billService.payBill("bill-1", null, "token");

        // Verify Callback: Vehicle uses apiKey + PUT/EXCHANGE
        verify(restTemplate).exchange(
            eq("http://vehicle-url/bookings/ref-1/update-status-paid"), 
            eq(HttpMethod.PUT), 
            any(HttpEntity.class), 
            eq(Object.class)
        );
    }

    @Test
    void testPayBill_Accommodation_Success() {
        bill.setServiceName("ACCOMMODATION");
        
        when(billRepository.findById("bill-1")).thenReturn(Optional.of(bill));
        when(profileExternalService.getUserProfile(anyString())).thenReturn(profile);
        when(billRepository.save(any())).thenReturn(bill);

        billService.payBill("bill-1", null, "token");

        // Verify Callback: Accom uses POST with Body
        verify(restTemplate).exchange(
            eq("http://acc-url/bookings/status/pay"), 
            eq(HttpMethod.POST), 
            any(HttpEntity.class), 
            eq(Object.class)
        );
    }

    @Test
    void testPayBill_TourPackage_Success() {
        bill.setServiceName("TOURPACKAGE");
        
        when(billRepository.findById("bill-1")).thenReturn(Optional.of(bill));
        when(profileExternalService.getUserProfile(anyString())).thenReturn(profile);
        when(billRepository.save(any())).thenReturn(bill);

        billService.payBill("bill-1", null, "token");

        // Verify Callback: Tour uses POST
        verify(restTemplate).exchange(
            eq("http://tour-url/package/payment/update"), 
            eq(HttpMethod.POST), 
            any(HttpEntity.class), 
            eq(Object.class)
        );
    }

    @Test
    void testPayBill_Insurance_Success() {
        bill.setServiceName("INSURANCE");
        
        when(billRepository.findById("bill-1")).thenReturn(Optional.of(bill));
        when(profileExternalService.getUserProfile(anyString())).thenReturn(profile);
        when(billRepository.save(any())).thenReturn(bill);

        billService.payBill("bill-1", null, "token");

        // Verify Callback
        verify(restTemplate).exchange(
            eq("http://insurance-url/policies/ref-1/payment-confirmed"), 
            eq(HttpMethod.PUT), 
            any(HttpEntity.class), 
            eq(Object.class)
        );
    }

    @Test
    void testPayBill_UnknownService_DefaultCase() {
        // Bypass createBill validation by using a mock return from DB
        bill.setServiceName("UNKNOWN_SERVICE"); 
        
        when(billRepository.findById("bill-1")).thenReturn(Optional.of(bill));
        when(profileExternalService.getUserProfile(anyString())).thenReturn(profile);
        when(billRepository.save(any())).thenReturn(bill);

        billService.payBill("bill-1", null, "token");

        // Should not crash, just logs error. 
        // Verify NO interaction with restTemplate for callback
        verify(restTemplate, never()).exchange(anyString(), any(), any(), eq(Object.class));
        verify(restTemplate, never()).put(anyString(), any());
    }

    @Test
    void testPayBill_CallbackException_CatchBlock() {
        bill.setServiceName("VEHICLE_RENTAL");
        
        when(billRepository.findById("bill-1")).thenReturn(Optional.of(bill));
        when(profileExternalService.getUserProfile(anyString())).thenReturn(profile);
        when(billRepository.save(any())).thenReturn(bill);

        // Simulate RestTemplate error
        doThrow(new RestClientException("Connection refused")).when(restTemplate)
            .exchange(anyString(), any(), any(), eq(Object.class));

        // Should finish payment even if callback fails
        BillResponseDTO result = billService.payBill("bill-1", null, "token");
        assertEquals(1, result.getStatus());
    }

    // --- PAY BILL VALIDATIONS & LOGIC ---

    @Test
    void testPayBill_AlreadyPaid() {
        bill.setStatus(1); // PAID
        when(billRepository.findById("bill-1")).thenReturn(Optional.of(bill));
        
        assertThrows(ResponseStatusException.class, () -> billService.payBill("bill-1", null, "token"));
    }

    @Test
    void testPayBill_StatusNotZeroOrOne() {
        // Edge case: maybe status 2 (Cancelled/Expired)
        bill.setStatus(2); 
        when(billRepository.findById("bill-1")).thenReturn(Optional.of(bill));
        
        assertThrows(ResponseStatusException.class, () -> billService.payBill("bill-1", null, "token"));
    }

    @Test
    void testPayBill_ProfileNotFound() {
        when(billRepository.findById("bill-1")).thenReturn(Optional.of(bill));
        when(profileExternalService.getUserProfile(anyString())).thenReturn(null);
        
        assertThrows(RuntimeException.class, () -> billService.payBill("bill-1", null, "token"));
    }

    @Test
    void testPayBill_UnauthorizedUser() {
        profile.setId("other-user");
        when(billRepository.findById("bill-1")).thenReturn(Optional.of(bill));
        when(profileExternalService.getUserProfile(anyString())).thenReturn(profile);
        
        assertThrows(RuntimeException.class, () -> billService.payBill("bill-1", null, "token"));
    }

    @Test
    void testPayBill_InsufficientBalance() {
        profile.setSaldo(100L); // Bill is 1000
        when(billRepository.findById("bill-1")).thenReturn(Optional.of(bill));
        when(profileExternalService.getUserProfile(anyString())).thenReturn(profile);
        
        assertThrows(RuntimeException.class, () -> billService.payBill("bill-1", null, "token"));
    }

    @Test
    void testPayBill_WithValidCoupon() {
        PayBillRequestDTO req = new PayBillRequestDTO();
        req.setCouponCode("DISC50");

        UseCouponResponseDTO coupon = new UseCouponResponseDTO();
        coupon.setIsValid(true);
        coupon.setPercentOff(50); // 50% discount

        when(billRepository.findById("bill-1")).thenReturn(Optional.of(bill));
        when(profileExternalService.getUserProfile(anyString())).thenReturn(profile);
        when(loyaltyExternalService.redeemCoupon(anyString(), eq("DISC50"))).thenReturn(coupon);
        when(billRepository.save(any())).thenReturn(bill);

        billService.payBill("bill-1", req, "token");

        // 1000 * 50% = 500 paid
        assertEquals(500L, bill.getAmount());
    }

    @Test
    void testPayBill_WithInvalidCoupon() {
        PayBillRequestDTO req = new PayBillRequestDTO();
        req.setCouponCode("BAD_CODE");

        UseCouponResponseDTO coupon = new UseCouponResponseDTO();
        coupon.setIsValid(false);
        coupon.setMessage("Expired");

        when(billRepository.findById("bill-1")).thenReturn(Optional.of(bill));
        when(profileExternalService.getUserProfile(anyString())).thenReturn(profile);
        when(loyaltyExternalService.redeemCoupon(anyString(), eq("BAD_CODE"))).thenReturn(coupon);

        assertThrows(RuntimeException.class, () -> billService.payBill("bill-1", req, "token"));
    }

    // --- UPDATE BILL AMOUNT TESTS ---

    @Test
    void testUpdateBillAmount_Success() {
        bill.setStatus(0);
        when(billRepository.findByServiceNameAndServiceReferenceId("FLIGHT", "ref-1"))
            .thenReturn(Optional.of(bill));

        billService.updateBillAmount("FLIGHT", "ref-1", 2500L);
        
        assertEquals(2500L, bill.getAmount());
        verify(billRepository).save(bill);
    }

    @Test
    void testUpdateBillAmount_AlreadyPaid_LogsError() {
        bill.setStatus(1); // PAID
        when(billRepository.findByServiceNameAndServiceReferenceId("FLIGHT", "ref-1"))
            .thenReturn(Optional.of(bill));

        billService.updateBillAmount("FLIGHT", "ref-1", 2500L);
        
        // Should NOT update amount
        assertNotEquals(2500L, bill.getAmount());
        // Should NOT save
        verify(billRepository, never()).save(bill);
    }

    @Test
    void testUpdateBillAmount_NotFound() {
        when(billRepository.findByServiceNameAndServiceReferenceId("FLIGHT", "ref-1"))
            .thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class, 
            () -> billService.updateBillAmount("FLIGHT", "ref-1", 2500L));
    }
}