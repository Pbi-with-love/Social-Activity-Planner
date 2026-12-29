package com.socialactivityplanner.community_service.exception;

import org.springframework.http.HttpStatus;

public class ConversationAccessDeniedException extends ApiException {
  public ConversationAccessDeniedException(ErrorCode code, String message) {
    super(HttpStatus.FORBIDDEN, "Access Denied", code, message);
  }
}
