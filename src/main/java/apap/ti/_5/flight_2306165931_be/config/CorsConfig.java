// package apap.ti._5.flight_2306165931_be.config;

// import org.springframework.context.annotation.Bean;
// import org.springframework.context.annotation.Configuration;
// import org.springframework.web.servlet.config.annotation.CorsRegistry;
// import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
// import org.springframework.beans.factory.annotation.Value;

// @Configuration
// public class CorsConfig {

//     @Value("${CORS_ALLOWED_ORIGINS}")
//     private String allowedOrigins;

//     @Bean
//     public WebMvcConfigurer corsConfigurer() {
//         return new WebMvcConfigurer() {
//             @Override
//             public void addCorsMappings(CorsRegistry registry) {
//                 // String[] origins = allowedOrigins.split(",");
//                 String[] origins = (allowedOrigins != null && !allowedOrigins.isBlank())
//                         ? allowedOrigins.split(",")
//                         : new String[] { "http://localhost:5173" };


//                 registry
//                     .addMapping("/**")
//                     .allowedOriginPatterns(origins) 
//                     .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
//                     .allowedHeaders("*")
//                     .allowCredentials(true)
//                     .exposedHeaders("Authorization");
//             }
//         };
//     }
// }