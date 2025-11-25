package apap.ti._5.flight_2306165931_be.security.jwt;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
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

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Component
public class JwtTokenFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtils jwtUtils; // Buat baca role kalau di API response gak ada

    @Autowired
    private RestTemplate restTemplate; // buat hit API

    // Endpoint Nabeel
    private final String AUTH_URL = "https://acc-be.beel.my.id/api/auth/me";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String token = parseJwt(request);

        if (token != null) {
            try {
                HttpHeaders headers = new HttpHeaders();
                headers.setBearerAuth(token); 
                HttpEntity<String> entity = new HttpEntity<>(headers);

                // hit api
                ResponseEntity<Map> responseFromExternal = restTemplate.exchange(
                        AUTH_URL,
                        HttpMethod.GET,
                        entity,
                        Map.class
                );

                if (responseFromExternal.getStatusCode() == HttpStatus.OK) {
                    String role = jwtUtils.getRoleFromToken(token);
                    String email = jwtUtils.getEmailFromToken(token);
                    String userId = jwtUtils.getUserIdFromToken(token);

                    // Fallback kalau data null
                    if (role == null) role = "Customer"; 
                    if (email == null) email = "User";

                    // SET SECURITY CONTEXT (Biar @PreAuthorize jalan)
                    List<SimpleGrantedAuthority> authorities = Collections.singletonList(new SimpleGrantedAuthority(role));
                    

                    UserDetails userDetails = new CustomUserDetails(userId, email, "", authorities);
                    
                    UsernamePasswordAuthenticationToken authentication = 
                            new UsernamePasswordAuthenticationToken(userDetails, null, authorities);
                    
                    authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }

            } catch (Exception e) {
                // Kalau masuk sini, berarti token ga VALID (401 dari Nabeel)
                logger.error("Validasi Token ke External Auth GAGAL: " + e.getMessage());            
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