package com.adsummarybeast.adsummarybeast.service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;


import java.security.Key;
import java.util.Date;

@Service
public class JwtService {
    public JwtService(){}

    private final Key key = Keys.secretKeyFor(SignatureAlgorithm.HS256); // or load from env

    // Generate a JWT token with an email or user id
    public String generateToken(String email) {
        long expirationMillis = 24 * 60 * 60 * 1000; // 1 day

        return Jwts.builder()
                .setSubject(email)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expirationMillis))
                .signWith(key)
                .compact();
    }

    // Parse token
    public String extractEmail(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }
}
