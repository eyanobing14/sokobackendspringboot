package com.eyano.sokobackendspringboot.auth.services;

import com.eyano.sokobackendspringboot.auth.entities.Authority;
import com.eyano.sokobackendspringboot.auth.repositories.AuthorityRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class AuthorityService {

    @Autowired
    private AuthorityRepository authorityRepository;

    @PostConstruct
    public void initAuthorities() {
        if (authorityRepository.findByRoleCode("USER") == null) {
            createAuthority("USER", "Standard user role");
        }
    }

    public List<Authority> getUserAuthority() {
        List<Authority> authorities = new ArrayList<>();
        Authority authority = authorityRepository.findByRoleCode("USER");
        if (authority != null) {
            authorities.add(authority);
        } else {
            System.err.println("Warning: USER role not found in database");
        }
        return authorities;
    }

    public Authority createAuthority(String role, String description) {
        Authority authority = Authority.builder()
                .roleCode(role)
                .roleDescription(description)
                .build();
        return authorityRepository.save(authority);
    }
}