package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.Dtos.*;
import com.devconnect.DevConnect.exception.ApiException;
import com.devconnect.DevConnect.model.Role;
import com.devconnect.DevConnect.model.User;
import com.devconnect.DevConnect.repository.UserRepository;
import com.devconnect.DevConnect.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Locale;

@Service
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthService(UserRepository users, PasswordEncoder encoder, JwtService jwt) {
        this.users = users;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    /** The role comes from the calling endpoint, never from the request body. */
    @Transactional
    public UserResponse create(RegisterRequest r, Role role) {
        String email = r.email().toLowerCase(Locale.ROOT);
        if (users.existsByEmail(email)) throw ApiException.conflict("Email already registered");
        return UserResponse.of(users.save(new User(r.name(), email, encoder.encode(r.password()), role)));
    }

    public TokenResponse login(LoginRequest r) {
        User user = users.findByEmail(r.email().toLowerCase(Locale.ROOT))
                .filter(u -> encoder.matches(r.password(), u.getPasswordHash()))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Wrong email or password"));
        return new TokenResponse(jwt.issue(user), UserResponse.of(user));
    }
}