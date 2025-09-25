// src/main/java/com/example/movies/web/AuthController.java
package com.example.movies.web;

import com.example.movies.service.AuthService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

record LoginRequest(String username, String password) {}
record RefreshTokenRequest(String refreshToken) {}
// register için kendi DTO’n varsa kullan; yoksa aşağıyı aç:
// record RegisterRequest(String username, String email, String password) {}

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    @org.springframework.beans.factory.annotation.Value("${app.cookies.secure:false}") // local için false
    private boolean secureCookies;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody LoginRequest req,
                                                     HttpServletResponse response) {
        try {
            Map<String, String> tokens = authService.login(req.username(), req.password());

            Cookie accessCookie = new Cookie("accessToken", tokens.get("accessToken"));
            accessCookie.setHttpOnly(true);
            accessCookie.setSecure(secureCookies);
            accessCookie.setPath("/");
            accessCookie.setMaxAge(15 * 60);
            response.addCookie(accessCookie);

            Cookie refreshCookie = new Cookie("refreshToken", tokens.get("refreshToken"));
            refreshCookie.setHttpOnly(true);
            refreshCookie.setSecure(secureCookies);
            refreshCookie.setPath("/");
            refreshCookie.setMaxAge(7 * 24 * 60 * 60);
            response.addCookie(refreshCookie);

            return ResponseEntity.ok(tokens);
        } catch (org.springframework.security.core.AuthenticationException ex) {
            System.err.println("Authentication failed for user=" + req.username() + " : " + ex.getMessage());
            return ResponseEntity.status(401).body(Map.of("status", "error", "message", ex.getMessage()));
        } catch (RuntimeException ex) {
            System.err.println("Login error for user=" + req.username() + " : " + ex.getMessage());
            return ResponseEntity.status(400).body(Map.of("status", "error", "message", ex.getMessage()));
        }
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        try {
            authService.register(request);
            return ResponseEntity.ok(Map.of(
                "status", "success",
                "message", "User registered successfully"
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of(
                "status", "error",
                "message", e.getMessage()
            ));
        }
    }

    @PostMapping("/refresh")
    public ResponseEntity<Map<String, String>> refreshToken(HttpServletRequest request,
                                                            HttpServletResponse response) {
        String refreshToken = getCookieValue(request, "refreshToken");
        if (refreshToken == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Refresh token not found"));
        }

        Map<String, String> tokens = authService.refreshToken(refreshToken);

        Cookie accessCookie = new Cookie("accessToken", tokens.get("accessToken"));
        accessCookie.setHttpOnly(true);
        accessCookie.setSecure(secureCookies);
        accessCookie.setPath("/");
        accessCookie.setMaxAge(15 * 60);
        response.addCookie(accessCookie);

        Cookie refreshCookie = new Cookie("refreshToken", tokens.get("refreshToken"));
        refreshCookie.setHttpOnly(true);
        refreshCookie.setSecure(secureCookies);
        refreshCookie.setPath("/");
        refreshCookie.setMaxAge(7 * 24 * 60 * 60);
        response.addCookie(refreshCookie);

        tokens.remove("accessToken");
        tokens.remove("refreshToken");
        tokens.put("status", "success");
        tokens.put("message", "Tokens refreshed successfully");

        return ResponseEntity.ok(tokens);
    }

    @GetMapping("/status")
    public ResponseEntity<?> getAuthStatus(HttpServletRequest request) {
        String username = authService.getUsernameFromToken(request);
        if (username != null) {
            return ResponseEntity.ok(Map.of("username", username, "isAuthenticated", true));
        }
        return ResponseEntity.status(401).body(Map.of("isAuthenticated", false));
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout(HttpServletResponse response) {
        Cookie accessCookie = new Cookie("accessToken", "");
        accessCookie.setHttpOnly(true);
        accessCookie.setPath("/");
        accessCookie.setMaxAge(0);
        response.addCookie(accessCookie);

        Cookie refreshCookie = new Cookie("refreshToken", "");
        refreshCookie.setHttpOnly(true);
        refreshCookie.setPath("/");
        refreshCookie.setMaxAge(0);
        response.addCookie(refreshCookie);

        return ResponseEntity.ok(Map.of("status", "success", "message", "Logout successful"));
    }

    private String getCookieValue(HttpServletRequest request, String cookieName) {
        if (request.getCookies() != null) {
            for (Cookie cookie : request.getCookies()) {
                if (cookieName.equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }
        return null;
    }
}
