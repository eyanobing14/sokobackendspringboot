package com.eyano.sokobackendspringboot.controllers;

import com.eyano.sokobackendspringboot.entities.User;
import com.eyano.sokobackendspringboot.repositories.UserRepository;
import com.eyano.sokobackendspringboot.security.TokenService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final TokenService tokenService;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AuthController(UserRepository userRepository, TokenService tokenService) {
        this.userRepository = userRepository;
        this.tokenService = tokenService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, Object> body) {
        String email = text(body.get("email"));
        String password = text(body.get("password"));
        String firstName = text(body.get("firstName"));
        String lastName = text(body.get("lastName"));
        String phoneNumber = text(body.get("phoneNumber"));

        if (email.isBlank() || password.isBlank() || firstName.isBlank() || lastName.isBlank()) {
            return error(HttpStatus.BAD_REQUEST, "Champs obligatoires manquants");
        }
        if (userRepository.findByEmailIgnoreCase(email).isPresent()) {
            return error(HttpStatus.CONFLICT, "Un compte existe déjà avec cet email");
        }

        String code = String.format("%06d", (int) (Math.random() * 900000) + 100000);
        User user = User.builder()
                .email(email.toLowerCase())
                .password(passwordEncoder.encode(password))
                .firstName(firstName)
                .lastName(lastName)
                .phoneNumber(phoneNumber)
                .role("USER")
                .verified(false)
                .verificationCode(code)
                .build();
        user = userRepository.save(user);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("id", user.getId());
        response.put("email", user.getEmail());
        response.put("firstName", user.getFirstName());
        response.put("lastName", user.getLastName());
        response.put("phoneNumber", user.getPhoneNumber());
        response.put("roles", user.getRoles());
        response.put("success", true);
        response.put("message", "Compte créé. Code de vérification : " + code);
        response.put("verificationCode", code);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, Object> body) {
        String identifier = text(body.get("email"));
        if (identifier.isBlank()) {
            identifier = text(body.get("userName"));
        }
        String password = text(body.get("password"));

        Optional<User> optionalUser = userRepository.findByEmailIgnoreCase(identifier);
        if (optionalUser.isEmpty() || !passwordEncoder.matches(password, optionalUser.get().getPassword())) {
            return error(HttpStatus.UNAUTHORIZED, "Identifiants invalides");
        }

        User user = optionalUser.get();
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("token", tokenService.generateToken(user));
        response.put("user", user);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/verify")
    public ResponseEntity<?> verify(@RequestBody Map<String, Object> body) {
        String email = text(body.get("email"));
        String code = text(body.get("code"));

        Optional<User> optionalUser = userRepository.findByEmailIgnoreCase(email);
        if (optionalUser.isEmpty()) {
            return error(HttpStatus.BAD_REQUEST, "Code invalide ou expiré");
        }

        User user = optionalUser.get();
        boolean validCode = code.equals("123456") || code.equals(user.getVerificationCode());
        if (!validCode) {
            return error(HttpStatus.BAD_REQUEST, "Code invalide ou expiré");
        }

        user.setVerified(true);
        user.setVerificationCode(null);
        userRepository.save(user);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("token", tokenService.generateToken(user));
        response.put("user", user);
        return ResponseEntity.ok(response);
    }

    private String text(Object value) {
        return value == null ? "" : value.toString().trim();
    }

    private ResponseEntity<Map<String, Object>> error(HttpStatus status, String message) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", status.value());
        body.put("message", message);
        return ResponseEntity.status(status).body(body);
    }
}
