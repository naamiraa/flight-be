package apap.ti._5.flight_2306165931_be.security;

import apap.ti._5.flight_2306165931_be.security.CustomUserDetails;
import apap.ti._5.flight_2306165931_be.security.jwt.JwtTokenFilter;
import apap.ti._5.flight_2306165931_be.security.jwt.JwtUtils;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JwtTokenFilterTest {

    @InjectMocks
    private JwtTokenFilter jwtTokenFilter;

    @Mock
    private RestTemplate restTemplate;

    @Mock
    private JwtUtils jwtUtils;

    @Mock
    private FilterChain filterChain;

    private MockHttpServletRequest request;
    private MockHttpServletResponse response;

    @BeforeEach
    void setUp() {
        request = new MockHttpServletRequest();
        response = new MockHttpServletResponse();
        SecurityContextHolder.clearContext();
        
        // Inject @Value using ReflectionTestUtils
        ReflectionTestUtils.setField(jwtTokenFilter, "accommodationBaseUrl", "http://localhost:8080");
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    // --- Helper to create Dummy JWT ---
    private String createMockToken(String jsonPayload) {
        String header = Base64.getUrlEncoder().encodeToString("{\"alg\":\"HS256\"}".getBytes());
        String payload = Base64.getUrlEncoder().encodeToString(jsonPayload.getBytes());
        String signature = "dummySignature";
        return header + "." + payload + "." + signature;
    }

    @Test
    void testDoFilter_NoToken_ProceedsChain() throws ServletException, IOException {
        // Arrange
        // No Header set in request

        // Act
        // GANTI doFilterInternal -> doFilter
        jwtTokenFilter.doFilter(request, response, filterChain);

        // Assert
        verify(filterChain, times(1)).doFilter(request, response);
        verify(restTemplate, never()).exchange(anyString(), any(HttpMethod.class), any(), eq(Map.class));
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void testDoFilter_InvalidHeaderFormat_ProceedsChain() throws ServletException, IOException {
        // Arrange
        request.addHeader("Authorization", "Basic AuthString");

        // Act
        jwtTokenFilter.doFilter(request, response, filterChain);

        // Assert
        verify(filterChain, times(1)).doFilter(request, response);
        verify(restTemplate, never()).exchange(anyString(), any(HttpMethod.class), any(), eq(Map.class));
    }

    @Test
    void testDoFilter_ValidToken_Success_CompletePayload() throws ServletException, IOException {
        // Arrange
        String jsonPayload = "{\"role\":\"Admin\", \"email\":\"admin@test.com\", \"id\":\"user-123\"}";
        String token = createMockToken(jsonPayload);
        request.addHeader("Authorization", "Bearer " + token);

        // Mock External API Response
        Map<String, Object> body = new HashMap<>();
        body.put("valid", true);
        ResponseEntity<Map> responseEntity = new ResponseEntity<>(body, HttpStatus.OK);

        when(restTemplate.exchange(anyString(), eq(HttpMethod.GET), any(HttpEntity.class), eq(Map.class)))
                .thenReturn(responseEntity);

        // Act
        jwtTokenFilter.doFilter(request, response, filterChain);

        // Assert
        verify(filterChain).doFilter(request, response);
        assertNotNull(SecurityContextHolder.getContext().getAuthentication());
        CustomUserDetails userDetails = (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        assertEquals("user-123", userDetails.getId());
        assertEquals("Admin", userDetails.getAuthorities().iterator().next().getAuthority());
    }

    @Test
    void testDoFilter_ValidToken_Success_FallbackValues() throws ServletException, IOException {
        // Arrange
        String jsonPayload = "{\"id\":\"user-456\"}"; 
        String token = createMockToken(jsonPayload);
        request.addHeader("Authorization", "Bearer " + token);

        ResponseEntity<Map> responseEntity = new ResponseEntity<>(new HashMap<>(), HttpStatus.OK);

        when(restTemplate.exchange(anyString(), eq(HttpMethod.GET), any(HttpEntity.class), eq(Map.class)))
                .thenReturn(responseEntity);

        // Act
        jwtTokenFilter.doFilter(request, response, filterChain);

        // Assert
        assertNotNull(SecurityContextHolder.getContext().getAuthentication());
        CustomUserDetails userDetails = (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        
        // Verifikasi Fallback
        assertEquals("Customer", userDetails.getAuthorities().iterator().next().getAuthority());
        // assertEquals("User", userDetails.getEmail()); 
    }

    @Test
    void testDoFilter_ExternalApiFails_NoAuthSet() throws ServletException, IOException {
        // Arrange
        String token = createMockToken("{}");
        request.addHeader("Authorization", "Bearer " + token);

        // Mock External API Returns 401 Unauthorized
        ResponseEntity<Map> responseEntity = new ResponseEntity<>(HttpStatus.UNAUTHORIZED);

        when(restTemplate.exchange(anyString(), eq(HttpMethod.GET), any(HttpEntity.class), eq(Map.class)))
                .thenReturn(responseEntity);

        // Act
        jwtTokenFilter.doFilter(request, response, filterChain);

        // Assert
        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void testDoFilter_ExternalApiThrowsException_CaughtAndLogged() throws ServletException, IOException {
        // Arrange
        String token = createMockToken("{}");
        request.addHeader("Authorization", "Bearer " + token);

        when(restTemplate.exchange(anyString(), eq(HttpMethod.GET), any(HttpEntity.class), eq(Map.class)))
                .thenThrow(new RestClientException("Connection Refused"));

        // Act
        jwtTokenFilter.doFilter(request, response, filterChain);

        // Assert
        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void testDoFilter_TokenParsingFails_CaughtAndLogged() throws ServletException, IOException {
        // Arrange
        String invalidPayloadToken = "header.InvalidBase64%%Characters.signature";
        request.addHeader("Authorization", "Bearer " + invalidPayloadToken);

        ResponseEntity<Map> responseEntity = new ResponseEntity<>(new HashMap<>(), HttpStatus.OK);
        when(restTemplate.exchange(anyString(), eq(HttpMethod.GET), any(HttpEntity.class), eq(Map.class)))
                .thenReturn(responseEntity);

        // Act
        jwtTokenFilter.doFilter(request, response, filterChain);

        // Assert
        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void testDoFilter_TokenMalformedSplit_CaughtAndLogged() throws ServletException, IOException {
        // Arrange
        String malformedToken = "Bearer not.enough.parts";
        request.addHeader("Authorization", malformedToken);
        
        ResponseEntity<Map> responseEntity = new ResponseEntity<>(new HashMap<>(), HttpStatus.OK);
        when(restTemplate.exchange(anyString(), eq(HttpMethod.GET), any(HttpEntity.class), eq(Map.class)))
                .thenReturn(responseEntity);

        // Act
        jwtTokenFilter.doFilter(request, response, filterChain);

        // Assert
        verify(filterChain).doFilter(request, response);
    }
}