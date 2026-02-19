package com.fbaron.user.web.dto;

import com.fbaron.user.core.model.UserRole;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response payload returned to API consumers.
 * Using a record keeps this immutable and concise.
 */
public record UserDto(

        @Schema(description = "Product id", example = "0f4df2de-fffb-4a24-9891-381ecf4f0f87")
        UUID id,

        @Schema(description = "Username", example = "jdoe")
        String username,

        @Schema(description = "User email address", example = "jdoe@example.com")
        String email,

        @Schema(description = "User first name", example = "John")
        String firstName,

        @Schema(description = "User last name", example = "Doe")
        String lastName,

        @Schema(description = "User role", example = "USER")
        UserRole role,

        @Schema(description = "Timestamp when the user was created", example = "2024-01-15T10:30:00")
        LocalDateTime createdAt,

        @Schema(description = "Timestamp when the user was last updated", example = "2024-01-15T10:30:00")
        LocalDateTime updatedAt,

        @Schema(description = "Whether the user account is active", example = "true")
        boolean active
) {
}
