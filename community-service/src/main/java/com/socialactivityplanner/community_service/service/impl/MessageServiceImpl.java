package com.socialactivityplanner.community_service.service.impl;

import com.socialactivityplanner.community_service.dto.request.MessageContentRequest;
import com.socialactivityplanner.community_service.dto.response.MessageResponse;
import com.socialactivityplanner.community_service.entity.Conversation;
import com.socialactivityplanner.community_service.entity.Message;
import com.socialactivityplanner.community_service.entity.User;
import com.socialactivityplanner.community_service.exception.ConversationAccessDeniedException;
import com.socialactivityplanner.community_service.exception.ErrorCode;
import com.socialactivityplanner.community_service.exception.ResourceNotFoundException;
import com.socialactivityplanner.community_service.mapper.MessageMapper;
import com.socialactivityplanner.community_service.repository.MessageRepository;
import com.socialactivityplanner.community_service.repository.UserRepository;
import com.socialactivityplanner.community_service.service.MessageService;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MessageServiceImpl implements MessageService {

  static final int MAX_PAGE_SIZE = 100;

  private final MessageRepository messageRepository;
  private final UserRepository userRepository;
  private final ConversationAccessChecker accessChecker;

  @Override
  @Transactional
  public MessageResponse sendMessage(
      UUID conversationId, UUID userId, MessageContentRequest request) {
    Conversation conversation = accessChecker.requireParticipant(conversationId, userId);

    User sender = userRepository.getByIdOrThrow(userId);

    Message saved = messageRepository.save(new Message(conversation, sender, request.content()));
    return MessageMapper.toResponse(saved);
  }

  @Override
  public List<MessageResponse> getMessages(
      UUID conversationId, UUID userId, UUID beforeId, int limit) {
    accessChecker.requireParticipant(conversationId, userId);

    Limit pageSize = Limit.of(Math.clamp(limit, 1, MAX_PAGE_SIZE));
    List<Message> messages =
        beforeId == null
            ? messageRepository.findByConversationIdOrderByIdDesc(conversationId, pageSize)
            : messageRepository.findByConversationIdAndIdLessThanOrderByIdDesc(
                conversationId, beforeId, pageSize);

    return messages.stream().map(MessageMapper::toResponse).toList();
  }

  @Override
  @Transactional
  public MessageResponse editMessage(
      UUID conversationId, UUID messageId, UUID userId, MessageContentRequest request) {
    accessChecker.requireParticipant(conversationId, userId);

    Message message =
        messageRepository
            .findByIdAndConversationId(messageId, conversationId)
            .orElseThrow(() ->
                new ResourceNotFoundException(
                    ErrorCode.MESSAGE_NOT_FOUND,
                    "Message not found in conversation: " + messageId));

    // System messages have no sender, so nobody can edit them
    if (message.getSender() == null || !message.getSender().getId().equals(userId)) {
      throw new ConversationAccessDeniedException(
          ErrorCode.NOT_MESSAGE_SENDER, "You can only edit your own messages");
    }

    message.editContent(request.content());
    return MessageMapper.toResponse(message);
  }
}
