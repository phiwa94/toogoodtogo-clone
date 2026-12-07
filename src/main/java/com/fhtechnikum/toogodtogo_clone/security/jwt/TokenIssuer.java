package com.fhtechnikum.toogodtogo_clone.security.jwt;

import java.util.UUID;

// interface because there could be more than one way to create a token (see security slides)
public interface TokenIssuer {
    String issue(UUID userId, String username, String role);
}
