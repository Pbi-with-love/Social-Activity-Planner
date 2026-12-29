package com.socialactivityplanner.community_service.service.impl;

import com.socialactivityplanner.community_service.entity.Conversation;
import com.socialactivityplanner.community_service.entity.ConversationType;
import com.socialactivityplanner.community_service.exception.ConversationAccessDeniedException;
import com.socialactivityplanner.community_service.exception.ErrorCode;
import com.socialactivityplanner.community_service.exception.ResourceNotFoundException;
import com.socialactivityplanner.community_service.repository.ConversationRepository;
import com.socialactivityplanner.community_service.repository.DirectConversationRepository;
import com.socialactivityplanner.community_service.repository.GroupMemberRepository;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** The one place that knows who may read and write a conversation, per conversation type. */
@Component
@RequiredArgsConstructor
class ConversationAccessChecker {

  private final ConversationRepository conversationRepository;
  private final GroupMemberRepository groupMemberRepository;
  private final DirectConversationRepository directConversationRepository;

  Conversation requireParticipant(UUID conversationId, UUID userId) {
    Conversation conversation =
        conversationRepository
            .findById(conversationId)
            .orElseThrow(() ->
                new ResourceNotFoundException(
                    ErrorCode.CONVERSATION_NOT_FOUND,
                    "Conversation not found with id: " + conversationId));

    boolean allowed =
        switch (conversation.getType()) {
          case GROUP ->
              groupMemberRepository.existsByIdUserIdAndGroupConversationId(userId, conversationId);
          case DIRECT -> directConversationRepository.isAcceptedParticipant(conversationId, userId);
        };

    if (!allowed) {
      if (isPendingParticipant(conversation, userId)) {
        throw new ConversationAccessDeniedException(
            ErrorCode.CHAT_NOT_ACCEPTED, "This chat has not been accepted yet");
      }
      throw new ConversationAccessDeniedException(
          ErrorCode.NOT_A_PARTICIPANT, "You are not a participant of this conversation");
    }
    return conversation;
  }

  /** Only called for someone already refused, so being in the chat means it is still pending. */
  private boolean isPendingParticipant(Conversation conversation, UUID userId) {
    return conversation.getType() == ConversationType.DIRECT
        && directConversationRepository
            .findById(conversation.getId())
            .filter(chat -> chat.isParticipant(userId))
            .isPresent();
  }
}
