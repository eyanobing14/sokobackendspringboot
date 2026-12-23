package com.eyano.sokobackendspringboot.config;

import com.eyano.sokobackendspringboot.entities.User;
import com.eyano.sokobackendspringboot.repositories.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class AdminInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(AdminInitializer.class);
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final UserRepository userRepository;
    private final String adminEmail;
    private final String adminPassword;

    public AdminInitializer(UserRepository userRepository,
                            @Value("${soko.admin.email:admin@soko.local}") String adminEmail,
                            @Value("${soko.admin.password:Admin1234!}") String adminPassword) {
        this.userRepository = userRepository;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(String... args) {
        boolean adminExists = userRepository.findAll().stream()
                .anyMatch(user -> user.getRoles().contains("ADMIN"));
        if (adminExists) {
            return;
        }

        Optional<User> existing = userRepository.findByEmailIgnoreCase(adminEmail);
        if (existing.isPresent()) {
            User user = existing.get();
            user.setRole("ADMIN");
            user.setVerified(true);
            userRepository.save(user);
            logger.info("Compte existant promu administrateur : {}", adminEmail);
            return;
        }

        User admin = User.builder()
                .email(adminEmail.toLowerCase())
                .password(passwordEncoder.encode(adminPassword))
                .firstName("Admin")
                .lastName("Soko")
                .role("ADMIN")
                .verified(true)
                .build();
        userRepository.save(admin);
        logger.info("Compte administrateur initial créé : {}", adminEmail);
    }
}
