package com.tecnocampus.stickercollectionapp.application.service;

import com.tecnocampus.stickercollectionapp.application.dto.UserRegistration;
import com.tecnocampus.stickercollectionapp.application.exceptions.InvalidActionException;
import com.tecnocampus.stickercollectionapp.application.exceptions.InvalidParamsException;
import com.tecnocampus.stickercollectionapp.domain.User;
import com.tecnocampus.stickercollectionapp.persistence.UserRepository;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Base64;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    private final AuthenticationManager authenticationManager;

    private static final Logger LOG = LoggerFactory.getLogger(AuthService.class);

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder,
                       TokenService tokenService, AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
        this.authenticationManager = authenticationManager;
    }

    public String registerUser(@Valid UserRegistration userRegistration) throws InvalidActionException {
        // Check if user already exists
        if (userRepository.findById(userRegistration.email()).isPresent()) {
            throw new InvalidActionException("User with this email already exists");
        }
        // Create a User entity from the DTO
        User user = new User(
                userRegistration.name(),
                userRegistration.secondName(),
                userRegistration.email(),
                passwordEncoder.encode(userRegistration.password()),
                userRegistration.birthDate(),
                LocalDate.now() // Date of registration
        );
        // Save the user to the database
        userRepository.save(user);
        // Authenticate the user
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(userRegistration.email(), userRegistration.password())
        );
        // Generate and return a token
        String token = tokenService.generateToken(authentication);
        LOG.info("User registered and token generated for email: {}", userRegistration.email());
        return token;
    }

    public String login(String authorization) throws InvalidParamsException {
        try {
            // Decode Basic Auth header
            String[] credentials = extractCredentials(authorization);
            String email = credentials[0];
            String password = credentials[1];
            // Authenticate the user
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email, password)
            );
            // Generate and return a token
            String token = tokenService.generateToken(authentication);
            LOG.info("Token granted for user: {}", email);
            return token;
        } catch (AuthenticationException e) {
            throw new InvalidParamsException("Invalid username or password");
        }
    }

    // Utility method to extract Basic Auth credentials
    private String[] extractCredentials(String authorizationHeader) {
        if (authorizationHeader == null || !authorizationHeader.startsWith("Basic ")) {
            throw new RuntimeException("Invalid Authorization header");
        }
        String base64Credentials = authorizationHeader.substring(6);
        String credentials = new String(Base64.getDecoder().decode(base64Credentials));
        return credentials.split(":", 2); // Split into "username:password"
    }
}
