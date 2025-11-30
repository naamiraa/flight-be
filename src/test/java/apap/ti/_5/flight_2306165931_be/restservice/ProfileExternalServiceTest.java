// package apap.ti._5.flight_2306165931_be.restservice;

// import apap.ti._5.flight_2306165931_be.restdto.external.ProfileResponseDTO;
// import apap.ti._5.flight_2306165931_be.restdto.external.UpdateProfileRequestDTO;
// import apap.ti._5.flight_2306165931_be.restdto.response.BaseResponseDTO;
// import apap.ti._5.flight_2306165931_be.restservice.external.ProfileExternalService;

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
// class ProfileExternalServiceTest {

//     @Mock
//     private RestTemplate restTemplate;

//     @InjectMocks
//     private ProfileExternalService profileService;

//     private final String ACCOMMODATION_BASE_URL = "http://localhost:8080/api";
//     private ProfileResponseDTO mockProfile;
//     private String token;

//     @BeforeEach
//     void setUp() {
//         ReflectionTestUtils.setField(profileService, "accommodationBaseUrl", ACCOMMODATION_BASE_URL);
        
//         token = "test-token";
        
//         mockProfile = ProfileResponseDTO.builder()
//                 .id("user-123")
//                 .username("testuser")
//                 .name("Test User")
//                 .email("test@example.com")
//                 .saldo(100000L)
//                 .build();
//     }

//     @Test
//     void testGetUserProfile_ValidToken_ReturnsProfile() {
//         // Arrange
//         BaseResponseDTO<ProfileResponseDTO> baseResponse = new BaseResponseDTO<>();
//         baseResponse.setData(mockProfile);

//         ResponseEntity<BaseResponseDTO<ProfileResponseDTO>> responseEntity = 
//                 ResponseEntity.ok(baseResponse);

//         when(restTemplate.exchange(
//                 anyString(),
//                 eq(HttpMethod.GET),
//                 any(HttpEntity.class),
//                 any(ParameterizedTypeReference.class)
//         )).thenReturn(responseEntity);

//         // Act
//         ProfileResponseDTO result = profileService.getUserProfile(token);

//         // Assert
//         assertNotNull(result);
//         assertEquals("user-123", result.getId());
//         assertEquals("testuser", result.getUsername());
//         assertEquals("Test User", result.getName());
//         assertEquals("test@example.com", result.getEmail());
//         assertEquals(100000L, result.getSaldo());
//         verify(restTemplate, times(1)).exchange(
//                 anyString(),
//                 eq(HttpMethod.GET),
//                 any(HttpEntity.class),
//                 any(ParameterizedTypeReference.class)
//         );
//     }

//     @Test
//     void testGetUserProfile_InvalidToken_ThrowsException() {
//         // Arrange
//         when(restTemplate.exchange(
//                 anyString(),
//                 eq(HttpMethod.GET),
//                 any(HttpEntity.class),
//                 any(ParameterizedTypeReference.class)
//         )).thenThrow(new RestClientException("Unauthorized"));

//         // Act & Assert
//         RuntimeException exception = assertThrows(RuntimeException.class,
//                 () -> profileService.getUserProfile(token));
        
//         assertEquals("Gagal terhubung ke layanan Profile untuk cek saldo.", exception.getMessage());
//     }

//     @Test
//     void testGetUserProfile_NullResponseBody_ReturnsNull() {
//         // Arrange
//         ResponseEntity<BaseResponseDTO<ProfileResponseDTO>> responseEntity = 
//                 ResponseEntity.ok(null);

//         when(restTemplate.exchange(
//                 anyString(),
//                 eq(HttpMethod.GET),
//                 any(HttpEntity.class),
//                 any(ParameterizedTypeReference.class)
//         )).thenReturn(responseEntity);

//         // Act
//         ProfileResponseDTO result = profileService.getUserProfile(token);

//         // Assert
//         assertNull(result);
//     }

//     @Test
//     void testGetUserProfile_NotOkStatus_ReturnsNull() {
//         // Arrange
//         ResponseEntity<BaseResponseDTO<ProfileResponseDTO>> responseEntity = 
//                 ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);

//         when(restTemplate.exchange(
//                 anyString(),
//                 eq(HttpMethod.GET),
//                 any(HttpEntity.class),
//                 any(ParameterizedTypeReference.class)
//         )).thenReturn(responseEntity);

//         // Act
//         ProfileResponseDTO result = profileService.getUserProfile(token);

//         // Assert
//         assertNull(result);
//     }

//     @Test
//     void testUpdateUserBalance_ValidRequest_Success() {
//         // Arrange
//         String userId = "user-123";
//         Long newBalance = 50000L;

//         when(restTemplate.exchange(
//                 anyString(),
//                 eq(HttpMethod.PUT),
//                 any(HttpEntity.class),
//                 eq(Object.class)
//         )).thenReturn(ResponseEntity.ok(null));

//         // Act
//         assertDoesNotThrow(() -> 
//             profileService.updateUserBalance(token, userId, newBalance, mockProfile)
//         );

//         // Assert
//         verify(restTemplate, times(1)).exchange(
//                 anyString(),
//                 eq(HttpMethod.PUT),
//                 any(HttpEntity.class),
//                 eq(Object.class)
//         );
//     }

//     @Test
//     void testUpdateUserBalance_ServiceThrowsException_ThrowsRuntimeException() {
//         // Arrange
//         String userId = "user-123";
//         Long newBalance = 50000L;

//         when(restTemplate.exchange(
//                 anyString(),
//                 eq(HttpMethod.PUT),
//                 any(HttpEntity.class),
//                 eq(Object.class)
//         )).thenThrow(new RestClientException("Connection failed"));

//         // Act & Assert
//         RuntimeException exception = assertThrows(RuntimeException.class,
//                 () -> profileService.updateUserBalance(token, userId, newBalance, mockProfile));
        
//         assertTrue(exception.getMessage().contains("Gagal memotong saldo user"));
//     }

//     @Test
//     void testUpdateUserBalance_VerifyRequestBody() {
//         // Arrange
//         String userId = "user-123";
//         Long newBalance = 75000L;

//         when(restTemplate.exchange(
//                 anyString(),
//                 eq(HttpMethod.PUT),
//                 any(HttpEntity.class),
//                 eq(Object.class)
//         )).thenReturn(ResponseEntity.ok(null));

//         // Act
//         profileService.updateUserBalance(token, userId, newBalance, mockProfile);

//         // Assert
//         verify(restTemplate, times(1)).exchange(
//                 eq(ACCOMMODATION_BASE_URL + "/profile/update/saldo"),
//                 eq(HttpMethod.PUT),
//                 argThat(entity -> {
//                     HttpEntity<UpdateProfileRequestDTO> httpEntity = (HttpEntity<UpdateProfileRequestDTO>) entity;
//                     UpdateProfileRequestDTO body = httpEntity.getBody();
//                     return body != null 
//                             && body.getId().equals(userId)
//                             && body.getSaldo().equals(newBalance)
//                             && body.getUsername().equals(mockProfile.getUsername())
//                             && body.getName().equals(mockProfile.getName())
//                             && body.getEmail().equals(mockProfile.getEmail());
//                 }),
//                 eq(Object.class)
//         );
//     }

//     @Test
//     void testUpdateUserBalance_ZeroBalance_Success() {
//         // Arrange
//         String userId = "user-123";
//         Long newBalance = 0L;

//         when(restTemplate.exchange(
//                 anyString(),
//                 eq(HttpMethod.PUT),
//                 any(HttpEntity.class),
//                 eq(Object.class)
//         )).thenReturn(ResponseEntity.ok(null));

//         // Act
//         assertDoesNotThrow(() -> 
//             profileService.updateUserBalance(token, userId, newBalance, mockProfile)
//         );

//         // Assert
//         verify(restTemplate, times(1)).exchange(
//                 anyString(),
//                 eq(HttpMethod.PUT),
//                 any(HttpEntity.class),
//                 eq(Object.class)
//         );
//     }

//     @Test
//     void testUpdateUserBalance_LargeBalance_Success() {
//         // Arrange
//         String userId = "user-123";
//         Long newBalance = 999999999L;

//         when(restTemplate.exchange(
//                 anyString(),
//                 eq(HttpMethod.PUT),
//                 any(HttpEntity.class),
//                 eq(Object.class)
//         )).thenReturn(ResponseEntity.ok(null));

//         // Act
//         assertDoesNotThrow(() -> 
//             profileService.updateUserBalance(token, userId, newBalance, mockProfile)
//         );

//         // Assert
//         verify(restTemplate, times(1)).exchange(
//                 anyString(),
//                 eq(HttpMethod.PUT),
//                 any(HttpEntity.class),
//                 eq(Object.class)
//         );
//     }
// }