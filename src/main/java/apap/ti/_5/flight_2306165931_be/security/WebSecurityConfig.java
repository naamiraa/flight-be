package apap.ti._5.flight_2306165931_be.security;

import apap.ti._5.flight_2306165931_be.security.jwt.JwtTokenFilter;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class WebSecurityConfig {

    @Autowired
    private JwtTokenFilter jwtTokenFilter;

    @Autowired
    private ApiKeyFilter apiKeyFilter; // <--- 1. Inject Filter Baru

    @Value("${CORS_ALLOWED_ORIGINS:*}")
    private String allowedOrigins;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            
            // Pasang ApiKeyFilter SEBELUM filter-filter lain
            .addFilterBefore(apiKeyFilter, UsernamePasswordAuthenticationFilter.class)
            .addFilterBefore(jwtTokenFilter, UsernamePasswordAuthenticationFilter.class) 

            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                .requestMatchers("/api/bookings/*/payment-success").permitAll()
                

                .requestMatchers("/api/bill/create").permitAll()
                .requestMatchers("/api/bill/update/**").permitAll()
                
                // Sisanya wajib JWT
                .anyRequest().authenticated() 
            )
            
            .exceptionHandling(exception -> exception
                .authenticationEntryPoint((request, response, authException) -> {
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.setContentType("application/json");
                    response.getWriter().write("{\"status\": 401, \"message\": \"Unauthorized: Token tidak valid atau hilang.\"}");
                })
                .accessDeniedHandler((request, response, accessDeniedException) -> {
                    response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    response.setContentType("application/json");
                    response.getWriter().write("{\"status\": 403, \"message\": \"Anda tidak memiliki akses ke endpoint ini!\"}");
                })
            );
        
        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        List<String> origins = List.of(allowedOrigins.split(","));
        configuration.setAllowedOrigins(origins);
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}



// package apap.ti._5.flight_2306165931_be.security;

// import apap.ti._5.flight_2306165931_be.security.jwt.JwtTokenFilter;
// import jakarta.servlet.http.HttpServletResponse;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.beans.factory.annotation.Value;
// import org.springframework.context.annotation.Bean;
// import org.springframework.context.annotation.Configuration;
// import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
// import org.springframework.security.config.annotation.web.builders.HttpSecurity;
// import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
// import org.springframework.security.config.http.SessionCreationPolicy;
// import org.springframework.security.web.SecurityFilterChain;
// import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
// import org.springframework.web.cors.CorsConfiguration;
// import org.springframework.web.cors.CorsConfigurationSource;
// import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

// import java.util.List;

// @Configuration
// @EnableWebSecurity
// @EnableMethodSecurity // Supaya @PreAuthorize jalan
// public class WebSecurityConfig {

//     @Autowired
//     private JwtTokenFilter jwtTokenFilter;

//     @Value("${CORS_ALLOWED_ORIGINS:*}")
//     private String allowedOrigins;

//     @Bean
//     public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
//         http
//             // AKTIFKAN CORS
//             .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            
//             .csrf(csrf -> csrf.disable())
//             .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
//             .authorizeHttpRequests(auth -> auth
//                 .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
//                 .requestMatchers("/api/bookings/*/payment-success").permitAll()
//                 .anyRequest().authenticated() 
//             )
//             .addFilterBefore(jwtTokenFilter, UsernamePasswordAuthenticationFilter.class)
            
//             .exceptionHandling(exception -> exception
//                 .authenticationEntryPoint((request, response, authException) -> {
//                     response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
//                     response.setContentType("application/json");
//                     response.getWriter().write("{\"status\": 401, \"message\": \"Unauthorized: Token tidak valid atau hilang.\"}");
//                 })
//                 .accessDeniedHandler((request, response, accessDeniedException) -> {
//                     response.setStatus(HttpServletResponse.SC_FORBIDDEN);
//                     response.setContentType("application/json");
//                     response.getWriter().write("{\"status\": 403, \"message\": \"Anda tidak memiliki akses ke endpoint ini!\"}");
//                 })
//             );
        
//         return http.build();
//     }

//     // aturan cors kayak cors config
//     @Bean
//     public CorsConfigurationSource corsConfigurationSource() {
//         CorsConfiguration configuration = new CorsConfiguration();

//         List<String> origins = List.of(allowedOrigins.split(","));
//         configuration.setAllowedOrigins(origins);
//         configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
//         configuration.setAllowedHeaders(List.of("*"));
//         configuration.setAllowCredentials(true);

//         UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
//         source.registerCorsConfiguration("/**", configuration);
//         return source;
//     }
// }
