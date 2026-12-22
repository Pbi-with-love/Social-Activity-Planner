package com.socialactivityplanner.community_service.mapper;

import com.socialactivityplanner.community_service.dto.response.DirectConversationResponse;
import com.socialactivityplanner.community_service.entity.DirectConversation;

public final class DirectConversationMapper {

  private DirectConversationMapper() {}

  public static DirectConversationResponse toResponse(DirectConversation chat) {
    return new DirectConversationResponse(
        chat.getConversation().getId(),
        chat.getRequestedBy().getId(),
        chat.getRecipient().getId(),
        chat.getStatus(),
        chat.getCreatedAt());
  }
}
