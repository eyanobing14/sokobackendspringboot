package com.eyano.sokobackendspringboot.security;

import com.eyano.sokobackendspringboot.entities.User;
import com.eyano.sokobackendspringboot.repositories.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CurrentUserServiceTest {

    private TokenService tokenService;
    private UserRepository userRepository;
    private CurrentUserService currentUserService;
    private HttpServletRequest request;

    @BeforeEach
    void setUp() {
        tokenService = mock(TokenService.class);
        userRepository = mock(UserRepository.class);
        currentUserService = new CurrentUserService(tokenService, userRepository);
        request = mock(HttpServletRequest.class);
    }

    @Test
    void requireUserReturns401WhenNotAuthenticated() {
        when(tokenService.getUserId(any())).thenReturn(null);
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> currentUserService.requireUser(request));
        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
    }

    @Test
    void requireUserReturnsUser() {
        UUID id = UUID.randomUUID();
        User user = User.builder().id(id).email("u@test.local").role("USER").build();
        when(tokenService.getUserId(any())).thenReturn(id);
        when(userRepository.findById(id)).thenReturn(Optional.of(user));
        assertEquals(user, currentUserService.requireUser(request));
    }

    @Test
    void requireAdminRefusesNormalUserWith403() {
        UUID id = UUID.randomUUID();
        User user = User.builder().id(id).email("u@test.local").role("USER").build();
        when(tokenService.getUserId(any())).thenReturn(id);
        when(userRepository.findById(id)).thenReturn(Optional.of(user));
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> currentUserService.requireAdmin(request));
        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
    }

    @Test
    void requireAdminRefusesVisitorWith401() {
        when(tokenService.getUserId(any())).thenReturn(null);
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> currentUserService.requireAdmin(request));
        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
    }

    @Test
    void requireAdminAcceptsAdmin() {
        UUID id = UUID.randomUUID();
        User admin = User.builder().id(id).email("admin@test.local").role("ADMIN").build();
        when(tokenService.getUserId(any())).thenReturn(id);
        when(userRepository.findById(id)).thenReturn(Optional.of(admin));
        assertEquals(admin, currentUserService.requireAdmin(request));
    }
}
