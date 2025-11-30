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
import org.springframework.http.HttpStatus;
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

    @BeforeEach
    void setUp() {
        bill = new Bill();
        // bill.setId("bill-1");
        bill.setCustomerId("cust-1");
        bill.setServiceName("FLIGHT");
        bill.setServiceReferenceId("ref-1");
        bill.setAmount(1000L);
        bill.setStatus(0);
        bill.setCreatedAt(LocalDateTime.now());
    }

    @Test
    void testCreateBill_ValidService() {
        CreateBillRequestDTO req = new CreateBillRequestDTO();
        req.setCustomerId("cust-1");
        req.setServiceName("FLIGHT");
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
        req.setServiceName("INVALID");
        req.setServiceReferenceId("ref-1");
        req.setAmount(1000L);

        assertThrows(ResponseStatusException.class, () -> billService.createBill(req));
    }

    @Test
    void testGetBillById_Found() {
        when(billRepository.findById("bill-1")).thenReturn(Optional.of(bill));
        BillResponseDTO result = billService.getBillById("bill-1");
        assertEquals("cust-1", result.getCustomerId());
    }

    @Test
    void testGetBillById_NotFound() {
        when(billRepository.findById("bill-1")).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> billService.getBillById("bill-1"));
    }

    @Test
    void testGetAllBills_Filtering() {
        Bill bill2 = new Bill();
        bill2.setCustomerId("cust-2");
        bill2.setServiceName("VEHICLE_RENTAL");
        bill2.setStatus(1);

        when(billRepository.findAll()).thenReturn(Arrays.asList(bill, bill2));

        List<BillResponseDTO> result = billService.getAllBills("cust-1", "FLIGHT", 0);
        assertEquals(1, result.size());
    }

    @Test
    void testGetBillsByCustomer_Sorting() {
        Bill bill2 = new Bill();
        bill2.setCustomerId("cust-1");
        bill2.setServiceName("ACCOMMODATION");
        bill2.setStatus(0);
        bill2.setCreatedAt(LocalDateTime.now().minusDays(1));

        when(billRepository.findByCustomerId("cust-1")).thenReturn(Arrays.asList(bill, bill2));

        List<BillResponseDTO> result = billService.getBillsByCustomer("cust-1", 0, "createdAt,desc");
        assertEquals(2, result.size());
    }

    @Test
    void testGetBillsByService_Filtering() {
        when(billRepository.findByServiceName("FLIGHT")).thenReturn(Arrays.asList(bill));
        List<BillResponseDTO> result = billService.getBillsByService("FLIGHT", 0, "cust-1");
        assertEquals(1, result.size());
    }

    @Test
    void testPayBill_SuccessWithCoupon() {
        PayBillRequestDTO req = new PayBillRequestDTO();
        req.setCouponCode("DISC10");

        ProfileResponseDTO profile = new ProfileResponseDTO();
        profile.setId("cust-1");
        profile.setSaldo(2000L);

        UseCouponResponseDTO coupon = new UseCouponResponseDTO();
        coupon.setIsValid(true);
        coupon.setPercentOff(10);

        when(billRepository.findById("bill-1")).thenReturn(Optional.of(bill));
        when(profileExternalService.getUserProfile(anyString())).thenReturn(profile);
        when(loyaltyExternalService.redeemCoupon(eq("cust-1"), eq("DISC10"))).thenReturn(coupon);
        when(billRepository.save(any())).thenReturn(bill);

        BillResponseDTO result = billService.payBill("bill-1", req, "token");
        assertEquals(1, result.getStatus());
        verify(loyaltyExternalService).addLoyaltyPoints(eq("cust-1"), anyLong());
    }

    @Test
    void testPayBill_InvalidCoupon_ThrowsException() {
        PayBillRequestDTO req = new PayBillRequestDTO();
        req.setCouponCode("BAD");

        ProfileResponseDTO profile = new ProfileResponseDTO();
        profile.setId("cust-1");
        profile.setSaldo(2000L);

        UseCouponResponseDTO coupon = new UseCouponResponseDTO();
        coupon.setIsValid(false);
        coupon.setMessage("Invalid");

        when(billRepository.findById("bill-1")).thenReturn(Optional.of(bill));
        when(profileExternalService.getUserProfile(anyString())).thenReturn(profile);
        when(loyaltyExternalService.redeemCoupon(eq("cust-1"), eq("BAD"))).thenReturn(coupon);

        assertThrows(RuntimeException.class, () -> billService.payBill("bill-1", req, "token"));
    }

    @Test
    void testPayBill_InsufficientBalance_ThrowsException() {
        ProfileResponseDTO profile = new ProfileResponseDTO();
        profile.setId("cust-1");
        profile.setSaldo(500L);

        when(billRepository.findById("bill-1")).thenReturn(Optional.of(bill));
        when(profileExternalService.getUserProfile(anyString())).thenReturn(profile);

        assertThrows(RuntimeException.class, () -> billService.payBill("bill-1", null, "token"));
    }

    @Test
    void testPayBill_UnauthorizedCustomer_ThrowsException() {
        ProfileResponseDTO profile = new ProfileResponseDTO();
        profile.setId("other");
        profile.setSaldo(2000L);

        when(billRepository.findById("bill-1")).thenReturn(Optional.of(bill));
        when(profileExternalService.getUserProfile(anyString())).thenReturn(profile);

        assertThrows(RuntimeException.class, () -> billService.payBill("bill-1", null, "token"));
    }

    @Test
    void testUpdateBillAmount_Success() {
        when(billRepository.findByServiceNameAndServiceReferenceId("FLIGHT", "ref-1")).thenReturn(Optional.of(bill));
        billService.updateBillAmount("FLIGHT", "ref-1", 2000L);
        assertEquals(2000L, bill.getAmount());
    }

    @Test
    void testUpdateBillAmount_NotFound() {
        when(billRepository.findByServiceNameAndServiceReferenceId("FLIGHT", "ref-1")).thenReturn(Optional.empty());
        assertThrows(ResponseStatusException.class, () -> billService.updateBillAmount("FLIGHT", "ref-1", 2000L));
    }

    // @Test
    // void testSendCallbackToService_Flight() {
    //     billService.payBill("bill-1", null, "token"); // indirectly calls sendCallback
    //     // just ensure no exception thrown
    // }
}
