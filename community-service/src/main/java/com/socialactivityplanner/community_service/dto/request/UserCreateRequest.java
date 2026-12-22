package com.socialactivityplanner.community_service.dto.request;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.nio.charset.StandardCharsets;

public record UserCreateRequest(
    @NotBlank @Size(min = 2, max = 25) @Pattern(regexp = "^[a-zA-Z0-9_]+$") String userName,
    @NotBlank @Email String email,
    @NotBlank @Size(min = 8, max = 72) String password) {
  /** BCrypt rejects more than 72 bytes, and one accented character can take several. */
  @AssertTrue(message = "password must be at most 72 bytes")
  public boolean isPasswordWithinByteLimit() {
    return password == null || password.getBytes(StandardCharsets.UTF_8).length <= 72;
  }
}
