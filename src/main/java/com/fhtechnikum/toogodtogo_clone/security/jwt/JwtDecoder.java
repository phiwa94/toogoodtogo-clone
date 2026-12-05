package com.fhtechnikum.toogodtogo_clone.security.jwt;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

// checks the token: was it signed with our secret and is it still valid
@Component
@RequiredArgsConstructor
public class JwtDecoder {
    private final JwtProperties jwtProperties;

    public DecodedJWT decode(String token) {
        // verify throws an exception if the signature is wrong or the token is expired
        return JWT.require(Algorithm.HMAC256(jwtProperties.getSecret()))
                .build().verify(token);
    }
}
