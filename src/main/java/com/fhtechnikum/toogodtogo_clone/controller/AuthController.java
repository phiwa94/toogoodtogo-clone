package com.fhtechnikum.toogodtogo_clone.controller;

import com.fhtechnikum.toogodtogo_clone.dto.TokenRequestDto;
import com.fhtechnikum.toogodtogo_clone.dto.TokenResponseDto;
import com.fhtechnikum.toogodtogo_clone.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    // login: username (email) and password in, jwt out
    @PostMapping("/token")
    public TokenResponseDto token(@RequestBody @Valid TokenRequestDto tokenRequestDto) {
        return authService.authenticate(tokenRequestDto);
    }
}
