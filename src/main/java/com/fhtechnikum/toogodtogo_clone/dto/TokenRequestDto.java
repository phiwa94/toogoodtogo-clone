package com.fhtechnikum.toogodtogo_clone.dto;

import jakarta.validation.constraints.NotBlank;

// request body for post /auth/token, the username is the email of the user
public record TokenRequestDto(@NotBlank String username, @NotBlank String password) {
}
