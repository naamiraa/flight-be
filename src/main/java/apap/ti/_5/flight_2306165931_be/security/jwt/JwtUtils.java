package apap.ti._5.flight_2306165931_be.security.jwt;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import java.util.Base64;
import java.util.Map;

@Component
public class JwtUtils {
    private static final Logger logger = LoggerFactory.getLogger(JwtUtils.class);
    private final ObjectMapper objectMapper = new ObjectMapper();

    public Map<String, Object> parseTokenPayload(String token) {
        try {
            String[] chunks = token.split("\\.");
            if (chunks.length < 2) return null;
            
            Base64.Decoder decoder = Base64.getUrlDecoder();
            String payload = new String(decoder.decode(chunks[1]));
            
            return objectMapper.readValue(payload, Map.class);
        } catch (Exception e) {
            logger.error("Gagal parsing token: {}", e.getMessage());
            return null;
        }
    }

    public String getRoleFromToken(String token) {
        Map<String, Object> payload = parseTokenPayload(token);
        return payload != null ? (String) payload.get("role") : null;
    }

    public String getEmailFromToken(String token) {
        Map<String, Object> payload = parseTokenPayload(token);
        return payload != null ? (String) payload.get("email") : null;
    }

    public String getUserIdFromToken(String token) {
        Map<String, Object> payload = parseTokenPayload(token);
        return payload != null ? (String) payload.get("id") : null;
    }

}

