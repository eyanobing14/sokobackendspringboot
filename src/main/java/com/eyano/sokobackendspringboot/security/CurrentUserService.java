package com.eyano.sokobackendspringboot.security;

import com.eyano.sokobackendspringboot.entities.User;
import com.eyano.sokobackendspringboot.repositories.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
public class CurrentUserService {

    private final TokenService tokenService;
    private final UserRepository userRepository;

    public CurrentUserService(TokenService tokenService, UserRepository userRepository) {
        this.tokenService = tokenService;
        this.userRepository = userRepository;
    }

    public UUID getUserId(HttpServletRequest request) {
        UUID userId = tokenService.getUserId(request.getHeader("Authorization"));
        if (userId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Non authentifié");
        }
        return userId;
    }

    public User requireUser(HttpServletRequest request) {
        UUID userId = getUserId(request);
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Utilisateur introuvable"));
    }

    public User requireAdmin(HttpServletRequest request) {
        User user = requireUser(request);
        if (!user.getRoles().contains("ADMIN")) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Accès réservé aux administrateurs");
        }
        return user;
    }
}
