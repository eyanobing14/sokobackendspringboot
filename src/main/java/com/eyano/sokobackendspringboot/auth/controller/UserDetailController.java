package com.eyano.sokobackendspringboot.auth.controller;

import com.eyano.sokobackendspringboot.auth.dto.AuthorityDto;
import com.eyano.sokobackendspringboot.auth.dto.UserDetailsDto;
import com.eyano.sokobackendspringboot.auth.entities.User;
import com.eyano.sokobackendspringboot.auth.entities.Authority;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.stream.Collectors;

@RestController
@CrossOrigin
@RequestMapping("/api/user")
public class UserDetailController {

    private static final Logger logger = LoggerFactory.getLogger(UserDetailController.class);

    @Autowired
    private UserDetailsService userDetailsService;

    @GetMapping("/profile")
    public ResponseEntity<?> getUserProfile(Principal principal) {
        User user = (User) userDetailsService.loadUserByUsername(principal.getName());
        if (null == user) {
            logger.warn("User not found for principal: {}", principal.getName());
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }
        logger.info("Retrieved user with phoneNumber: {}", user.getPhoneNumber());
        UserDetailsDto userDetailsDto = UserDetailsDto.builder()
                .id(user.getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())
                .authorityList(user.getAuthorities().stream()
                        .map(authority -> AuthorityDto.builder()
                                .id(((Authority) authority).getId())
                                .roleCode(((Authority) authority).getAuthority())
                                .roleDescription(((Authority) authority).getRoleDescription())
                                .authority(authority.getAuthority())
                                .build())
                        .collect(Collectors.toList()))
                .build();
        return new ResponseEntity<>(userDetailsDto, HttpStatus.OK);
    }
}