package com.socialactivityplanner.community_service.dto.request;

import com.socialactivityplanner.community_service.validation.MaxBytes;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UserCreateRequest(
    @NotBlank
        @Size(min = 2, max = 25)
        @Pattern(
            regexp = "^[a-zA-Z0-9_]+$",
            message = "may only contain letters, digits and underscores")
        String userName,
    @NotBlank @Email @Size(max = 255) String email,
    // 72 bytes is BCrypt's limit
    @NotBlank @Size(min = 8) @MaxBytes(72) String password) {}
