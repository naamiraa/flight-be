package apap.ti._5.flight_2306165931_be.restdto.external;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UpdateProfileRequestDTO {
    private String id;
    private String username;
    private String name;
    private String email;
    private Long saldo; 
    // private Boolean gender;
}