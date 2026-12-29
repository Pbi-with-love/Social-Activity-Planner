package com.socialactivityplanner.community_service.dto.request;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UserUpdateRequest(
    @Size(min = 2, max = 25)
        @Pattern(
            regexp = "^[a-zA-Z0-9_]+$",
            message = "may only contain letters, digits and underscores")
        String userName,
    @Email @Size(max = 255) String email) {
  @AssertTrue(message = "At least one field must be provided")
  public boolean hasAtLeastOneField() {
    return userName != null || email != null;
  }
}
