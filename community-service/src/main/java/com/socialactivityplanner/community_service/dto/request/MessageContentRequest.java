package com.socialactivityplanner.community_service.dto.request;

import jakarta.validation.constraints.NotBlank;

public record MessageContentRequest(@NotBlank String content) {}
