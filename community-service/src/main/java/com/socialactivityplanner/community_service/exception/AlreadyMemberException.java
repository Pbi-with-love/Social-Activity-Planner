package com.socialactivityplanner.community_service.exception;

import org.springframework.http.HttpStatus;

public class AlreadyMemberException extends ApiException {
  public AlreadyMemberException(String message) {
    super(HttpStatus.CONFLICT, "Already a Group Member", ErrorCode.ALREADY_MEMBER, message);
  }
}
