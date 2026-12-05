package com.fhtechnikum.toogodtogo_clone.security;

import lombok.Getter;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;

import java.util.List;
import java.util.UUID;

// the logged in user as spring security sees it
// extends the spring user with our own fields id and role
@Getter
public class UserPrincipal extends User {
    private UUID id;
    private String role;

    public UserPrincipal(UUID id, String username, String password, String role) {
        // the role becomes the authority of the user (e.g. ROLE_USER)
        super(username, password, List.of(new SimpleGrantedAuthority(role)));
        this.id = id;
        this.role = role;
    }
}
