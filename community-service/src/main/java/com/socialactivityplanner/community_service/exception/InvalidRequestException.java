package com.socialactivityplanner.community_service.exception;

/** The caller sent something that is not allowed; the message is shown to them. */
public class InvalidRequestException extends RuntimeException {
  public InvalidRequestException(String message) {
    super(message);
  }
}
