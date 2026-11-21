package com.socialactivityplanner.community_service.entity;

import jakarta.persistence.Converter;

public enum DirectConversationStatus {
  PENDING,
  ACCEPTED;

  @Converter(autoApply = true)
  public static class DbConverter extends LowercaseEnumConverter<DirectConversationStatus> {
    public DbConverter() {
      super(DirectConversationStatus.class);
    }
  }
}
