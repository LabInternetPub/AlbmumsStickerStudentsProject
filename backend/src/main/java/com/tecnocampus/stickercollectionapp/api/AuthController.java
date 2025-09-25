package com.tecnocampus.stickercollectionapp.api;

import com.tecnocampus.stickercollectionapp.application.dto.UserRegistration;
import com.tecnocampus.stickercollectionapp.application.exceptions.InvalidActionException;
import com.tecnocampus.stickercollectionapp.application.exceptions.InvalidParamsException;
import com.tecnocampus.stickercollectionapp.application.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    @Autowired
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // Sprint 1 - Student 1 - Task 1
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public String registerUser(@Valid @RequestBody UserRegistration userRegistration) throws InvalidActionException {
        return authService.registerUser(userRegistration);
    }

    // Sprint 3 - Student 1 - Task 1
    @PostMapping("/login")
    public String login(@RequestHeader("Authorization") String authorization) throws InvalidParamsException {
        return authService.login(authorization);
    }
}
