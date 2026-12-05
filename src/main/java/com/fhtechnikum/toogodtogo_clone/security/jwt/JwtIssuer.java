package com.fhtechnikum.toogodtogo_clone.security.jwt;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

// creates the jwt after a successful login
@Component
@RequiredArgsConstructor
public class JwtIssuer implements TokenIssuer {
    private final JwtProperties jwtProperties;

    @Override
    public String issue(UUID userId, String username, String role) {
        return JWT.create()
                // subject: who the token belongs to
                .withSubject(String.valueOf(userId))
                // the token is valid for one day
                .withExpiresAt(Instant.now().plus(Duration.of(1, ChronoUnit.DAYS)))
                // claims: extra data, so we do not have to ask the database on every request
                .withClaim("username", username)
                .withClaim("role", role)
                // signature with HMAC SHA256 and our secret, nobody can change the token without it
                .sign(Algorithm.HMAC256(jwtProperties.getSecret()));
    }
}
