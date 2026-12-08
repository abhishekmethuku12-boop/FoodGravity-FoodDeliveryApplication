package com.foodgravity.customer.security;

import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

    private final SecretKey signingKey;

    private final long jwtExpiration;

    public JwtService(
            @Value("${app.jwt.secret}") String jwtSecret,
            @Value("${app.jwt.expiration}") long jwtExpiration) {

        this.signingKey = Keys.hmacShaKeyFor(
                Decoders.BASE64.decode(jwtSecret)
        );

        this.jwtExpiration = jwtExpiration;
    }

    // 1. Generate JWT token
    public String generateToken(String email) {

        Date currentTime = new Date();

        Date expirationTime = new Date(
                currentTime.getTime() + jwtExpiration
        );

        return Jwts.builder()
                .subject(email)
                .issuedAt(currentTime)
                .expiration(expirationTime)
                .signWith(signingKey)
                .compact();
    }

    // 2. Extract email from JWT token
    public String extractUsername(String token) {

        return extractAllClaims(token).getSubject();
    }

    // 3. Validate JWT token
    public boolean isTokenValid(String token, String email) {

        try {

            String tokenEmail = extractUsername(token);

            return tokenEmail.equals(email);

        } catch (io.jsonwebtoken.JwtException |
                 IllegalArgumentException exception) {

            return false;
        }
    }

    // 4. Extract all claims from JWT token
    private Claims extractAllClaims(String token) {

        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}