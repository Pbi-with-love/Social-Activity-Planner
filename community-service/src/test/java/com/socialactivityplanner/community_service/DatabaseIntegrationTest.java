package com.socialactivityplanner.community_service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.socialactivityplanner.community_service.dto.response.DirectConversationResponse;
import com.socialactivityplanner.community_service.entity.DirectConversationStatus;
import com.socialactivityplanner.community_service.entity.User;
import com.socialactivityplanner.community_service.exception.GlobalExceptionHandler;
import com.socialactivityplanner.community_service.repository.UserRepository;
import com.socialactivityplanner.community_service.service.DirectConversationService;
import jakarta.persistence.EntityManager;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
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

  @Test
  void duplicateEmailIsMappedToConflict() {
    String email = randomEmail();
    userRepository.saveAndFlush(user(email));

    DataIntegrityViolationException ex =
        assertThrows(
            DataIntegrityViolationException.class, () -> userRepository.saveAndFlush(user(email)));

    assertEquals(409, new GlobalExceptionHandler().handleDataIntegrity(ex).getStatus());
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
