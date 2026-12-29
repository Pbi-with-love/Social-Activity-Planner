package com.socialactivityplanner.community_service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.socialactivityplanner.community_service.dto.request.ActivityGroupCreateRequest;
import com.socialactivityplanner.community_service.dto.response.DirectConversationResponse;
import com.socialactivityplanner.community_service.entity.ActivityGroup;
import com.socialactivityplanner.community_service.entity.DirectConversationStatus;
import com.socialactivityplanner.community_service.entity.GroupMember;
import com.socialactivityplanner.community_service.entity.GroupRole;
import com.socialactivityplanner.community_service.entity.User;
import com.socialactivityplanner.community_service.exception.ErrorCode;
import com.socialactivityplanner.community_service.exception.GlobalExceptionHandler;
import com.socialactivityplanner.community_service.repository.GroupMemberRepository;
import com.socialactivityplanner.community_service.repository.UserRepository;
import com.socialactivityplanner.community_service.service.ActivityGroupService;
import com.socialactivityplanner.community_service.service.DirectConversationService;
import jakarta.persistence.EntityManager;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ProblemDetail;
import org.springframework.transaction.annotation.Transactional;

/**
 * Behaviour that only a real PostgreSQL shows. Runs on the shared dev database, so every test must
 * roll back ({@code @Transactional}) and use random names.
 */
@SpringBootTest
@Transactional
class DatabaseIntegrationTest {

  @Autowired private UserRepository userRepository;
  @Autowired private DirectConversationService directConversationService;
  @Autowired private ActivityGroupService groupService;
  @Autowired private GroupMemberRepository groupMemberRepository;
  @Autowired private EntityManager entityManager;

  @Test
  void directChatCanBeRequestedAndAccepted() {
    UUID requester = userRepository.save(user(randomEmail())).getId();
    UUID recipient = userRepository.save(user(randomEmail())).getId();

    DirectConversationResponse created =
        directConversationService.requestConversation(requester, recipient);
    flushAndClear();
    DirectConversationResponse fromOtherSide =
        directConversationService.requestConversation(recipient, requester);
    DirectConversationResponse accepted =
        directConversationService.acceptConversation(created.conversationId(), recipient);
    flushAndClear();

    assertEquals(created.conversationId(), fromOtherSide.conversationId());
    assertEquals(DirectConversationStatus.ACCEPTED, accepted.status());
  }

  // The handler matches constraint names, so check them against the real schema

  @Test
  void duplicateEmailGetsItsCode() {
    String email = randomEmail();
    userRepository.saveAndFlush(user(email));

    assertConflict(ErrorCode.EMAIL_TAKEN, () -> userRepository.saveAndFlush(user(email)));
  }

  @Test
  void duplicateUsernameGetsItsCode() {
    String name = "test_" + UUID.randomUUID();
    userRepository.saveAndFlush(new User(name, randomEmail(), "hash"));

    assertConflict(
        ErrorCode.USERNAME_TAKEN,
        () -> userRepository.saveAndFlush(new User(name, randomEmail(), "hash")));
  }

  @Test
  void duplicateMemberGetsItsCode() {
    User owner = userRepository.save(user(randomEmail()));
    UUID groupId =
        groupService.createGroup(owner.getId(), new ActivityGroupCreateRequest("Trip", null)).id();
    flushAndClear();

    assertConflict(
        ErrorCode.ALREADY_MEMBER,
        () -> {
          entityManager.persist(
              new GroupMember(
                  entityManager.getReference(ActivityGroup.class, groupId),
                  entityManager.getReference(User.class, owner.getId()),
                  GroupRole.MEMBER));
          groupMemberRepository.flush();
        });
  }

  private static void assertConflict(ErrorCode expected, Executable call) {
    ProblemDetail problem =
        new GlobalExceptionHandler()
            .handleDataIntegrity(assertThrows(DataIntegrityViolationException.class, call));

    assertEquals(409, problem.getStatus());
    assertEquals(expected, problem.getProperties().get("code"));
  }

  /** Sends the SQL now, so constraints are checked before the rollback. */
  private void flushAndClear() {
    entityManager.flush();
    entityManager.clear();
  }

  private static User user(String email) {
    return new User("test_" + UUID.randomUUID(), email, "hash");
  }

  private static String randomEmail() {
    return UUID.randomUUID() + "@example.com";
  }
}
