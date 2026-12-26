package net.barnowlstudio.food_waste_backend.config.security;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;

@Service
public class JwtService {
    private static final String ISSUER = "foodie-planner-api";

    private final SecretKey signingKey;
    private final Duration accessTokenLifetime;
    private final JwtParser jwtParser;

    public JwtService(JwtProperties jwtProperties) {
        signingKey = Keys.hmacShaKeyFor(jwtProperties.secret().getBytes(StandardCharsets.UTF_8));
        accessTokenLifetime = jwtProperties.accessTokenLifetime();
        jwtParser = Jwts.parser()
                .verifyWith(signingKey)
                .requireIssuer(ISSUER)
                .build();
    }

    public String generateAccessToken(Long userId) {
        Instant now = Instant.now();

        return Jwts.builder()
                .subject(String.valueOf(userId))
                .issuer(ISSUER)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(accessTokenLifetime)))
                .signWith(signingKey)
                .compact();
    }

    /** Empty for any token that can't be trusted: expired, tampered with, or not one of ours. */
    public Optional<Long> parseUserId(String token) {
        try {
            String subject = jwtParser.parseSignedClaims(token).getPayload().getSubject();
            return Optional.of(Long.parseLong(subject));
        } catch (JwtException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
