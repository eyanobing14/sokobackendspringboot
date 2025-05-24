package com.eyano.sokobackendspringboot.auth.services;

import com.eyano.sokobackendspringboot.auth.dto.RegistrationRequest;
import com.eyano.sokobackendspringboot.auth.dto.RegistrationResponse;
import com.eyano.sokobackendspringboot.auth.entities.User;
import com.eyano.sokobackendspringboot.auth.helper.VerificationCodeGenerator;
import com.eyano.sokobackendspringboot.auth.repositories.UserDetailsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class RegistrationService {

    @Autowired
    private UserDetailsRepository userDetailsRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private AuthorityService authorityService;
    @Autowired
    private EmailService emailService;

    public RegistrationResponse createUser(RegistrationRequest request) {

        User existing = userDetailsRepository.findByEmail(request.getEmail());

        if (null != existing) {
            return RegistrationResponse.builder()
                    .code(400)
                    .message("Email Already Exist")
                    .build();
        }
        try {
            User user = new User();
            user.setFirstName(request.getFirstName());
            user.setLastName(request.getLastName());
            user.setEmail(request.getEmail());
            user.setEnabled(false);
            user.setPassword(passwordEncoder.encode(request.getPassword()));
            user.setProvider("manual");

            String code = VerificationCodeGenerator.generateCode();

            user.setVerificationCode(code);
            user.setAuthorities(authorityService.getUserAuthority());
            userDetailsRepository.save(user);

            // calling sending mail method
            emailService.sendMail(user);

            return RegistrationResponse.builder()
                    .code(200)
                    .message("User created")
                    .build();

        } catch (Exception e) {
            System.out.println(e.getMessage());
            throw new RuntimeException(e.getMessage(), e.getCause());
        }
    }

    public void verifyUser(String userName) {
        User user=userDetailsRepository.findByEmail(userName);
        user.setEnabled(true);
        userDetailsRepository.save(user);
    }
}