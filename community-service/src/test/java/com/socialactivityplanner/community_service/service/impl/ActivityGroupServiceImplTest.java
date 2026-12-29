package com.socialactivityplanner.community_service.service.impl;

import static com.socialactivityplanner.community_service.TestEntities.withId;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.socialactivityplanner.community_service.dto.request.GroupMemberAddRequest;
import com.socialactivityplanner.community_service.dto.request.GroupMemberRoleUpdateRequest;
import com.socialactivityplanner.community_service.entity.ActivityGroup;
import com.socialactivityplanner.community_service.entity.Conversation;
import com.socialactivityplanner.community_service.entity.ConversationType;
import com.socialactivityplanner.community_service.entity.GroupMember;
import com.socialactivityplanner.community_service.entity.GroupMemberId;
import com.socialactivityplanner.community_service.entity.GroupRole;
import com.socialactivityplanner.community_service.entity.User;
import com.socialactivityplanner.community_service.exception.ApiException;
import com.socialactivityplanner.community_service.exception.ErrorCode;
import com.socialactivityplanner.community_service.repository.ActivityGroupRepository;
import com.socialactivityplanner.community_service.repository.ConversationRepository;
import com.socialactivityplanner.community_service.repository.GroupMemberRepository;
import com.socialactivityplanner.community_service.repository.UserRepository;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ActivityGroupServiceImplTest {

  @Mock private ActivityGroupRepository groupRepository;
  @Mock private ConversationRepository conversationRepository;
  @Mock private UserRepository userRepository;
  @Mock private GroupMemberRepository groupMemberRepository;

  private ActivityGroupServiceImpl service;
  private ActivityGroup group;
  private final UUID groupId = UUID.randomUUID();
  private UUID owner;

  @BeforeEach
  void setUp() {
    service =
        new ActivityGroupServiceImpl(
            groupRepository, conversationRepository, userRepository, groupMemberRepository);
    User creator = user();
    owner = creator.getId();
    group =
        withId(
            new ActivityGroup("Trip", null, creator, new Conversation(ConversationType.GROUP)),
            groupId);
    when(groupRepository.findById(groupId)).thenReturn(Optional.of(group));
    givenMember(creator, GroupRole.OWNER);
  }

  @Test
  void ownerCannotLeaveChangeRoleOrShareOwnership() {
    UUID someone = UUID.randomUUID();

    assertCode(ErrorCode.OWNER_CANNOT_CHANGE, () -> service.removeMember(groupId, owner, owner));
    assertCode(
        ErrorCode.OWNER_CANNOT_CHANGE,
        () ->
            service.updateMemberRole(
                groupId, owner, owner, new GroupMemberRoleUpdateRequest(GroupRole.MEMBER)));
    assertCode(
        ErrorCode.OWNER_CANNOT_CHANGE,
        () ->
            service.addMember(groupId, owner, new GroupMemberAddRequest(someone, GroupRole.OWNER)));
    verify(groupMemberRepository, never()).delete(any());
  }

  @Test
  void plainMemberRemovingTheOwnerLacksPermission() {
    User member = user();
    givenMember(member, GroupRole.MEMBER);

    assertCode(
        ErrorCode.ROLE_NOT_ALLOWED, () -> service.removeMember(groupId, owner, member.getId()));
  }

  private static void assertCode(ErrorCode expected, Executable call) {
    assertEquals(expected, assertThrows(ApiException.class, call).getCode());
  }

  private void givenMember(User user, GroupRole role) {
    when(groupMemberRepository.findById(new GroupMemberId(groupId, user.getId())))
        .thenReturn(Optional.of(new GroupMember(group, user, role)));
  }

  private static User user() {
    UUID id = UUID.randomUUID();
    return withId(new User("u" + id, id + "@example.com", "hash"), id);
  }
}
