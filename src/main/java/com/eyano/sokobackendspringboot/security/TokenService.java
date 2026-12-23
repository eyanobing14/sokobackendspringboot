package com.eyano.sokobackendspringboot.security;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.eyano.sokobackendspringboot.entities.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class TokenService {

    private static final Logger logger = LoggerFactory.getLogger(TokenService.class);
    private static final int MIN_SECRET_LENGTH = 32;
    private static final long EXPIRATION_MS = 7L * 24 * 60 * 60 * 1000;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final byte[] secret;

    public TokenService(@Value("${soko.jwt.secret:}") String secretValue) {
        String value = secretValue == null ? "" : secretValue.trim();
        if (value.isEmpty()) {
            byte[] random = new byte[MIN_SECRET_LENGTH];
            new SecureRandom().nextBytes(random);
            value = Base64.getEncoder().encodeToString(random);
            logger.warn("SOKO_JWT_SECRET n'est pas défini : un secret aléatoire est généré. "
                    + "Les jetons sont invalidés à chaque redémarrage. Définissez SOKO_JWT_SECRET en production.");
        } else if (value.getBytes(StandardCharsets.UTF_8).length < MIN_SECRET_LENGTH) {
            throw new IllegalStateException(
                    "SOKO_JWT_SECRET doit contenir au moins " + MIN_SECRET_LENGTH + " caractères");
        }
        this.secret = value.getBytes(StandardCharsets.UTF_8);
    }

    public String generateToken(User user) {
        try {
            String header = encode("{\"alg\":\"HS256\",\"typ\":\"JWT\"}");

            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("sub", user.getId().toString());
            payload.put("email", user.getEmail());
            payload.put("exp", System.currentTimeMillis() + EXPIRATION_MS);
            String body = encode(objectMapper.writeValueAsString(payload));

            String data = header + "." + body;
            return data + "." + sign(data);
        } catch (Exception e) {
            throw new IllegalStateException("Impossible de générer le token", e);
        }
    }

    public UUID getUserId(String authorizationHeader) {
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            return null;
        }
        String token = authorizationHeader.substring(7).trim();
        String[] parts = token.split("\\.");
        if (parts.length != 3) {
            return null;
        }
        try {
            String data = parts[0] + "." + parts[1];
            String expected = sign(data);
            if (!MessageDigest.isEqual(
                    expected.getBytes(StandardCharsets.UTF_8),
                    parts[2].getBytes(StandardCharsets.UTF_8))) {
                return null;
            }
            JsonNode payload = objectMapper.readTree(Base64.getUrlDecoder().decode(parts[1]));
            long exp = payload.path("exp").asLong(0);
            if (exp < System.currentTimeMillis()) {
                return null;
            }
            return UUID.fromString(payload.path("sub").asText());
        } catch (Exception e) {
            return null;
        }
    }

    private String encode(String value) {
        return Base64.getUrlEncoder().withoutPadding()
                .encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    private String sign(String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret, "HmacSHA256"));
            byte[] signature = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(signature);
        } catch (Exception e) {
            throw new IllegalStateException("Impossible de signer le token", e);
        }
    }
}
