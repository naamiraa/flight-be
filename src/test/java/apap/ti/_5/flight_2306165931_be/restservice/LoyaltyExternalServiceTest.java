package apap.ti._5.flight_2306165931_be.restservice;

import apap.ti._5.flight_2306165931_be.restdto.external.loyalty.AddLoyaltyPointsRequestDTO;
import apap.ti._5.flight_2306165931_be.restdto.external.loyalty.UseCouponRequestDTO;
import apap.ti._5.flight_2306165931_be.restdto.external.loyalty.UseCouponResponseDTO;
import apap.ti._5.flight_2306165931_be.restdto.response.BaseResponseDTO;
import apap.ti._5.flight_2306165931_be.restservice.external.LoyaltyExternalService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LoyaltyExternalServiceTest {

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private LoyaltyExternalService loyaltyService;

    @BeforeEach
    void setUp() {
        // inject dummy values ke field @Value
        // loyaltyService.LOYALTY_BASE_URL = "http://dummy-loyalty";
        // loyaltyService.loyaltyApiKey = "test-key";
    }

    @Test
    void testRedeemCoupon_Success() {
        UseCouponResponseDTO couponResponse = new UseCouponResponseDTO("CODE123", "cust-1", 10, true, "OK");
        BaseResponseDTO<UseCouponResponseDTO> baseResponse = new BaseResponseDTO<>();
        baseResponse.setData(couponResponse);

        ResponseEntity<BaseResponseDTO<UseCouponResponseDTO>> responseEntity =
                new ResponseEntity<>(baseResponse, HttpStatus.OK);

        when(restTemplate.exchange(
                anyString(),
                eq(HttpMethod.POST),
                any(HttpEntity.class),
                any(ParameterizedTypeReference.class))
        ).thenReturn(responseEntity);

        UseCouponResponseDTO result = loyaltyService.redeemCoupon("cust-1", "CODE123");

        assertTrue(result.getIsValid());
        assertEquals("CODE123", result.getCouponCode());
    }

    @Test
    void testRedeemCoupon_BodyNull_ReturnsUnknownError() {
        ResponseEntity<BaseResponseDTO<UseCouponResponseDTO>> responseEntity =
                new ResponseEntity<>(null, HttpStatus.OK);

        when(restTemplate.exchange(anyString(), eq(HttpMethod.POST), any(HttpEntity.class), any(ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        UseCouponResponseDTO result = loyaltyService.redeemCoupon("cust-1", "CODE123");

        assertFalse(result.getIsValid());
        assertEquals("Unknown error", result.getMessage());
    }

    @Test
    void testRedeemCoupon_DataNull_ReturnsUnknownError() {
        BaseResponseDTO<UseCouponResponseDTO> baseResponse = new BaseResponseDTO<>();
        baseResponse.setData(null);

        ResponseEntity<BaseResponseDTO<UseCouponResponseDTO>> responseEntity =
                new ResponseEntity<>(baseResponse, HttpStatus.OK);

        when(restTemplate.exchange(anyString(), eq(HttpMethod.POST), any(HttpEntity.class), any(ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        UseCouponResponseDTO result = loyaltyService.redeemCoupon("cust-1", "CODE123");

        assertFalse(result.getIsValid());
        assertEquals("Unknown error", result.getMessage());
    }

    @Test
    void testRedeemCoupon_Exception_ReturnsErrorContacting() {
        when(restTemplate.exchange(anyString(), eq(HttpMethod.POST), any(HttpEntity.class), any(ParameterizedTypeReference.class)))
                .thenThrow(new RuntimeException("Service down"));

        UseCouponResponseDTO result = loyaltyService.redeemCoupon("cust-1", "CODE123");

        assertFalse(result.getIsValid());
        assertEquals("Error contacting loyalty service", result.getMessage());
    }

    @Test
    void testAddLoyaltyPoints_Success() {
        when(restTemplate.exchange(anyString(), eq(HttpMethod.POST), any(HttpEntity.class), eq(Object.class)))
                .thenReturn(new ResponseEntity<>(HttpStatus.OK));

        loyaltyService.addLoyaltyPoints("cust-1", 5000L);

        verify(restTemplate, times(1)).exchange(anyString(), eq(HttpMethod.POST), any(HttpEntity.class), eq(Object.class));
    }

    @Test
    void testAddLoyaltyPoints_AmountTooSmall_NoCall() {
        loyaltyService.addLoyaltyPoints("cust-1", 500L);
        verify(restTemplate, never()).exchange(anyString(), any(), any(), any(Class.class));
    }

    @Test
    void testAddLoyaltyPoints_ExceptionHandled() {
        when(restTemplate.exchange(anyString(), eq(HttpMethod.POST), any(HttpEntity.class), eq(Object.class)))
                .thenThrow(new RuntimeException("Service down"));

        // tidak throw ke luar, hanya log error
        loyaltyService.addLoyaltyPoints("cust-1", 5000L);

        verify(restTemplate, times(1)).exchange(anyString(), eq(HttpMethod.POST), any(HttpEntity.class), eq(Object.class));
    }
}
