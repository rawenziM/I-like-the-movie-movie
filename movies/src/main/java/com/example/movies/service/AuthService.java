// src/main/java/com/example/movies/service/AuthService.java
package com.example.movies.service;

import com.example.movies.config.JwtService;
import com.example.movies.domain.Role;
import com.example.movies.domain.User;
import com.example.movies.repo.RoleRepository;
import com.example.movies.repo.UserRepo;
import com.example.movies.web.RegisterRequest;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

@Service
public class AuthService {

    private final UserRepo userRepo;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final DaoAuthenticationProvider authenticationProvider;

    private static final Pattern PASSWORD_PATTERN =
            Pattern.compile("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$");

    public AuthService(UserRepo userRepo,
                       RoleRepository roleRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       DaoAuthenticationProvider authenticationProvider) {
        this.userRepo = userRepo;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationProvider = authenticationProvider;
    }

    @Transactional(readOnly = true)
    public Map<String, String> login(String username, String password) {
        Authentication authReq = new UsernamePasswordAuthenticationToken(username, password);
        Authentication authRes = authenticationProvider.authenticate(authReq);
        if (authRes == null || !authRes.isAuthenticated()) {
            throw new BadCredentialsException("Bad credentials");
        }
        SecurityContextHolder.getContext().setAuthentication(authRes);

        User user = userRepo.findByUsername(username)
                .orElseThrow(() -> new BadCredentialsException("User not found"));

        return generateTokens(user);
    }

    @Transactional
    public User register(RegisterRequest request) {
        if (!isPasswordValid(request.password())) {
            throw new IllegalArgumentException("Password does not meet policy");
        }
        if (userRepo.existsByUsername(request.username())) {
            throw new IllegalArgumentException("Username already taken");
        }
        if (userRepo.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email already in use");
        }

        Role userRole = roleRepository.findByName("USER")
                .orElseThrow(() -> new IllegalStateException("Role USER not found"));

        User user = new User();
        user.setUsername(request.username());
        user.setEmail(request.email());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(userRole);

        return userRepo.save(user);
    }

    @Transactional(readOnly = true)
    public Map<String, String> refreshToken(String refreshToken) {
        try {
            if (!jwtService.isRefreshToken(refreshToken)) {
                throw new IllegalArgumentException("Invalid refresh token type");
            }
            String username = jwtService.extractUsername(refreshToken);
            Optional<User> userOpt = userRepo.findByUsername(username);

            if (userOpt.isPresent() && jwtService.isValid(refreshToken, username)) {
                Map<String, String> tokens = new HashMap<>();
                tokens.put("accessToken", jwtService.generateAccessToken(username));
                tokens.put("refreshToken", jwtService.generateRefreshToken(username));
                tokens.put("tokenType", "Bearer");
                return tokens;
            }
        } catch (Exception e) {
            throw new BadCredentialsException("Invalid refresh token");
        }
        throw new BadCredentialsException("Token refresh failed");
    }

    @Transactional(readOnly = true)
    public boolean validateAccessToken(String token, String username) {
        return jwtService.isAccessToken(token) && jwtService.isValid(token, username);
    }

    @Transactional(readOnly = true)
    public String getUsernameFromToken(HttpServletRequest request) {
        String token = jwtService.getTokenFromCookie(request, "accessToken");
        if (token == null) return null;
        try {
            String username = jwtService.extractUsername(token);
            return jwtService.isValid(token, username) ? username : null;
        } catch (Exception e) {
            return null;
        }
    }

    private boolean isPasswordValid(String password) {
        return password != null && PASSWORD_PATTERN.matcher(password).matches();
    }

    private Map<String, String> generateTokens(User user) {
        Map<String, String> tokens = new HashMap<>();
        tokens.put("accessToken", jwtService.generateAccessToken(user.getUsername()));
        tokens.put("refreshToken", jwtService.generateRefreshToken(user.getUsername()));
        tokens.put("tokenType", "Bearer");
        return tokens;
    }
}
