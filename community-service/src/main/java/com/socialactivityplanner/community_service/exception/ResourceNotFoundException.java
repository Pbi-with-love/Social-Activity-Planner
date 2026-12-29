package com.socialactivityplanner.community_service.exception;

import org.springframework.http.HttpStatus;

public class ResourceNotFoundException extends ApiException {
  public ResourceNotFoundException(ErrorCode code, String message) {
    super(HttpStatus.NOT_FOUND, "Resource Not Found", code, message);
  }
}
