package com.socialactivityplanner.community_service.exception;

import org.springframework.http.HttpStatus;

/** The caller sent something that is not allowed. */
public class InvalidRequestException extends ApiException {
  public InvalidRequestException(ErrorCode code, String message) {
    super(HttpStatus.BAD_REQUEST, "Invalid Request", code, message);
  }
}
