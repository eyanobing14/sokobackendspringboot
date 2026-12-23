package com.eyano.sokobackendspringboot.controllers;

import com.eyano.sokobackendspringboot.entities.User;
import com.eyano.sokobackendspringboot.repositories.UserRepository;
import com.eyano.sokobackendspringboot.security.CurrentUserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/user")
public class UserController {

    private final CurrentUserService currentUserService;
    private final UserRepository userRepository;

    public UserController(CurrentUserService currentUserService, UserRepository userRepository) {
        this.currentUserService = currentUserService;
        this.userRepository = userRepository;
    }

    @GetMapping("/profile")
    public User getProfile(HttpServletRequest request) {
        return currentUserService.requireUser(request);
    }

    @PutMapping("/profile")
    public User updateProfile(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        User user = currentUserService.requireUser(request);

        if (body.get("firstName") != null) {
            user.setFirstName(body.get("firstName").toString().trim());
        }
        if (body.get("lastName") != null) {
            user.setLastName(body.get("lastName").toString().trim());
        }
        if (body.get("phoneNumber") != null) {
            user.setPhoneNumber(body.get("phoneNumber").toString().trim());
        } else if (body.get("phone") != null) {
            user.setPhoneNumber(body.get("phone").toString().trim());
        }
        if (body.get("email") != null) {
            String email = body.get("email").toString().trim().toLowerCase();
            if (!email.isBlank() && !email.equalsIgnoreCase(user.getEmail())) {
                Optional<User> existing = userRepository.findByEmailIgnoreCase(email);
                if (existing.isPresent() && !existing.get().getId().equals(user.getId())) {
                    throw new org.springframework.web.server.ResponseStatusException(
                            org.springframework.http.HttpStatus.CONFLICT, "Email déjà utilisé");
                }
                user.setEmail(email);
            }
        }
        return userRepository.save(user);
    }
}
