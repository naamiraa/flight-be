package apap.ti._5.flight_2306165931_be.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class ApiKeyFilter extends OncePerRequestFilter {

    @Value("${flight.api.key}") 
    private String apiKey;

    // WAJIB pakai API Key (bukan JWT)
    private final List<String> protectedPaths = List.of(
            "/api/bill/create",
            "/api/bill/update"
    );

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String path = request.getRequestURI();
        
        boolean needApiKey = protectedPaths.stream().anyMatch(path::startsWith);

        if (needApiKey) {
            // Ambil header "API-KEY" 
            String requestApiKey = request.getHeader("API-KEY");

            // Kalau key kosong ATAU key tidak cocok
            if (requestApiKey == null || !requestApiKey.equals(apiKey)) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write("{\"status\": 401, \"message\": \"Unauthorized: Invalid API Key\"}");
                return; 
            }
        }

        filterChain.doFilter(request, response);
    }
}