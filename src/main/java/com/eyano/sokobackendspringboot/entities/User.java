package com.eyano.sokobackendspringboot.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false, unique = true)
    private String email;

    @JsonIgnore
    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private String firstName;

    @Column(nullable = false)
    private String lastName;

    private String phoneNumber;

    @Column(nullable = false)
    private String role = "USER";

    private boolean verified;

    @JsonIgnore
    private String verificationCode;

    public List<String> getRoles() {
        if (role == null || role.isBlank()) {
            return List.of("USER");
        }
        return Arrays.asList(role.split(","));
    }

    public String getPhone() {
        return phoneNumber;
    }
}
