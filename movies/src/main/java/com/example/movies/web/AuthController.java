package com.example.movies.web;

import com.example.movies.config.JwtService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;;;  

record LoggingRequest(String username, String password) {}  
record LoginRequest(String username, String password) {}
record LoginResponse(String token, String username) {}


@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authManager;
    private final JwtService jwtService;
    
    public AuthController(AuthenticationManager authManager, JwtService jwtService) {
        this.authManager = authManager;
        this.jwtService = jwtService;
    }
    
   @PostMapping("/login")
  public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest req){
    Authentication a = new UsernamePasswordAuthenticationToken(req.username(), req.password());
    a = authManager.authenticate(a);                 // yanlışsa 401 fırlatır
    
    // JWT token oluştur
    String token = jwtService.generate(req.username());
    
    return ResponseEntity.ok(new LoginResponse(token, req.username()));
  }
}