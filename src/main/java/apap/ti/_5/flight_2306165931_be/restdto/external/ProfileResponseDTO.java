package apap.ti._5.flight_2306165931_be.restdto.external;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProfileResponseDTO {
    private String id;
    private String username;
    private String name;
    private String email;
    private String role;
    private Long saldo;
}