package com.socialactivityplanner.community_service.exception;

import org.springframework.http.HttpStatus;

/** A group keeps the owner it was created with, whoever asks. */
public class OwnerCannotChangeException extends ApiException {
  public OwnerCannotChangeException(String message) {
    super(HttpStatus.CONFLICT, "Group Owner Cannot Change", ErrorCode.OWNER_CANNOT_CHANGE, message);
  }
}
