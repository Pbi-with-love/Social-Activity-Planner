package com.socialactivityplanner.community_service.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class DirectConversationTest {

  // Signed compareTo says HIGH < LOW (negative msb); PostgreSQL's byte order says LOW < HIGH
  private static final UUID LOW = UUID.fromString("00000000-0000-7000-8000-000000000001");
  private static final UUID HIGH = UUID.fromString("ffffffff-0000-7000-8000-000000000001");

  @Test
  void ordersUuidsUnsignedLikePostgres() {
    assertTrue(HIGH.compareTo(LOW) < 0, "precondition: signed order disagrees");
    assertTrue(DirectConversation.isBefore(LOW, HIGH));
    assertFalse(DirectConversation.isBefore(HIGH, LOW));
    assertFalse(DirectConversation.isBefore(LOW, LOW));
  }

  @Test
  void storesPairOrderedWhoeverRequests() {
    User low = user(LOW);
    User high = user(HIGH);

    DirectConversation chat = new DirectConversation(direct(), high, low);

    assertSame(low, chat.getUserLow());
    assertSame(high, chat.getUserHigh());
    assertSame(high, chat.getRequestedBy());
    assertEquals(DirectConversationStatus.PENDING, chat.getStatus());
  }

  @Test
  void rejectsChatWithYourself() {
    User me = user(LOW);

    assertThrows(IllegalArgumentException.class, () -> new DirectConversation(direct(), me, me));
  }

  @Test
  void rejectsGroupConversation() {
    Conversation group = new Conversation(ConversationType.GROUP);

    assertThrows(
        IllegalArgumentException.class, () -> new DirectConversation(group, user(LOW), user(HIGH)));
  }

  private static Conversation direct() {
    Conversation conversation = new Conversation(ConversationType.DIRECT);
    ReflectionTestUtils.setField(conversation, "id", UUID.randomUUID());
    return conversation;
  }

  private static User user(UUID id) {
    User user = new User("u" + id.toString().substring(0, 8), id + "@example.com", "hash");
    ReflectionTestUtils.setField(user, "id", id);
    return user;
  }
}
