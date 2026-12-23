package com.eyano.sokobackendspringboot.security;

import com.eyano.sokobackendspringboot.entities.User;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class TokenServiceTest {

    private static final String SECRET = "test-secret-key-at-least-32-characters-long";
    private final TokenService tokenService = new TokenService(SECRET);

    private User user() {
        return User.builder().id(UUID.randomUUID()).email("user@test.local").build();
    }

    @Test
    void generateAndReadToken() {
        User user = user();
        String token = tokenService.generateToken(user);
        assertEquals(user.getId(), tokenService.getUserId("Bearer " + token));
    }

    @Test
    void rejectsMissingOrMalformedHeader() {
        assertNull(tokenService.getUserId(null));
        assertNull(tokenService.getUserId(""));
        String token = tokenService.generateToken(user());
        assertNull(tokenService.getUserId(token));
        assertNull(tokenService.getUserId("Bearer abc"));
        assertNull(tokenService.getUserId("Bearer a.b.c"));
    }

    @Test
    void rejectsTamperedSignature() {
        String token = tokenService.generateToken(user());
        String tampered = token.substring(0, token.length() - 2) + "xx";
        assertNull(tokenService.getUserId("Bearer " + tampered));
    }

    @Test
    void rejectsTamperedPayload() {
        String token = tokenService.generateToken(user());
        String[] parts = token.split("\\.");
        String otherUser = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(("{\"sub\":\"" + UUID.randomUUID() + "\",\"exp\":9999999999999}")
                        .getBytes(StandardCharsets.UTF_8));
        String forged = parts[0] + "." + otherUser + "." + parts[2];
        assertNull(tokenService.getUserId("Bearer " + forged));
    }

    @Test
    void rejectsTokenSignedWithAnotherSecret() {
        TokenService other = new TokenService("another-secret-key-at-least-32-characters");
        String token = other.generateToken(user());
        assertNull(tokenService.getUserId("Bearer " + token));
    }

    @Test
    void rejectsExpiredToken() throws Exception {
        // Construit un jeton expire signe avec le bon secret
        String header = Base64.getUrlEncoder().withoutPadding()
                .encodeToString("{\"alg\":\"HS256\",\"typ\":\"JWT\"}".getBytes(StandardCharsets.UTF_8));
        String payload = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(("{\"sub\":\"" + UUID.randomUUID() + "\",\"exp\":1}")
                        .getBytes(StandardCharsets.UTF_8));
        String data = header + "." + payload;
        javax.crypto.Mac mac = javax.crypto.Mac.getInstance("HmacSHA256");
        mac.init(new javax.crypto.spec.SecretKeySpec(SECRET.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        String signature = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
        assertNull(tokenService.getUserId("Bearer " + data + "." + signature));
    }

    @Test
    void refusesTooShortSecret() {
        assertThrows(IllegalStateException.class, () -> new TokenService("court"));
    }

    @Test
    void generatesRandomSecretWhenMissing() {
        TokenService service = new TokenService("");
        User user = user();
        String token = service.generateToken(user);
        assertEquals(user.getId(), service.getUserId("Bearer " + token));
        // Un autre service sans secret genere un secret different
        TokenService other = new TokenService(null);
        assertNull(other.getUserId("Bearer " + token));
    }
}
