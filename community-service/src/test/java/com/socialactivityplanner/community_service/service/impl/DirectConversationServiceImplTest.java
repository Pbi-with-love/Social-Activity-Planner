package com.socialactivityplanner.community_service.service.impl;

import static com.socialactivityplanner.community_service.TestEntities.withId;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.socialactivityplanner.community_service.dto.response.DirectConversationResponse;
import com.socialactivityplanner.community_service.entity.Conversation;
import com.socialactivityplanner.community_service.entity.ConversationType;
import com.socialactivityplanner.community_service.entity.DirectConversation;
import com.socialactivityplanner.community_service.entity.DirectConversationStatus;
import com.socialactivityplanner.community_service.entity.User;
import com.socialactivityplanner.community_service.exception.ConversationAccessDeniedException;
import com.socialactivityplanner.community_service.exception.ErrorCode;
import com.socialactivityplanner.community_service.exception.InvalidRequestException;
import com.socialactivityplanner.community_service.exception.ResourceNotFoundException;
import com.socialactivityplanner.community_service.repository.ConversationRepository;
import com.socialactivityplanner.community_service.repository.DirectConversationRepository;
import com.socialactivityplanner.community_service.repository.UserRepository;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DirectConversationServiceImplTest {

  // LOW sorts before HIGH in PostgreSQL's (unsigned) uuid order
  private static final UUID LOW = UUID.fromString("00000000-0000-7000-8000-000000000001");
  private static final UUID HIGH = UUID.fromString("ffffffff-0000-7000-8000-000000000001");

  @Mock private DirectConversationRepository directConversationRepository;
  @Mock private ConversationRepository conversationRepository;
  @Mock private UserRepository userRepository;

  private DirectConversationServiceImpl service;
  private User low;
  private User high;
  private final UUID conversationId = UUID.randomUUID();

  @BeforeEach
  void setUp() {
    service =
        new DirectConversationServiceImpl(
            directConversationRepository, conversationRepository, userRepository);
    low = withId(new User("low", "low@example.com", "hash"), LOW);
    high = withId(new User("high", "high@example.com", "hash"), HIGH);
  }

  @Test
  void requestCreatesPendingChatLookingUpThePairInOrder() {
    when(directConversationRepository.findByUserLowIdAndUserHighId(LOW, HIGH))
        .thenReturn(Optional.empty());
    when(userRepository.getByIdOrThrow(HIGH)).thenReturn(high);
    when(userRepository.getByIdOrThrow(LOW)).thenReturn(low);
    when(conversationRepository.save(any()))
        .thenAnswer(inv -> withId(inv.<Conversation>getArgument(0), conversationId));
    when(directConversationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

    DirectConversationResponse response = service.requestConversation(HIGH, LOW);

    assertEquals(conversationId, response.conversationId());
    assertEquals(HIGH, response.requestedById());
    assertEquals(LOW, response.recipientId());
    assertEquals(DirectConversationStatus.PENDING, response.status());
  }

  @Test
  void requestRejectsChatWithYourself() {
    assertThrows(InvalidRequestException.class, () -> service.requestConversation(LOW, LOW));
  }

  @Test
  void requestReturnsExistingChatForThePair() {
    DirectConversation existing = chat(low, high);
    when(directConversationRepository.findByUserLowIdAndUserHighId(LOW, HIGH))
        .thenReturn(Optional.of(existing));

    DirectConversationResponse response = service.requestConversation(HIGH, LOW);

    assertEquals(conversationId, response.conversationId());
    verify(conversationRepository, never()).save(any());
  }

  @Test
  void requestToUnknownUserIsNotFound() {
    when(directConversationRepository.findByUserLowIdAndUserHighId(LOW, HIGH))
        .thenReturn(Optional.empty());
    when(userRepository.getByIdOrThrow(LOW)).thenReturn(low);
    when(userRepository.getByIdOrThrow(HIGH))
        .thenThrow(new ResourceNotFoundException(ErrorCode.USER_NOT_FOUND, "no user"));

    assertThrows(ResourceNotFoundException.class, () -> service.requestConversation(LOW, HIGH));
    verify(conversationRepository, never()).save(any());
  }

  @Test
  void recipientCanAccept() {
    DirectConversation pending = chat(low, high);
    when(directConversationRepository.findById(conversationId)).thenReturn(Optional.of(pending));

    DirectConversationResponse response = service.acceptConversation(conversationId, HIGH);

    assertEquals(DirectConversationStatus.ACCEPTED, response.status());
  }

  @Test
  void requesterCannotAcceptOwnRequest() {
    DirectConversation pending = chat(low, high);
    when(directConversationRepository.findById(conversationId)).thenReturn(Optional.of(pending));

    assertThrows(
        ConversationAccessDeniedException.class,
        () -> service.acceptConversation(conversationId, LOW));
    assertEquals(DirectConversationStatus.PENDING, pending.getStatus());
  }

  @Test
  void outsiderCannotAccept() {
    DirectConversation pending = chat(low, high);
    when(directConversationRepository.findById(conversationId)).thenReturn(Optional.of(pending));

    assertThrows(
        ConversationAccessDeniedException.class,
        () -> service.acceptConversation(conversationId, UUID.randomUUID()));
    assertEquals(DirectConversationStatus.PENDING, pending.getStatus());
  }

  private DirectConversation chat(User requester, User recipient) {
    Conversation conversation = withId(new Conversation(ConversationType.DIRECT), conversationId);
    return new DirectConversation(conversation, requester, recipient);
  }
}
