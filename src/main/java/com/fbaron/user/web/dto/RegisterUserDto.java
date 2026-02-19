package com.fbaron.user.web.dto;

import com.fbaron.user.core.model.UserRole;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Request payload for registering a new user.
 * Validation annotations live here so the core domain stays annotation-free.
 */
public record RegisterUserDto(
        @Schema(description = "Unique username", example = "jdoe")
        @NotBlank(message = "username is required")
        @Size(min = 3, max = 50, message = "username must be between 3 and 50 characters")
        String username,

        @Schema(description = "User email address", example = "jdoe@example.com")
        @NotBlank(message = "email is required")
        @Email(message = "email must be a valid email address")
        String email,

        @Schema(description = "User first name", example = "John")
        @NotBlank(message = "firstName is required")
        @Size(max = 100, message = "first_name must not exceed 100 characters")
        String firstName,

        @Schema(description = "User last name", example = "Doe")
        @NotBlank(message = "lastName is required")
        @Size(max = 100, message = "last_name must not exceed 100 characters")
        String lastName,

        @Schema(description = "User role", example = "USER")
        @NotNull(message = "role is required and must be one of: ADMIN, USER, GUEST")
        UserRole role
) {
}
