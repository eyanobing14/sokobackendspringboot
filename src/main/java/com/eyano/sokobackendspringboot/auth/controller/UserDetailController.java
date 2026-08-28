package com.eyano.sokobackendspringboot.auth.controller;

import com.eyano.sokobackendspringboot.auth.dto.AuthorityDto;
import com.eyano.sokobackendspringboot.auth.dto.UpdateProfileRequest;
import com.eyano.sokobackendspringboot.auth.dto.UserDetailsDto;
import com.eyano.sokobackendspringboot.auth.entities.User;
import com.eyano.sokobackendspringboot.auth.entities.Authority;
import com.eyano.sokobackendspringboot.auth.repositories.UserDetailsRepository;
import com.eyano.sokobackendspringboot.entities.Order;
import com.eyano.sokobackendspringboot.repositories.OrderRepository;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@CrossOrigin
@RequestMapping("/api/user")
public class UserDetailController {

    private static final Logger logger = LoggerFactory.getLogger(UserDetailController.class);

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private UserDetailsRepository userDetailsRepository;

    @Autowired
    private OrderRepository orderRepository;

    @GetMapping("/profile")
    public ResponseEntity<?> getUserProfile(Principal principal) {
        User user = (User) userDetailsService.loadUserByUsername(principal.getName());
        if (null == user) {
            logger.warn("User not found for principal: {}", principal.getName());
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }
        logger.info("Retrieved user profile: {}", user.getEmail());
        UserDetailsDto userDetailsDto = buildUserDetailsDto(user);
        return new ResponseEntity<>(userDetailsDto, HttpStatus.OK);
    }

    @PutMapping("/profile")
    public ResponseEntity<?> updateProfile(
            @Valid @RequestBody UpdateProfileRequest request,
            Principal principal) {
        User user = (User) userDetailsService.loadUserByUsername(principal.getName());
        if (null == user) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }

        if (request.getFirstName() != null) {
            user.setFirstName(request.getFirstName());
        }
        if (request.getLastName() != null) {
            user.setLastName(request.getLastName());
        }
        if (request.getEmail() != null && !request.getEmail().equals(user.getEmail())) {
            User existingUser = userDetailsRepository.findByEmail(request.getEmail());
            if (existingUser != null) {
                return new ResponseEntity<>("Email already in use", HttpStatus.CONFLICT);
            }
            user.setEmail(request.getEmail());
        }
        if (request.getPhoneNumber() != null) {
            user.setPhoneNumber(request.getPhoneNumber());
        }

        user.setUpdatedOn(java.time.LocalDateTime.now());
        userDetailsRepository.save(user);

        logger.info("Profile updated for user: {}", user.getEmail());
        UserDetailsDto userDetailsDto = buildUserDetailsDto(user);
        return new ResponseEntity<>(userDetailsDto, HttpStatus.OK);
    }

    @GetMapping("/orders")
    public ResponseEntity<?> getUserOrders(Principal principal) {
        User user = (User) userDetailsService.loadUserByUsername(principal.getName());
        if (null == user) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }

        List<Order> orders = orderRepository.findByUserOrderByOrderDateDesc(user);
        return new ResponseEntity<>(orders, HttpStatus.OK);
    }

    private UserDetailsDto buildUserDetailsDto(User user) {
        return UserDetailsDto.builder()
                .id(user.getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())
                .addressList(user.getAdressList())
                .authorityList(user.getAuthorities().stream()
                        .map(authority -> AuthorityDto.builder()
                                .id(((Authority) authority).getId())
                                .roleCode(((Authority) authority).getAuthority())
                                .roleDescription(((Authority) authority).getRoleDescription())
                                .authority(authority.getAuthority())
                                .build())
                        .collect(Collectors.toList()))
                .build();
    }
}
