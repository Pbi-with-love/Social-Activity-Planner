package com.socialactivityplanner.community_service.service;

import com.socialactivityplanner.community_service.dto.request.MessageContentRequest;
import com.socialactivityplanner.community_service.dto.response.MessageResponse;
import java.util.List;
import java.util.UUID;

/** Messages of any conversation (group or direct); access is checked per conversation type. */
public interface MessageService {

  MessageResponse sendMessage(UUID conversationId, UUID userId, MessageContentRequest request);

  /**
   * Returns up to {@code limit} messages, newest first. Pass {@code beforeId = null} for the latest
   * page, then the id of the last message received to load older ones.
   */
  List<MessageResponse> getMessages(UUID conversationId, UUID userId, UUID beforeId, int limit);

  MessageResponse editMessage(
      UUID conversationId, UUID messageId, UUID userId, MessageContentRequest request);
}
