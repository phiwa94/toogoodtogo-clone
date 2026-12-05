package com.fhtechnikum.toogodtogo_clone.service;

import com.fhtechnikum.toogodtogo_clone.dto.TokenRequestDto;
import com.fhtechnikum.toogodtogo_clone.dto.TokenResponseDto;
import com.fhtechnikum.toogodtogo_clone.security.UserPrincipal;
import com.fhtechnikum.toogodtogo_clone.security.jwt.TokenIssuer;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final TokenIssuer tokenIssuer;

    private final AuthenticationManager authenticationManager;

    public TokenResponseDto authenticate(TokenRequestDto authRequest) {
        // checks username and password, throws an exception if they are wrong
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(authRequest.username(), authRequest.password())
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);
        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();

        // login was successful, create the token for this user
        String token = tokenIssuer.issue(principal.getId(), principal.getUsername(), principal.getRole());

        return new TokenResponseDto(token);
    }
}
