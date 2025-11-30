package apap.ti._5.flight_2306165931_be.security.jwt;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.filter.OncePerRequestFilter;

import apap.ti._5.flight_2306165931_be.security.CustomUserDetails;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.Base64; 
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Component
public class JwtTokenFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtils jwtUtils; 

    @Autowired
    private RestTemplate restTemplate;

    @Value("${EXTERNAL_ACCOMMODATION_URL}") 
    private String accommodationBaseUrl;

    // Endpoint Nabeel
    // private final String AUTH_URL = "https://acc-be.beel.my.id/api/auth/me";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String token = parseJwt(request);

        if (token != null) {
            try {
                HttpHeaders headers = new HttpHeaders();
                headers.setBearerAuth(token);
                HttpEntity<String> entity = new HttpEntity<>(headers);
                final String AUTH_URL = accommodationBaseUrl + "/auth/me";
                ResponseEntity<Map> responseFromExternal = restTemplate.exchange(
                        AUTH_URL,
                        HttpMethod.GET,
                        entity,
                        Map.class
                );

                if (responseFromExternal.getStatusCode() == HttpStatus.OK) {
                    
                    try {
                        String[] chunks = token.split("\\.");
                        Base64.Decoder decoder = Base64.getUrlDecoder();
                        String payload = new String(decoder.decode(chunks[1]));

                        // Convert JSON payload ke Map
                        ObjectMapper mapper = new ObjectMapper();
                        Map<String, Object> claims = mapper.readValue(payload, Map.class);

                        String role = (String) claims.get("role");
                        String email = (String) claims.get("email");
                        String userId = (String) claims.get("id");

                        // Fallback data
                        if (role == null) role = "Customer";
                        if (email == null) email = "User";

                        // Set Security Context
                        List<SimpleGrantedAuthority> authorities = Collections.singletonList(new SimpleGrantedAuthority(role));
                        UserDetails userDetails = new CustomUserDetails(userId, email, "", authorities);

                        UsernamePasswordAuthenticationToken authentication =
                                new UsernamePasswordAuthenticationToken(userDetails, null, authorities);

                        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                        SecurityContextHolder.getContext().setAuthentication(authentication);

                    } catch (Exception e) {
                        logger.error("Gagal parsing payload token manual: " + e.getMessage());
                    }
                }

            } catch (Exception e) {
                logger.error("Validasi Token ke External Auth GAGAL atau Token Invalid: " + e.getMessage());
            }
        }

        filterChain.doFilter(request, response);
    }

    private String parseJwt(HttpServletRequest request) {
        String headerAuth = request.getHeader("Authorization");
        if (StringUtils.hasText(headerAuth) && headerAuth.startsWith("Bearer ")) {
            return headerAuth.substring(7);
        }
        return null;
    }
}