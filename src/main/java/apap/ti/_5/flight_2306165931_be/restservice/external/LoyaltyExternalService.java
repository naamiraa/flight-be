package apap.ti._5.flight_2306165931_be.restservice.external;

import apap.ti._5.flight_2306165931_be.restdto.external.loyalty.AddLoyaltyPointsRequestDTO;
import apap.ti._5.flight_2306165931_be.restdto.external.loyalty.UseCouponRequestDTO;
import apap.ti._5.flight_2306165931_be.restdto.external.loyalty.UseCouponResponseDTO;
import apap.ti._5.flight_2306165931_be.restdto.response.BaseResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;

@Service
@RequiredArgsConstructor
public class LoyaltyExternalService {

    private final RestTemplate restTemplate;

    @Value("${external.loyalty-url}") 
    private String LOYALTY_BASE_URL;

    @Value("${loyalty.api.key}")
    private String loyaltyApiKey;

    public UseCouponResponseDTO redeemCoupon(String customerId, String couponCode) {
        try {
            String url = LOYALTY_BASE_URL + "/coupons/use";
            
            UseCouponRequestDTO request = new UseCouponRequestDTO(customerId, couponCode);
            
            HttpHeaders headers = new HttpHeaders();
            headers.set("API-KEY", loyaltyApiKey); 
            
            HttpEntity<UseCouponRequestDTO> entity = new HttpEntity<>(request, headers);
            
            ResponseEntity<BaseResponseDTO<UseCouponResponseDTO>> response = restTemplate.exchange(
                url,
                HttpMethod.POST,
                entity,
                new ParameterizedTypeReference<BaseResponseDTO<UseCouponResponseDTO>>() {}
            );

            if (response.getBody() != null && response.getBody().getData() != null) {
                return response.getBody().getData();
            }
        } catch (Exception e) {
            System.err.println("Gagal redeem kupon ke Loyalty Service: " + e.getMessage());
            return new UseCouponResponseDTO(couponCode, null, 0, false, "Error contacting loyalty service");
        }
        return new UseCouponResponseDTO(couponCode, null, 0, false, "Unknown error");
    }

    public void addLoyaltyPoints(String customerId, long amountTransaction) {
        try {
            String url = LOYALTY_BASE_URL + "/points/add";
            
            int pointsToAdd = (int) (amountTransaction / 1000); 

            if (pointsToAdd <= 0) {
                System.out.println("Transaksi terlalu kecil (" + amountTransaction + "), tidak dapat poin.");
                return;
            }
            
            AddLoyaltyPointsRequestDTO request = new AddLoyaltyPointsRequestDTO(customerId, pointsToAdd);

            HttpHeaders headers = new HttpHeaders();
            headers.set("API-KEY", loyaltyApiKey);

            HttpEntity<AddLoyaltyPointsRequestDTO> entity = new HttpEntity<>(request, headers);

            restTemplate.exchange(url, HttpMethod.POST, entity, Object.class);
            
            System.out.println("Loyalty points added successfully for " + customerId);
            
        } catch (Exception e) {
            System.err.println("Gagal menambahkan poin loyalty: " + e.getMessage());
        }
    }
}