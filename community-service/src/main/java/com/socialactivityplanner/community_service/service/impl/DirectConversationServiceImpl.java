package com.socialactivityplanner.community_service.service.impl;

import com.socialactivityplanner.community_service.dto.response.DirectConversationResponse;
import com.socialactivityplanner.community_service.entity.Conversation;
import com.socialactivityplanner.community_service.entity.ConversationType;
import com.socialactivityplanner.community_service.entity.DirectConversation;
import com.socialactivityplanner.community_service.entity.User;
import com.socialactivityplanner.community_service.exception.ConversationAccessDeniedException;
import com.socialactivityplanner.community_service.exception.ResourceNotFoundException;
import com.socialactivityplanner.community_service.mapper.DirectConversationMapper;
import com.socialactivityplanner.community_service.repository.ConversationRepository;
import com.socialactivityplanner.community_service.repository.DirectConversationRepository;
import com.socialactivityplanner.community_service.repository.UserRepository;
import com.socialactivityplanner.community_service.service.DirectConversationService;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DirectConversationServiceImpl implements DirectConversationService {

  private final DirectConversationRepository directConversationRepository;
  private final ConversationRepository conversationRepository;
  private final UserRepository userRepository;

  @Override
  @Transactional
  public DirectConversationResponse requestConversation(UUID requesterId, UUID recipientId) {
    if (requesterId.equals(recipientId)) {
      throw new IllegalArgumentException("Cannot start a direct conversation with yourself");
    }

    // shortcut: two simultaneous requests for the same pair hit the UNIQUE constraint and fail with
    // 500; map DataIntegrityViolationException to a retry/409 if that shows up in practice
    Optional<DirectConversation> existing = findByPair(requesterId, recipientId);
    if (existing.isPresent()) {
      return DirectConversationMapper.toResponse(existing.get());
    }

    User requester = findUserOrThrow(requesterId);
    User recipient = findUserOrThrow(recipientId);
    Conversation conversation =
        conversationRepository.save(new Conversation(ConversationType.DIRECT));
    DirectConversation saved =
        directConversationRepository.save(
            new DirectConversation(conversation, requester, recipient));
    return DirectConversationMapper.toResponse(saved);
  }

  @Override
  @Transactional
  public DirectConversationResponse acceptConversation(UUID conversationId, UUID userId) {
    DirectConversation chat =
        directConversationRepository
            .findById(conversationId)
            .orElseThrow(() ->
                new ResourceNotFoundException(
                    "Direct conversation not found with id: " + conversationId));

    if (!chat.isParticipant(userId)) {
      throw new ConversationAccessDeniedException("You are not a participant of this conversation");
    }
    if (chat.getRequestedBy().getId().equals(userId)) {
      throw new ConversationAccessDeniedException("You cannot accept your own request");
    }

    chat.accept();
    return DirectConversationMapper.toResponse(chat);
  }

  private Optional<DirectConversation> findByPair(UUID a, UUID b) {
    return DirectConversation.isBefore(a, b)
        ? directConversationRepository.findByUserLowIdAndUserHighId(a, b)
        : directConversationRepository.findByUserLowIdAndUserHighId(b, a);
  }

  private User findUserOrThrow(UUID userId) {
    return userRepository
        .findById(userId)
        .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
  }
}
