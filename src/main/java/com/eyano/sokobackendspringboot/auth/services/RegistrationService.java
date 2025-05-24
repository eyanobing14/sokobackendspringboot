package com.eyano.sokobackendspringboot.auth.services;

import com.eyano.sokobackendspringboot.auth.dto.RegistrationRequest;
import com.eyano.sokobackendspringboot.auth.dto.RegistrationResponse;
import com.eyano.sokobackendspringboot.auth.entities.User;
import com.eyano.sokobackendspringboot.auth.helper.VerificationCodeGenerator;
import com.eyano.sokobackendspringboot.auth.repositories.UserDetailsRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class RegistrationService {

    private static final Logger logger = LoggerFactory.getLogger(RegistrationService.class);

    @Autowired
    private UserDetailsRepository userDetailsRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private AuthorityService authorityService;
    @Autowired
    private EmailService emailService;

    public RegistrationResponse createUser(RegistrationRequest request) {
        logger.info("Received registration request with phoneNumber: {}", request.getPhoneNumber());

        User existing = userDetailsRepository.findByEmail(request.getEmail());

        if (null != existing) {
            logger.warn("Email already exists: {}", request.getEmail());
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
            user.setPhoneNumber(request.getPhoneNumber()); // Ensure phoneNumber is set
            user.setEnabled(false);
            user.setPassword(passwordEncoder.encode(request.getPassword()));
            user.setProvider("manual");

            String code = VerificationCodeGenerator.generateCode();
            user.setVerificationCode(code);
            user.setAuthorities(authorityService.getUserAuthority());

            logger.info("Saving user with phoneNumber: {}", user.getPhoneNumber());
            userDetailsRepository.save(user);

            // calling sending mail method
            emailService.sendMail(user);

            return RegistrationResponse.builder()
                    .code(200)
                    .message("User created")
                    .build();

        } catch (Exception e) {
            logger.error("Error creating user: {}", e.getMessage(), e);
            throw new RuntimeException(e.getMessage(), e.getCause());
        }
    }

    public void verifyUser(String userName) {
        User user = userDetailsRepository.findByEmail(userName);
        user.setEnabled(true);
        userDetailsRepository.save(user);
    }
}