package com.socialactivityplanner.community_service.service;

import com.socialactivityplanner.community_service.dto.response.DirectConversationResponse;
import java.util.UUID;

public interface DirectConversationService {

  /**
   * Asks {@code recipientId} for a 1-1 chat. If the pair already has a chat (pending or accepted),
   * that one is returned instead of creating a second.
   */
  DirectConversationResponse requestConversation(UUID requesterId, UUID recipientId);

  /** Only the recipient of the request can accept it. Accepting twice is a no-op. */
  DirectConversationResponse acceptConversation(UUID conversationId, UUID userId);
}
