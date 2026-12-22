package com.socialactivityplanner.community_service.repository;

import com.socialactivityplanner.community_service.entity.Message;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MessageRepository extends JpaRepository<Message, UUID> {

  // Ids are UUIDv7 (time-ordered), so "id DESC" is newest first and "id < cursor" is older.
  // The sender is fetched eagerly because MessageResponse needs its username (avoids N+1).

  @EntityGraph(attributePaths = "sender")
  List<Message> findByConversationIdOrderByIdDesc(UUID conversationId, Limit limit);

  @EntityGraph(attributePaths = "sender")
  List<Message> findByConversationIdAndIdLessThanOrderByIdDesc(
      UUID conversationId, UUID beforeId, Limit limit);

  Optional<Message> findByIdAndConversationId(UUID messageId, UUID conversationId);
}
