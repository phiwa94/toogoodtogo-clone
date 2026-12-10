package com.fhtechnikum.toogodtogo_clone.security;

import com.fhtechnikum.toogodtogo_clone.security.jwt.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfiguration {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) {
        // csrf protects session cookies, we use no session so it is not needed
        // stateless: spring keeps no session, every request has to bring its own token (rest principle)
        http.csrf(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .sessionManagement(session
                        -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // different than code in lesson, pr comment
                // not logged in or wrong login: 401 (i don't know you) instead of 403 (not allowed), see security slides
                .exceptionHandling(exception
                        -> exception.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                // our filter reads the jwt before spring checks if the user is logged in
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .authorizeHttpRequests(registry -> registry
                        .requestMatchers("/error").permitAll()
                        .requestMatchers("/auth/token").permitAll()
                        // not in course material (the course has no registration):
                        // creating a user is the registration, so it has to work without a token
                        .requestMatchers(HttpMethod.POST, "/users").permitAll()
                        // not in course material: stores and offers can be viewed without login
                        .requestMatchers(HttpMethod.GET, "/stores/**", "/offers/**").permitAll()
                        // not in course material: swagger ui would be blocked otherwise
                        .requestMatchers("/swagger-ui/**", "/v3/api-docs/**").permitAll()
                        // everything else needs a valid token
                        .anyRequest().authenticated());

        return http.build();
    }

    // bcrypt hashes passwords with a salt and is slow on purpose (see security slides)
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // checks username and password at the login
    // loads the user with our CustomUserDetailService and compares the password with bcrypt
    @Bean
    public AuthenticationManager authenticationManager(
            HttpSecurity httpSecurity, UserDetailsService userDetailsService) {
        AuthenticationManagerBuilder authenticationManagerBuilder = httpSecurity
                .getSharedObject(AuthenticationManagerBuilder.class);

        authenticationManagerBuilder
                .userDetailsService(userDetailsService)
                .passwordEncoder(passwordEncoder());

        return authenticationManagerBuilder.build();
    }
}
