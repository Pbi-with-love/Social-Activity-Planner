package com.socialactivityplanner.community_service.exception;

import org.springframework.http.HttpStatus;

public class DuplicateResourceException extends ApiException {
  public DuplicateResourceException(ErrorCode code, String message) {
    super(HttpStatus.CONFLICT, "Duplicate Resource", code, message);
  }
}
