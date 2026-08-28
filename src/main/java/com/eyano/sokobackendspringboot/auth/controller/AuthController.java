package com.eyano.sokobackendspringboot.auth.controller;

import com.eyano.sokobackendspringboot.auth.config.JWTTokenHelper;
import com.eyano.sokobackendspringboot.auth.dto.LoginRequest;
import com.eyano.sokobackendspringboot.auth.dto.RegistrationRequest;
import com.eyano.sokobackendspringboot.auth.dto.RegistrationResponse;
import com.eyano.sokobackendspringboot.auth.dto.UserToken;
import com.eyano.sokobackendspringboot.auth.entities.User;
import com.eyano.sokobackendspringboot.auth.services.RegistrationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@CrossOrigin
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    AuthenticationManager authenticationManager;
    @Autowired
    RegistrationService registrationService;
    @Autowired
    UserDetailsService userDetailsService;
    @Autowired
    JWTTokenHelper jwtTokenHelper;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
        try {
            Authentication authentication = UsernamePasswordAuthenticationToken.unauthenticated(loginRequest.getUserName(), loginRequest.getPassword());
            Authentication authenticationResponse = this.authenticationManager.authenticate(authentication);
            if (authenticationResponse.isAuthenticated()) {
                User user = (User) authenticationResponse.getPrincipal();
                if (!user.isEnabled()) {
                    return new ResponseEntity<>(new ErrorResponse("User account is disabled"), HttpStatus.FORBIDDEN);
                }
                String token = jwtTokenHelper.generateToken(user.getUsername());
                UserToken userToken = UserToken.builder().token(token).build();
                return new ResponseEntity<>(userToken, HttpStatus.OK);
            }
            return new ResponseEntity<>(new ErrorResponse("Authentication failed"), HttpStatus.UNAUTHORIZED);
        } catch (BadCredentialsException e) {
            return new ResponseEntity<>(new ErrorResponse("Invalid username or password"), HttpStatus.UNAUTHORIZED);
        } catch (DisabledException e) {
            return new ResponseEntity<>(new ErrorResponse("User account is disabled"), HttpStatus.FORBIDDEN);
        } catch (Exception e) {
            return new ResponseEntity<>(new ErrorResponse("Internal server error during authentication"), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping("/register")
    public ResponseEntity<RegistrationResponse> register(@RequestBody RegistrationRequest request) {
        try {
            RegistrationResponse registrationResponse = registrationService.createUser(request);
            if (registrationResponse.getCode() == 200) {
                return new ResponseEntity<>(registrationResponse, HttpStatus.CREATED);
            } else if (registrationResponse.getCode() == 409) {
                return new ResponseEntity<>(registrationResponse, HttpStatus.CONFLICT);
            } else {
                return new ResponseEntity<>(registrationResponse, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            return new ResponseEntity<>(new RegistrationResponse(500, "Internal server error during registration"), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping("/verify")
    public ResponseEntity<?> verifyCode(@RequestBody Map<String, String> map) {
        try {
            String userName = map.get("userName");
            String code = map.get("code");

            if (userName == null || code == null) {
                return new ResponseEntity<>(new ErrorResponse("Missing username or verification code"), HttpStatus.BAD_REQUEST);
            }

            User user = (User) userDetailsService.loadUserByUsername(userName);
            if (user == null) {
                return new ResponseEntity<>(new ErrorResponse("User not found"), HttpStatus.NOT_FOUND);
            }

            if (user.getVerificationCode().equals(code)) {
                registrationService.verifyUser(userName);
                return new ResponseEntity<>(HttpStatus.OK);
            }
            return new ResponseEntity<>(new ErrorResponse("Invalid verification code"), HttpStatus.UNAUTHORIZED);
        } catch (Exception e) {
            return new ResponseEntity<>(new ErrorResponse("Internal server error during verification"), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // Helper class for error responses
    private static class ErrorResponse {
        private final String message;

        public ErrorResponse(String message) {
            this.message = message;
        }

        public String getMessage() {
            return message;
        }
    }
}