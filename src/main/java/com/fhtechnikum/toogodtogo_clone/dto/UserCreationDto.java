package com.fhtechnikum.toogodtogo_clone.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// request body for post /users (registration) and put /users/{id}
// bcrypt only works with passwords up to 72 bytes, longer ones would cause a server error
public record UserCreationDto(
        @NotBlank @Size(max = 100) String firstName,
        @NotBlank @Size(max = 100) String lastName,
        @NotBlank @Email String email,
        @NotBlank @Size(min = 8, max = 72) String password
) {
}
