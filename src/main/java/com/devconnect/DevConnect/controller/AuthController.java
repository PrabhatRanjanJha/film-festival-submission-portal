package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.Dtos.*;
import com.devconnect.DevConnect.model.Role;
import com.devconnect.DevConnect.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
public class AuthController {
    private final AuthService auth;

    public AuthController(AuthService auth) { this.auth = auth; }

    @PostMapping("/api/auth/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterRequest r) {
        return auth.create(r, Role.FILMMAKER);
    }

    @PostMapping("/api/auth/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest r) {
        return auth.login(r);
    }

    @PostMapping("/api/users/reviewers")
    @PreAuthorize("hasRole('ORGANIZER')")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse createReviewer(@Valid @RequestBody RegisterRequest r) {
        return auth.create(r, Role.REVIEWER);
    }
}