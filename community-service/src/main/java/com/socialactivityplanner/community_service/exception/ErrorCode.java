package com.socialactivityplanner.community_service.exception;

/** Stable values of {@code code} in error responses. Clients depend on them: never rename one. */
public enum ErrorCode {
  // General
  VALIDATION_FAILED,
  INVALID_REQUEST,
  DUPLICATE_RESOURCE,
  INTERNAL_ERROR,

  // Users
  USER_NOT_FOUND,
  EMAIL_TAKEN,
  USERNAME_TAKEN,

  // Groups and members
  GROUP_NOT_FOUND,
  MEMBER_NOT_FOUND,
  NOT_A_MEMBER,
  ROLE_NOT_ALLOWED,
  ALREADY_MEMBER,
  OWNER_CANNOT_CHANGE,

  // Conversations and messages
  CONVERSATION_NOT_FOUND,
  NOT_A_PARTICIPANT,
  CANNOT_CHAT_WITH_SELF,
  CHAT_NOT_ACCEPTED,
  CANNOT_ACCEPT_OWN_REQUEST,
  MESSAGE_NOT_FOUND,
  NOT_MESSAGE_SENDER
}
