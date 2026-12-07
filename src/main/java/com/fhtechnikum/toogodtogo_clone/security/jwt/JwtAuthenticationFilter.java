package com.fhtechnikum.toogodtogo_clone.security.jwt;

import com.auth0.jwt.exceptions.JWTVerificationException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Optional;

// runs once for every request, before the controller
// reads the token from the header and marks the user as logged in
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String BEARER_TYPE = "Bearer ";
    private final JwtDecoder jwtDecoder;
    private final JwtToPrincipalConverter jwtToPrincipalConverter;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        // token from the header, check it, convert it to our user, save it in the security context
        // if there is no token nothing happens and the user stays anonymous
        try {
            extractTokenFromRequest(request)
                    .map(jwtDecoder::decode)
                    .map(jwtToPrincipalConverter::convert)
                    .map(UserPrincipalAuthenticationToken::new)
                    .ifPresent(authentication -> SecurityContextHolder.getContext().setAuthentication(authentication));
        } catch (JWTVerificationException e) {
            // different than code in lesson, pr comment
            // invalid or expired token: the user stays anonymous instead of getting a server error (500)
            SecurityContextHolder.clearContext();
        }

        // continue with the next filter
        filterChain.doFilter(request, response);
    }

    // the header looks like this: Authorization: Bearer <token>
    private Optional<String> extractTokenFromRequest(HttpServletRequest request) {
        String token = request.getHeader(HttpHeaders.AUTHORIZATION);

        if (StringUtils.hasText(token) && token.startsWith(BEARER_TYPE)) {
            return Optional.of(token.substring(BEARER_TYPE.length()));
        }

        return Optional.empty();
    }

}
