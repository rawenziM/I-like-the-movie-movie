package com.example.movies.config;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service
public class JwtService {

    // JWT signing secret. Use jwt.secret from properties or a safe default for local dev.
    @Value("${jwt.secret:change-me-dev-secret-please-update}")
    private String secret;

    // Access token - kısa süreli (15 dakika)
    @Value("${app.jwt.access-exp-min:15}")
    private long accessExpMin;
    
    // Refresh token - uzun süreli (7 gün)  
    @Value("${app.jwt.refresh-exp-min:10080}") // 7 days = 7*24*60
    private long refreshExpMin;

    public String generateAccessToken(String username) {
        long now = System.currentTimeMillis();
        Date issuedAt = new Date(now);
        Date exp = new Date(now + accessExpMin * 60_000L);

        return Jwts.builder()
                .setSubject(username)
                .setIssuedAt(issuedAt)
                .setExpiration(exp)
                .claim("type", "access")
                .signWith(key(), SignatureAlgorithm.HS256)
                .compact();
    }
    
    public String generateRefreshToken(String username) {
        long now = System.currentTimeMillis();
        Date issuedAt = new Date(now);
        Date exp = new Date(now + refreshExpMin * 60_000L);

        return Jwts.builder()
                .setSubject(username)
                .setIssuedAt(issuedAt)
                .setExpiration(exp)
                .claim("type", "refresh")
                .signWith(key(), SignatureAlgorithm.HS256)
                .compact();
    }

    public String generate(String username) {
        return generateAccessToken(username);
    }

    public String extractUsername(String token) {
        //return parser().parseClaimsJws(token).getBody().getSubject();
        return extractClaim(token, Claims::getSubject);
// ...existing code...

    }
    
    public <T> T extractClaim(String token, java.util.function.Function<Claims, T> claimsResolver) {
        final Claims claims = parser().parseClaimsJws(token).getBody();
        return claimsResolver.apply(claims);
    }
    public String extractTokenType(String token) {
        try {
            Claims claims = parser().parseClaimsJws(token).getBody();
            return (String) claims.get("type");
        } catch (JwtException | IllegalArgumentException e) {
            return null;
        }
    }

    public boolean isValid(String token, String username) {
        try {
            Claims c = parser().parseClaimsJws(token).getBody();
            return username.equals(c.getSubject()) && c.getExpiration().after(new Date());
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }
    
    public boolean isAccessToken(String token) {
        return "access".equals(extractTokenType(token));
    }
    
    public boolean isRefreshToken(String token) {
        return "refresh".equals(extractTokenType(token));
    }

    private JwtParser parser() {
    return Jwts.parserBuilder().setSigningKey(key()).build();
    }

    private SecretKey key() {
    String keyString = (secret != null && !secret.isBlank()) ? secret : "change-me-dev-secret-please-update";
    return Keys.hmacShaKeyFor(keyString.getBytes(StandardCharsets.UTF_8));
    }

    public String getTokenFromCookie(HttpServletRequest request, String cookieName) {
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
