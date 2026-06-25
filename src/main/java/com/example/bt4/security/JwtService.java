package com.example.bt4.security;

import java.security.Key;
import java.time.Instant;
import java.util.Date;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import com.example.bt4.entity.Student;

@Component
public class JwtService {
    private final Key signingKey;
    private final long accessMinutes;
    private final long refreshDays;

    JwtService(@Value("${app.jwt.secret}") String secret,
               @Value("${app.jwt.access-token-minutes}") long accessMinutes,
               @Value("${app.jwt.refresh-token-days}") long refreshDays) {
        String padded = java.util.Base64.getEncoder().encodeToString(secret.repeat(2).getBytes());
        this.signingKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(padded));
        this.accessMinutes = accessMinutes;
        this.refreshDays = refreshDays;
    }

    public String generateAccessToken(Student student, Long sessionId) {
        return buildToken(student, sessionId, accessMinutes * 60);
    }

    public String generateRefreshToken(Student student, Long sessionId) {
        return buildToken(student, sessionId, refreshDays * 24 * 60 * 60);
    }

    private String buildToken(Student student, Long sessionId, long seconds) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(student.getEmail())
                .claim("roles", student.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList())
                .claim("sessionId", sessionId)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(seconds)))
                .signWith(signingKey)
                .compact();
    }

    public String extractUsername(String token) {
        return getClaims(token).getSubject();
    }

    public Long extractSessionId(String token) {
        Number value = getClaims(token).get("sessionId", Number.class);
        return value.longValue();
    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        Claims claims = getClaims(token);
        return claims.getSubject().equals(userDetails.getUsername()) && claims.getExpiration().after(new Date());
    }

    private Claims getClaims(String token) {
        return Jwts.parser().verifyWith((javax.crypto.SecretKey) signingKey).build().parseSignedClaims(token).getPayload();
    }
}
