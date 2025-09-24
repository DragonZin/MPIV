package com.mpiv.mpiv.security;

import java.time.Instant;
import java.util.Date;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;

@Service
public class JwtService {

    private final Algorithm algorithm;
    private final JWTVerifier verifier;
    private final long expirationSeconds;

    public JwtService(@Value("${security.jwt.secret}") String secret,
                      @Value("${security.jwt.expiration:3600}") long expirationSeconds) {
        this.algorithm = Algorithm.HMAC256(secret);
        this.verifier = JWT.require(algorithm).build();
        this.expirationSeconds = expirationSeconds;
    }

    public String generateToken(String subject) {
        Instant now = Instant.now();
        return JWT.create()
                .withSubject(subject)
                .withIssuedAt(Date.from(now))
                .withExpiresAt(Date.from(now.plusSeconds(expirationSeconds)))
                .sign(algorithm);
    }

    public DecodedJWT decode(String token) {
        return verifier.verify(token);
    }

    public boolean isTokenValid(DecodedJWT decodedJWT, UserDetails userDetails) {
        Instant expiresAt = decodedJWT.getExpiresAtAsInstant();
        return decodedJWT.getSubject() != null
                && decodedJWT.getSubject().equalsIgnoreCase(userDetails.getUsername())
                && (expiresAt == null || expiresAt.isAfter(Instant.now()));
    }
}
