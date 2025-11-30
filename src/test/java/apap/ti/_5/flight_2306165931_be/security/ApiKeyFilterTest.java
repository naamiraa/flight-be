package apap.ti._5.flight_2306165931_be.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ApiKeyFilterTest {

    @InjectMocks
    private ApiKeyFilter apiKeyFilter;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private FilterChain filterChain;

    private static final String MOCK_API_KEY = "secret-key-123";

    @BeforeEach
    void setUp() {
        // Inject nilai @Value("${flight.api.key}") secara manual
        ReflectionTestUtils.setField(apiKeyFilter, "apiKey", MOCK_API_KEY);
    }

    @Test
    void testDoFilter_UnprotectedPath_ProceedsChain() throws ServletException, IOException {
        // Arrange: Path yang tidak ada di list protectedPaths
        when(request.getRequestURI()).thenReturn("/api/public/flight-search");

        // Act
        // Panggil doFilter (public) yang akan memanggil doFilterInternal (protected)
        apiKeyFilter.doFilter(request, response, filterChain);

        // Assert
        verify(filterChain, times(1)).doFilter(request, response);
        verify(request, never()).getHeader("API-KEY"); // Header tidak perlu dicek
    }

    @Test
    void testDoFilter_ProtectedPath_ValidKey_ProceedsChain() throws ServletException, IOException {
        // Arrange: Path yang diproteksi (/api/bill/create)
        when(request.getRequestURI()).thenReturn("/api/bill/create");
        when(request.getHeader("API-KEY")).thenReturn(MOCK_API_KEY);

        // Act
        apiKeyFilter.doFilter(request, response, filterChain);

        // Assert
        verify(filterChain, times(1)).doFilter(request, response);
        verify(response, never()).setStatus(HttpServletResponse.SC_UNAUTHORIZED);
    }

    @Test
    void testDoFilter_ProtectedPath_MissingKey_ReturnsUnauthorized() throws ServletException, IOException {
        // Arrange: Path diproteksi tapi Header null
        when(request.getRequestURI()).thenReturn("/api/bill/create");
        when(request.getHeader("API-KEY")).thenReturn(null);

        // Mock Writer untuk menangkap output JSON
        StringWriter stringWriter = new StringWriter();
        PrintWriter printWriter = new PrintWriter(stringWriter);
        when(response.getWriter()).thenReturn(printWriter);

        // Act
        apiKeyFilter.doFilter(request, response, filterChain);

        // Assert
        verify(response).setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        verify(filterChain, never()).doFilter(request, response); // Chain harus berhenti
    }

    @Test
    void testDoFilter_ProtectedPath_InvalidKey_ReturnsUnauthorized() throws ServletException, IOException {
        // Arrange: Path diproteksi (/api/bill/update) tapi Key SALAH
        when(request.getRequestURI()).thenReturn("/api/bill/update");
        when(request.getHeader("API-KEY")).thenReturn("wrong-key-value");

        // Mock Writer
        StringWriter stringWriter = new StringWriter();
        PrintWriter printWriter = new PrintWriter(stringWriter);
        when(response.getWriter()).thenReturn(printWriter);

        // Act
        apiKeyFilter.doFilter(request, response, filterChain);

        // Assert
        verify(response).setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        verify(filterChain, never()).doFilter(request, response); // Chain harus berhenti
    }
}