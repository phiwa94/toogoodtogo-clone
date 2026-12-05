package com.fhtechnikum.toogodtogo_clone.security.jwt;

import com.fhtechnikum.toogodtogo_clone.security.UserPrincipal;
import org.springframework.security.authentication.AbstractAuthenticationToken;

// tells spring security: this request belongs to this user and the user is logged in
public class UserPrincipalAuthenticationToken extends AbstractAuthenticationToken {

    private final UserPrincipal userPrincipal;

    public UserPrincipalAuthenticationToken(UserPrincipal userPrincipal) {
        super(userPrincipal.getAuthorities());
        this.userPrincipal = userPrincipal;
        setAuthenticated(true);
    }

    @Override
    public Object getCredentials() {
        return null;
    }

    @Override
    public Object getPrincipal() {
        return userPrincipal;
    }

}
