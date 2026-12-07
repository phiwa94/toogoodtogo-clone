package com.fhtechnikum.toogodtogo_clone.security.jwt;

import com.fhtechnikum.toogodtogo_clone.security.UserPrincipal;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.springframework.stereotype.Component;

import java.util.UUID;

// turns the data of the token back into our UserPrincipal
// no database query needed, everything is in the token
@Component
public class JwtToPrincipalConverter {

    public UserPrincipal convert(DecodedJWT decodedJWT) {
        return new UserPrincipal(UUID.fromString(decodedJWT.getSubject()),
                decodedJWT.getClaim("username").asString(),
                // the password is not needed anymore after the login
                "",
                decodedJWT.getClaim("role").asString()
        );
    }
}
