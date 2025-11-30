package apap.ti._5.flight_2306165931_be.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import apap.ti._5.flight_2306165931_be.security.jwt.JwtUtils;

import java.util.Base64;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class JwtUtilsTest {

    @InjectMocks
    private JwtUtils jwtUtils;

    private String validToken;
    private String invalidToken;
    private String malformedToken;

    @BeforeEach
    void setUp() {
        // Create a valid JWT token for testing
        // Format: header.payload.signature
        String header = Base64.getUrlEncoder().encodeToString("{\"alg\":\"HS256\",\"typ\":\"JWT\"}".getBytes());
        String payload = Base64.getUrlEncoder().encodeToString(
                "{\"id\":\"user-123\",\"email\":\"test@example.com\",\"role\":\"Customer\"}".getBytes()
        );
        String signature = Base64.getUrlEncoder().encodeToString("signature".getBytes());
        validToken = header + "." + payload + "." + signature;

        // Invalid token with malformed JSON
        String invalidPayload = Base64.getUrlEncoder().encodeToString("invalid json".getBytes());
        invalidToken = header + "." + invalidPayload + "." + signature;

        // Malformed token (missing parts)
        malformedToken = "just.one.part";
    }

    @Test
    void testParseTokenPayload_ValidToken_ReturnsPayload() {
        // Act
        Map<String, Object> result = jwtUtils.parseTokenPayload(validToken);

        // Assert
        assertNotNull(result);
        assertEquals("user-123", result.get("id"));
        assertEquals("test@example.com", result.get("email"));
        assertEquals("Customer", result.get("role"));
    }

    @Test
    void testParseTokenPayload_InvalidJson_ReturnsNull() {
        // Act
        Map<String, Object> result = jwtUtils.parseTokenPayload(invalidToken);

        // Assert
        assertNull(result);
    }

    @Test
    void testParseTokenPayload_MalformedToken_ReturnsNull() {
        // Act
        Map<String, Object> result = jwtUtils.parseTokenPayload("invalid");

        // Assert
        assertNull(result);
    }

    @Test
    void testParseTokenPayload_TokenWithOnePart_ReturnsNull() {
        // Act
        Map<String, Object> result = jwtUtils.parseTokenPayload("onepartonly");

        // Assert
        assertNull(result);
    }

    @Test
    void testParseTokenPayload_EmptyToken_ReturnsNull() {
        // Act
        Map<String, Object> result = jwtUtils.parseTokenPayload("");

        // Assert
        assertNull(result);
    }

    @Test
    void testGetRoleFromToken_ValidToken_ReturnsRole() {
        // Act
        String result = jwtUtils.getRoleFromToken(validToken);

        // Assert
        assertNotNull(result);
        assertEquals("Customer", result);
    }

    @Test
    void testGetRoleFromToken_InvalidToken_ReturnsNull() {
        // Act
        String result = jwtUtils.getRoleFromToken(invalidToken);

        // Assert
        assertNull(result);
    }

    @Test
    void testGetRoleFromToken_TokenWithoutRole_ReturnsNull() {
        // Arrange
        String header = Base64.getUrlEncoder().encodeToString("{\"alg\":\"HS256\"}".getBytes());
        String payload = Base64.getUrlEncoder().encodeToString("{\"id\":\"user-123\"}".getBytes());
        String signature = Base64.getUrlEncoder().encodeToString("sig".getBytes());
        String tokenWithoutRole = header + "." + payload + "." + signature;

        // Act
        String result = jwtUtils.getRoleFromToken(tokenWithoutRole);

        // Assert
        assertNull(result);
    }

    @Test
    void testGetEmailFromToken_ValidToken_ReturnsEmail() {
        // Act
        String result = jwtUtils.getEmailFromToken(validToken);

        // Assert
        assertNotNull(result);
        assertEquals("test@example.com", result);
    }

    @Test
    void testGetEmailFromToken_InvalidToken_ReturnsNull() {
        // Act
        String result = jwtUtils.getEmailFromToken(invalidToken);

        // Assert
        assertNull(result);
    }

    @Test
    void testGetEmailFromToken_TokenWithoutEmail_ReturnsNull() {
        // Arrange
        String header = Base64.getUrlEncoder().encodeToString("{\"alg\":\"HS256\"}".getBytes());
        String payload = Base64.getUrlEncoder().encodeToString("{\"id\":\"user-123\",\"role\":\"Customer\"}".getBytes());
        String signature = Base64.getUrlEncoder().encodeToString("sig".getBytes());
        String tokenWithoutEmail = header + "." + payload + "." + signature;

        // Act
        String result = jwtUtils.getEmailFromToken(tokenWithoutEmail);

        // Assert
        assertNull(result);
    }

    @Test
    void testGetUserIdFromToken_ValidToken_ReturnsUserId() {
        // Act
        String result = jwtUtils.getUserIdFromToken(validToken);

        // Assert
        assertNotNull(result);
        assertEquals("user-123", result);
    }

    @Test
    void testGetUserIdFromToken_InvalidToken_ReturnsNull() {
        // Act
        String result = jwtUtils.getUserIdFromToken(invalidToken);

        // Assert
        assertNull(result);
    }

    @Test
    void testGetUserIdFromToken_TokenWithoutId_ReturnsNull() {
        // Arrange
        String header = Base64.getUrlEncoder().encodeToString("{\"alg\":\"HS256\"}".getBytes());
        String payload = Base64.getUrlEncoder().encodeToString("{\"email\":\"test@example.com\",\"role\":\"Customer\"}".getBytes());
        String signature = Base64.getUrlEncoder().encodeToString("sig".getBytes());
        String tokenWithoutId = header + "." + payload + "." + signature;

        // Act
        String result = jwtUtils.getUserIdFromToken(tokenWithoutId);

        // Assert
        assertNull(result);
    }

    @Test
    void testParseTokenPayload_AllFieldsPresent() {
        // Arrange
        String header = Base64.getUrlEncoder().encodeToString("{\"alg\":\"HS256\"}".getBytes());
        String payload = Base64.getUrlEncoder().encodeToString(
                "{\"id\":\"user-456\",\"email\":\"admin@test.com\",\"role\":\"Superadmin\",\"username\":\"admin\"}".getBytes()
        );
        String signature = Base64.getUrlEncoder().encodeToString("sig".getBytes());
        String completeToken = header + "." + payload + "." + signature;

        // Act
        Map<String, Object> result = jwtUtils.parseTokenPayload(completeToken);

        // Assert
        assertNotNull(result);
        assertEquals(4, result.size());
        assertEquals("user-456", result.get("id"));
        assertEquals("admin@test.com", result.get("email"));
        assertEquals("Superadmin", result.get("role"));
        assertEquals("admin", result.get("username"));
    }

    @Test
    void testGetRoleFromToken_DifferentRoles() {
        // Test Superadmin
        String header = Base64.getUrlEncoder().encodeToString("{\"alg\":\"HS256\"}".getBytes());
        String payload1 = Base64.getUrlEncoder().encodeToString("{\"role\":\"Superadmin\"}".getBytes());
        String sig = Base64.getUrlEncoder().encodeToString("sig".getBytes());
        String token1 = header + "." + payload1 + "." + sig;
        assertEquals("Superadmin", jwtUtils.getRoleFromToken(token1));

        // Test FlightAirline
        String payload2 = Base64.getUrlEncoder().encodeToString("{\"role\":\"FlightAirline\"}".getBytes());
        String token2 = header + "." + payload2 + "." + sig;
        assertEquals("FlightAirline", jwtUtils.getRoleFromToken(token2));

        // Test Customer
        String payload3 = Base64.getUrlEncoder().encodeToString("{\"role\":\"Customer\"}".getBytes());
        String token3 = header + "." + payload3 + "." + sig;
        assertEquals("Customer", jwtUtils.getRoleFromToken(token3));
    }

    @Test
    void testParseTokenPayload_NullToken_ReturnsNull() {
        // Act
        Map<String, Object> result = jwtUtils.parseTokenPayload(null);

        // Assert
        assertNull(result);
    }

    @Test
    void testGetRoleFromToken_NullToken_ReturnsNull() {
        // Act
        String result = jwtUtils.getRoleFromToken(null);

        // Assert
        assertNull(result);
    }

    @Test
    void testGetEmailFromToken_NullToken_ReturnsNull() {
        // Act
        String result = jwtUtils.getEmailFromToken(null);

        // Assert
        assertNull(result);
    }

    @Test
    void testGetUserIdFromToken_NullToken_ReturnsNull() {
        // Act
        String result = jwtUtils.getUserIdFromToken(null);

        // Assert
        assertNull(result);
    }
}