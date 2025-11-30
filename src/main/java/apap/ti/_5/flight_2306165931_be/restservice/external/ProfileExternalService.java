package apap.ti._5.flight_2306165931_be.restservice.external;

import apap.ti._5.flight_2306165931_be.restdto.external.ProfileResponseDTO;
import apap.ti._5.flight_2306165931_be.restdto.external.UpdateProfileRequestDTO; 
import apap.ti._5.flight_2306165931_be.restdto.response.BaseResponseDTO;
import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
@RequiredArgsConstructor
public class ProfileExternalService {

    private final RestTemplate restTemplate;

    // private final String PROFILE_BASE_URL = "https://acc-be.beel.my.id/api";

    @Value("${EXTERNAL_ACCOMMODATION_URL}") 
    private String accommodationBaseUrl;

    public ProfileResponseDTO getUserProfile(String token) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(token); 
            HttpEntity<String> entity = new HttpEntity<>(headers);
            final String profileAuthMeUrl = accommodationBaseUrl + "/auth/me";
            ResponseEntity<BaseResponseDTO<ProfileResponseDTO>> response = restTemplate.exchange(
                    profileAuthMeUrl,
                    HttpMethod.GET,
                    entity,
                    new ParameterizedTypeReference<BaseResponseDTO<ProfileResponseDTO>>() {}
            );

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                return response.getBody().getData();
            }
        } catch (Exception e) {
            System.err.println("Gagal ambil saldo user: " + e.getMessage());
            throw new RuntimeException("Gagal terhubung ke layanan Profile untuk cek saldo.");
        }
        return null;
    }

    public void updateUserBalance(String token, String userId, Long newBalance, ProfileResponseDTO currentProfile) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(token);
            headers.setContentType(MediaType.APPLICATION_JSON);

            UpdateProfileRequestDTO request = UpdateProfileRequestDTO.builder()
                    .id(userId)
                    .username(currentProfile.getUsername())
                    .name(currentProfile.getName())
                    .email(currentProfile.getEmail())
                    .saldo(newBalance) 
                    // .gender(currentProfile.getGender())
                    .build();

            HttpEntity<UpdateProfileRequestDTO> entity = new HttpEntity<>(request, headers);

            // hit api buat update
            final String updateBalanceUrl = accommodationBaseUrl + "/profile/update/saldo";
            restTemplate.exchange(
                    updateBalanceUrl,
                    HttpMethod.PUT,
                    entity,
                    Object.class
            );
            
        } catch (Exception e) {
            throw new RuntimeException("Gagal memotong saldo user: " + e.getMessage());
        }
    }
}