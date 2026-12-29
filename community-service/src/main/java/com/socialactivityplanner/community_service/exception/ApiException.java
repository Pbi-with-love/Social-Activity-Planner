package com.socialactivityplanner.community_service.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/** An error the caller may see. The message is sent to them, so keep internals out of it. */
@Getter
public abstract class ApiException extends RuntimeException {

  private final HttpStatus status;
  private final String title;
  private final ErrorCode code;

  protected ApiException(HttpStatus status, String title, ErrorCode code, String message) {
    super(message);
    this.status = status;
    this.title = title;
    this.code = code;
  }
}
