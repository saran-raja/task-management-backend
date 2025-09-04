package com.example.taskmanagement.response;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AuthResponseTest {

    @Test
    void testAuthResponse_WithTokensOnly() {
        // Arrange & Act
        AuthResponse response = new AuthResponse("access123", "refresh123");

        // Assert
        assertEquals("access123", response.getAccessToken());
        assertEquals("refresh123", response.getRefreshToken());
        assertNull(response.getUsername());
        // The tokenType is null when using constructors directly
        assertNull(response.getTokenType());
    }

    @Test
    void testAuthResponse_WithAllFields() {
        // Arrange
        AuthResponse response = new AuthResponse("access123", "refresh123", "testuser");

        // Assert
        assertEquals("access123", response.getAccessToken());
        assertEquals("refresh123", response.getRefreshToken());
        assertEquals("testuser", response.getUsername());
        // The tokenType is null when using constructors directly
        assertNull(response.getTokenType());
    }

    @Test
    void testBuilder() {
        // Arrange & Act
        AuthResponse response = AuthResponse.builder()
                .accessToken("token-123")
                .refreshToken("refresh-456")
                .username("builderuser")
                .tokenType("CustomType")
                .build();

        // Assert
        assertEquals("token-123", response.getAccessToken());
        assertEquals("refresh-456", response.getRefreshToken());
        assertEquals("builderuser", response.getUsername());
        assertEquals("CustomType", response.getTokenType());
    }

    @Test
    void testDefaultTokenType() {
        // Test with builder
        AuthResponse builtResponse = AuthResponse.builder().build();
        assertEquals("Bearer", builtResponse.getTokenType());
        
        // Test with no-args constructor
        AuthResponse response = new AuthResponse();
        assertEquals("Bearer", response.getTokenType());
    }
}
