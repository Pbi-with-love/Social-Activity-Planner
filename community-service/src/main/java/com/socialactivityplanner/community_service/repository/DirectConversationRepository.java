package com.socialactivityplanner.community_service.repository;

import com.socialactivityplanner.community_service.entity.DirectConversation;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface DirectConversationRepository extends JpaRepository<DirectConversation, UUID> {

  /** {@code userLowId} must sort before {@code userHighId}; see DirectConversation#isBefore. */
  Optional<DirectConversation> findByUserLowIdAndUserHighId(UUID userLowId, UUID userHighId);

  /** Only accepted chats can be read or written; a pending one is still just a request. */
  @Query(
      """
      select count(d) > 0 from DirectConversation d
      where d.conversationId = :conversationId
        and d.status = com.socialactivityplanner.community_service.entity.DirectConversationStatus.ACCEPTED
        and (d.userLow.id = :userId or d.userHigh.id = :userId)
      """)
  boolean isAcceptedParticipant(UUID conversationId, UUID userId);
}
