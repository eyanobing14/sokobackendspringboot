package com.eyano.sokobackendspringboot.auth.services;

import com.eyano.sokobackendspringboot.auth.entities.User;
import com.eyano.sokobackendspringboot.auth.repositories.UserDetailsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserService implements UserDetailsService {

    @Autowired
    private UserDetailsRepository userDetailsRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userDetailsRepository.findByEmail(username);
        if (null == user) {
            throw new UsernameNotFoundException("User Not Found :" + username);
        }
        return user;
    }
}