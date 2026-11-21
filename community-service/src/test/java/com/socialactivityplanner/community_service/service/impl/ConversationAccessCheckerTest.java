package com.socialactivityplanner.community_service.service.impl;

import static com.socialactivityplanner.community_service.service.impl.MessageServiceImplTest.withId;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import com.socialactivityplanner.community_service.entity.Conversation;
import com.socialactivityplanner.community_service.entity.ConversationType;
import com.socialactivityplanner.community_service.exception.ConversationAccessDeniedException;
import com.socialactivityplanner.community_service.exception.ResourceNotFoundException;
import com.socialactivityplanner.community_service.repository.ConversationRepository;
import com.socialactivityplanner.community_service.repository.DirectConversationRepository;
import com.socialactivityplanner.community_service.repository.GroupMemberRepository;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConversationAccessCheckerTest {

  @Mock private ConversationRepository conversationRepository;
  @Mock private GroupMemberRepository groupMemberRepository;
  @Mock private DirectConversationRepository directConversationRepository;

  private ConversationAccessChecker checker;
  private final UUID conversationId = UUID.randomUUID();
  private final UUID userId = UUID.randomUUID();

  @BeforeEach
  void setUp() {
    checker =
        new ConversationAccessChecker(
            conversationRepository, groupMemberRepository, directConversationRepository);
  }

  @Test
  void groupMemberIsAllowed() {
    Conversation group = givenConversation(ConversationType.GROUP);
    when(groupMemberRepository.existsByIdUserIdAndGroupConversationId(userId, conversationId))
        .thenReturn(true);

    assertSame(group, checker.requireParticipant(conversationId, userId));
  }

  @Test
  void groupNonMemberIsDenied() {
    givenConversation(ConversationType.GROUP);
    when(groupMemberRepository.existsByIdUserIdAndGroupConversationId(userId, conversationId))
        .thenReturn(false);

    assertThrows(
        ConversationAccessDeniedException.class,
        () -> checker.requireParticipant(conversationId, userId));
  }

  @Test
  void unknownConversationIsNotFound() {
    when(conversationRepository.findById(conversationId)).thenReturn(Optional.empty());

    assertThrows(
        ResourceNotFoundException.class, () -> checker.requireParticipant(conversationId, userId));
  }

  @Test
  void directAcceptedParticipantIsAllowed() {
    Conversation direct = givenConversation(ConversationType.DIRECT);
    when(directConversationRepository.isAcceptedParticipant(conversationId, userId))
        .thenReturn(true);

    assertSame(direct, checker.requireParticipant(conversationId, userId));
  }

  @Test
  void directOutsiderOrPendingIsDenied() {
    givenConversation(ConversationType.DIRECT);
    when(directConversationRepository.isAcceptedParticipant(conversationId, userId))
        .thenReturn(false);

    assertThrows(
        ConversationAccessDeniedException.class,
        () -> checker.requireParticipant(conversationId, userId));
  }

  private Conversation givenConversation(ConversationType type) {
    Conversation conversation = withId(new Conversation(type), conversationId);
    when(conversationRepository.findById(conversationId)).thenReturn(Optional.of(conversation));
    return conversation;
  }
}
