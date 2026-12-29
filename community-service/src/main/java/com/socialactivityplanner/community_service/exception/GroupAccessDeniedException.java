package com.socialactivityplanner.community_service.exception;

import org.springframework.http.HttpStatus;

public class GroupAccessDeniedException extends ApiException {
  public GroupAccessDeniedException(ErrorCode code, String message) {
    super(HttpStatus.FORBIDDEN, "Access Denied", code, message);
  }
}
