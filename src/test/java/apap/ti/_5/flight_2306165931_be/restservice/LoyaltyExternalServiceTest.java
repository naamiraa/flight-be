// package apap.ti._5.flight_2306165931_be.restservice;

// import apap.ti._5.flight_2306165931_be.restdto.external.loyalty.AddLoyaltyPointsRequestDTO;
// import apap.ti._5.flight_2306165931_be.restdto.external.loyalty.UseCouponRequestDTO;
// import apap.ti._5.flight_2306165931_be.restdto.external.loyalty.UseCouponResponseDTO;
// import apap.ti._5.flight_2306165931_be.restdto.response.BaseResponseDTO;
// import apap.ti._5.flight_2306165931_be.restservice.external.LoyaltyExternalService;

// import org.junit.jupiter.api.BeforeEach;
// import org.junit.jupiter.api.Test;
// import org.junit.jupiter.api.extension.ExtendWith;
// import org.mockito.InjectMocks;
// import org.mockito.Mock;
// import org.mockito.junit.jupiter.MockitoExtension;
// import org.springframework.core.ParameterizedTypeReference;
// import org.springframework.http.*;
// import org.springframework.test.util.ReflectionTestUtils;
// import org.springframework.web.client.RestClientException;
// import org.springframework.web.client.RestTemplate;

// import static org.junit.jupiter.api.Assertions.*;
// import static org.mockito.ArgumentMatchers.*;
// import static org.mockito.Mockito.*;

// @ExtendWith(MockitoExtension.class)
// class LoyaltyExternalServiceTest {

//     @Mock
//     private RestTemplate restTemplate;

//     @InjectMocks
//     private LoyaltyExternalService loyaltyService;

//     private final String LOYALTY_BASE_URL = "http://localhost:8080/api";
//     private final String LOYALTY_API_KEY = "test-api-key";

//     @BeforeEach
//     void setUp() {
//         ReflectionTestUtils.setField(loyaltyService, "LOYALTY_BASE_URL", LOYALTY_BASE_URL);
//         ReflectionTestUtils.setField(loyaltyService, "loyaltyApiKey", LOYALTY_API_KEY);
//     }

//     @Test
//     void testRedeemCoupon_ValidCoupon_ReturnsSuccess() {
//         // Arrange
//         String customerId = "user-123";
//         String couponCode = "DISCOUNT10";
        
//         UseCouponResponseDTO mockResponse = new UseCouponResponseDTO(
//                 couponCode, "coupon-id", 10.0, true, "Success"
//         );
        
//         BaseResponseDTO<UseCouponResponseDTO> baseResponse = new BaseResponseDTO<>();
//         baseResponse.setData(mockResponse);

//         ResponseEntity<BaseResponseDTO<UseCouponResponseDTO>> responseEntity = 
//                 ResponseEntity.ok(baseResponse);

//         when(restTemplate.exchange(
//                 anyString(),
//                 eq(HttpMethod.POST),
//                 any(HttpEntity.class),
//                 any(ParameterizedTypeReference.class)
//         )).thenReturn(responseEntity);

//         // Act
//         UseCouponResponseDTO result = loyaltyService.redeemCoupon(customerId, couponCode);

//         // Assert
//         assertNotNull(result);
//         assertTrue(result.getIsValid());
//         assertEquals(couponCode, result.getCouponCode());
//         assertEquals(10.0, result.getPercentOff());
//         verify(restTemplate, times(1)).exchange(
//                 anyString(),
//                 eq(HttpMethod.POST),
//                 any(HttpEntity.class),
//                 any(ParameterizedTypeReference.class)
//         );
//     }

//     @Test
//     void testRedeemCoupon_InvalidCoupon_ReturnsInvalid() {
//         // Arrange
//         String customerId = "user-123";
//         String couponCode = "INVALID";
        
//         UseCouponResponseDTO mockResponse = new UseCouponResponseDTO(
//                 couponCode, null, 0, false, "Coupon not found"
//         );
        
//         BaseResponseDTO<UseCouponResponseDTO> baseResponse = new BaseResponseDTO<>();
//         baseResponse.setData(mockResponse);

//         ResponseEntity<BaseResponseDTO<UseCouponResponseDTO>> responseEntity = 
//                 ResponseEntity.ok(baseResponse);

//         when(restTemplate.exchange(
//                 anyString(),
//                 eq(HttpMethod.POST),
//                 any(HttpEntity.class),
//                 any(ParameterizedTypeReference.class)
//         )).thenReturn(responseEntity);

//         // Act
//         UseCouponResponseDTO result = loyaltyService.redeemCoupon(customerId, couponCode);

//         // Assert
//         assertNotNull(result);
//         assertFalse(result.getIsValid());
//         assertEquals("Coupon not found", result.getMessage());
//     }

//     @Test
//     void testRedeemCoupon_ServiceThrowsException_ReturnsErrorResponse() {
//         // Arrange
//         String customerId = "user-123";
//         String couponCode = "TEST";

//         when(restTemplate.exchange(
//                 anyString(),
//                 eq(HttpMethod.POST),
//                 any(HttpEntity.class),
//                 any(ParameterizedTypeReference.class)
//         )).thenThrow(new RestClientException("Connection failed"));

//         // Act
//         UseCouponResponseDTO result = loyaltyService.redeemCoupon(customerId, couponCode);

//         // Assert
//         assertNotNull(result);
//         assertFalse(result.getIsValid());
//         assertEquals("Error contacting loyalty service", result.getMessage());
//     }

//     @Test
//     void testRedeemCoupon_NullResponseBody_ReturnsErrorResponse() {
//         // Arrange
//         String customerId = "user-123";
//         String couponCode = "TEST";

//         ResponseEntity<BaseResponseDTO<UseCouponResponseDTO>> responseEntity = 
//                 ResponseEntity.ok(null);

//         when(restTemplate.exchange(
//                 anyString(),
//                 eq(HttpMethod.POST),
//                 any(HttpEntity.class),
//                 any(ParameterizedTypeReference.class)
//         )).thenReturn(responseEntity);

//         // Act
//         UseCouponResponseDTO result = loyaltyService.redeemCoupon(customerId, couponCode);

//         // Assert
//         assertNotNull(result);
//         assertFalse(result.getIsValid());
//         assertEquals("Unknown error", result.getMessage());
//     }

//     @Test
//     void testRedeemCoupon_NullData_ReturnsErrorResponse() {
//         // Arrange
//         String customerId = "user-123";
//         String couponCode = "TEST";

//         BaseResponseDTO<UseCouponResponseDTO> baseResponse = new BaseResponseDTO<>();
//         baseResponse.setData(null);

//         ResponseEntity<BaseResponseDTO<UseCouponResponseDTO>> responseEntity = 
//                 ResponseEntity.ok(baseResponse);

//         when(restTemplate.exchange(
//                 anyString(),
//                 eq(HttpMethod.POST),
//                 any(HttpEntity.class),
//                 any(ParameterizedTypeReference.class)
//         )).thenReturn(responseEntity);

//         // Act
//         UseCouponResponseDTO result = loyaltyService.redeemCoupon(customerId, couponCode);

//         // Assert
//         assertNotNull(result);
//         assertFalse(result.getIsValid());
//         assertEquals("Unknown error", result.getMessage());
//     }

//     @Test
//     void testAddLoyaltyPoints_ValidTransaction_Success() {
//         // Arrange
//         String customerId = "user-123";
//         long amountTransaction = 5000L;

//         when(restTemplate.exchange(
//                 anyString(),
//                 eq(HttpMethod.POST),
//                 any(HttpEntity.class),
//                 eq(Object.class)
//         )).thenReturn(ResponseEntity.ok(null));

//         // Act
//         loyaltyService.addLoyaltyPoints(customerId, amountTransaction);

//         // Assert
//         verify(restTemplate, times(1)).exchange(
//                 anyString(),
//                 eq(HttpMethod.POST),
//                 any(HttpEntity.class),
//                 eq(Object.class)
//         );
//     }

//     @Test
//     void testAddLoyaltyPoints_SmallTransaction_NoPointsAdded() {
//         // Arrange
//         String customerId = "user-123";
//         long amountTransaction = 500L; // Less than 1000, so 0 points

//         // Act
//         loyaltyService.addLoyaltyPoints(customerId, amountTransaction);

//         // Assert
//         verify(restTemplate, never()).exchange(
//                 anyString(),
//                 any(HttpMethod.class),
//                 any(HttpEntity.class),
//                 any(Class.class)
//         );
//     }

//     @Test
//     void testAddLoyaltyPoints_ZeroTransaction_NoPointsAdded() {
//         // Arrange
//         String customerId = "user-123";
//         long amountTransaction = 0L;

//         // Act
//         loyaltyService.addLoyaltyPoints(customerId, amountTransaction);

//         // Assert
//         verify(restTemplate, never()).exchange(
//                 anyString(),
//                 any(HttpMethod.class),
//                 any(HttpEntity.class),
//                 any(Class.class)
//         );
//     }

//     @Test
//     void testAddLoyaltyPoints_ExactThreshold_AddsOnePoint() {
//         // Arrange
//         String customerId = "user-123";
//         long amountTransaction = 1000L;

//         when(restTemplate.exchange(
//                 anyString(),
//                 eq(HttpMethod.POST),
//                 any(HttpEntity.class),
//                 eq(Object.class)
//         )).thenReturn(ResponseEntity.ok(null));

//         // Act
//         loyaltyService.addLoyaltyPoints(customerId, amountTransaction);

//         // Assert
//         verify(restTemplate, times(1)).exchange(
//                 anyString(),
//                 eq(HttpMethod.POST),
//                 any(HttpEntity.class),
//                 eq(Object.class)
//         );
//     }

//     @Test
//     void testAddLoyaltyPoints_LargeTransaction_AddsMultiplePoints() {
//         // Arrange
//         String customerId = "user-123";
//         long amountTransaction = 10000L; // Should add 10 points

//         when(restTemplate.exchange(
//                 anyString(),
//                 eq(HttpMethod.POST),
//                 any(HttpEntity.class),
//                 eq(Object.class)
//         )).thenReturn(ResponseEntity.ok(null));

//         // Act
//         loyaltyService.addLoyaltyPoints(customerId, amountTransaction);

//         // Assert
//         verify(restTemplate, times(1)).exchange(
//                 anyString(),
//                 eq(HttpMethod.POST),
//                 any(HttpEntity.class),
//                 eq(Object.class)
//         );
//     }

//     @Test
//     void testAddLoyaltyPoints_ServiceThrowsException_HandlesGracefully() {
//         // Arrange
//         String customerId = "user-123";
//         long amountTransaction = 5000L;

//         when(restTemplate.exchange(
//                 anyString(),
//                 eq(HttpMethod.POST),
//                 any(HttpEntity.class),
//                 eq(Object.class)
//         )).thenThrow(new RestClientException("Connection failed"));

//         // Act - Should not throw exception
//         assertDoesNotThrow(() -> 
//             loyaltyService.addLoyaltyPoints(customerId, amountTransaction)
//         );

//         // Assert
//         verify(restTemplate, times(1)).exchange(
//                 anyString(),
//                 eq(HttpMethod.POST),
//                 any(HttpEntity.class),
//                 eq(Object.class)
//         );
//     }
// }