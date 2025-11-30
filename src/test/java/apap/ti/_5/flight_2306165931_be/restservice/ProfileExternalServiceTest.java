package apap.ti._5.flight_2306165931_be.restservice;

import apap.ti._5.flight_2306165931_be.restdto.external.ProfileResponseDTO;
import apap.ti._5.flight_2306165931_be.restdto.external.UpdateProfileRequestDTO;
import apap.ti._5.flight_2306165931_be.restdto.response.BaseResponseDTO;
import apap.ti._5.flight_2306165931_be.restservice.external.ProfileExternalService;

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
class ProfileExternalServiceTest {

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private ProfileExternalService profileService;

    private ProfileResponseDTO profile;

    @BeforeEach
    void setUp() {
        // profileService.accommodationBaseUrl = "http://dummy-profile";
        profile = new ProfileResponseDTO();
        profile.setId("cust-1");
        profile.setUsername("user1");
        profile.setName("Test User");
        profile.setEmail("test@example.com");
        profile.setSaldo(1000L);
    }

    @Test
    void testGetUserProfile_Success() {
        BaseResponseDTO<ProfileResponseDTO> baseResponse = new BaseResponseDTO<>();
        baseResponse.setData(profile);

        ResponseEntity<BaseResponseDTO<ProfileResponseDTO>> responseEntity =
                new ResponseEntity<>(baseResponse, HttpStatus.OK);

        when(restTemplate.exchange(
                anyString(),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                any(ParameterizedTypeReference.class))
        ).thenReturn(responseEntity);

        ProfileResponseDTO result = profileService.getUserProfile("token");
        assertNotNull(result);
        assertEquals("cust-1", result.getId());
    }

    @Test
    void testGetUserProfile_BodyNull_ReturnsNull() {
        ResponseEntity<BaseResponseDTO<ProfileResponseDTO>> responseEntity =
                new ResponseEntity<>(null, HttpStatus.OK);

        when(restTemplate.exchange(anyString(), eq(HttpMethod.GET), any(HttpEntity.class), any(ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        ProfileResponseDTO result = profileService.getUserProfile("token");
        assertNull(result);
    }

    @Test
    void testGetUserProfile_Exception_ThrowsRuntimeException() {
        when(restTemplate.exchange(anyString(), eq(HttpMethod.GET), any(HttpEntity.class), any(ParameterizedTypeReference.class)))
                .thenThrow(new RuntimeException("Service down"));

        RuntimeException ex = assertThrows(RuntimeException.class, () -> profileService.getUserProfile("token"));
        assertTrue(ex.getMessage().contains("Gagal terhubung"));
    }

    @Test
    void testUpdateUserBalance_Success() {
        when(restTemplate.exchange(anyString(), eq(HttpMethod.PUT), any(HttpEntity.class), eq(Object.class)))
                .thenReturn(new ResponseEntity<>(HttpStatus.OK));

        assertDoesNotThrow(() -> profileService.updateUserBalance("token", "cust-1", 2000L, profile));
        verify(restTemplate, times(1)).exchange(anyString(), eq(HttpMethod.PUT), any(HttpEntity.class), eq(Object.class));
    }

    @Test
    void testUpdateUserBalance_Exception_ThrowsRuntimeException() {
        when(restTemplate.exchange(anyString(), eq(HttpMethod.PUT), any(HttpEntity.class), eq(Object.class)))
                .thenThrow(new RuntimeException("Service down"));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> profileService.updateUserBalance("token", "cust-1", 2000L, profile));
        assertTrue(ex.getMessage().contains("Gagal memotong saldo"));
    }
}
