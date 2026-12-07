package com.fhtechnikum.toogodtogo_clone.security;

import com.fhtechnikum.toogodtogo_clone.entity.UserEntity;
import com.fhtechnikum.toogodtogo_clone.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

// spring security calls this during the login to load the user from the database
@Component
@RequiredArgsConstructor
public class CustomUserDetailService implements UserDetailsService {
    private final UserService userService;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // the username is the email of the user
        UserEntity user = userService.findByEmail(username);

        // different than code in lesson, pr comment
        // without this check an unknown email leads to a NullPointerException
        if (user == null) {
            throw new UsernameNotFoundException("User not found");
        }

        return new UserPrincipal(user.getId(), user.getEmail(), user.getPassword(), user.getRole());
    }
}
