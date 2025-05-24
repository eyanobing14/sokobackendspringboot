package com.eyano.sokobackendspringboot.auth.repositories;

import com.eyano.sokobackendspringboot.auth.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface UserDetailsRepository extends JpaRepository<User, UUID> {
    User findByEmail(String username);
}