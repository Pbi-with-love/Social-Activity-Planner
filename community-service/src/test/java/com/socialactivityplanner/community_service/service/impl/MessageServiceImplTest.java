package com.socialactivityplanner.community_service.service.impl;

import static com.socialactivityplanner.community_service.TestEntities.withId;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.socialactivityplanner.community_service.dto.request.MessageContentRequest;
import com.socialactivityplanner.community_service.dto.response.MessageResponse;
import com.socialactivityplanner.community_service.entity.Conversation;
import com.socialactivityplanner.community_service.entity.ConversationType;
import com.socialactivityplanner.community_service.entity.Message;
import com.socialactivityplanner.community_service.entity.User;
import com.socialactivityplanner.community_service.exception.ConversationAccessDeniedException;
import com.socialactivityplanner.community_service.exception.ErrorCode;
import com.socialactivityplanner.community_service.repository.MessageRepository;
import com.socialactivityplanner.community_service.repository.UserRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Limit;

@ExtendWith(MockitoExtension.class)
class MessageServiceImplTest {

  @Mock private MessageRepository messageRepository;
  @Mock private UserRepository userRepository;
  @Mock private ConversationAccessChecker accessChecker;

  private MessageServiceImpl messageService;
  private UUID conversationId;
  private UUID userId;
  private User user;
  private Conversation conversation;

  @BeforeEach
  void setUp() {
    messageService = new MessageServiceImpl(messageRepository, userRepository, accessChecker);

    conversationId = UUID.randomUUID();
    userId = UUID.randomUUID();
    user = withId(new User("alice", "alice@example.com", "hash"), userId);
    conversation = withId(new Conversation(ConversationType.GROUP), conversationId);
  }

  @Test
  void sendMessageRejectsNonParticipant() {
    when(accessChecker.requireParticipant(conversationId, userId))
        .thenThrow(new ConversationAccessDeniedException(ErrorCode.NOT_A_PARTICIPANT, "no"));

    assertThrows(
        ConversationAccessDeniedException.class,
        () -> messageService.sendMessage(conversationId, userId, new MessageContentRequest("hi")));
    verify(messageRepository, never()).save(any());
  }

  @Test
  void getMessagesUsesCursorAndClampsLimit() {
    UUID beforeId = UUID.randomUUID();
    when(accessChecker.requireParticipant(conversationId, userId)).thenReturn(conversation);
    when(messageRepository.findByConversationIdAndIdLessThanOrderByIdDesc(
            conversationId, beforeId, Limit.of(MessageServiceImpl.MAX_PAGE_SIZE)))
        .thenReturn(List.of(new Message(conversation, user, "older")));

    List<MessageResponse> page =
        messageService.getMessages(conversationId, userId, beforeId, 10_000);

    assertEquals(1, page.size());
    assertEquals("older", page.get(0).content());
    verify(messageRepository, never()).findByConversationIdOrderByIdDesc(any(), any());
  }

  @Test
  void editMessageRejectsNonSender() {
    UUID otherUserId = UUID.randomUUID();
    UUID messageId = UUID.randomUUID();
    when(accessChecker.requireParticipant(conversationId, otherUserId)).thenReturn(conversation);
    Message message = new Message(conversation, user, "original");
    when(messageRepository.findByIdAndConversationId(messageId, conversationId))
        .thenReturn(Optional.of(message));

    assertThrows(
        ConversationAccessDeniedException.class,
        () ->
            messageService.editMessage(
                conversationId, messageId, otherUserId, new MessageContentRequest("hacked")));
    assertEquals("original", message.getContent());
  }

  @Test
  void editMessageUpdatesOwnMessage() {
    UUID messageId = UUID.randomUUID();
    when(accessChecker.requireParticipant(conversationId, userId)).thenReturn(conversation);
    Message message = new Message(conversation, user, "original");
    when(messageRepository.findByIdAndConversationId(messageId, conversationId))
        .thenReturn(Optional.of(message));

    MessageResponse response =
        messageService.editMessage(
            conversationId, messageId, userId, new MessageContentRequest("edited"));

    assertEquals("edited", response.content());
    assertEquals(response.updatedAt(), message.getUpdatedAt());
  }
}
