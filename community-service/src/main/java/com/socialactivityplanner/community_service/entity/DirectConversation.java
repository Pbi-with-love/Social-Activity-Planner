package com.socialactivityplanner.community_service.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

/** A 1-1 chat. The user pair is stored ordered (user_low < user_high) so each pair exists once. */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "direct_conversation")
public class DirectConversation {

  @Id
  @Column(name = "conversation_id")
  private UUID conversationId;

  @MapsId
  @OneToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "conversation_id")
  private Conversation conversation;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "user_low", nullable = false)
  private User userLow;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "user_high", nullable = false)
  private User userHigh;

  @Column(nullable = false, length = 10)
  private DirectConversationStatus status;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "requested_by", nullable = false)
  private User requestedBy;

  @CreationTimestamp
  @Column(name = "created_at", nullable = false, updatable = false)
  private Instant createdAt;

  /** Starts a pending 1-1 chat that {@code recipient} still has to accept. */
  public DirectConversation(Conversation conversation, User requester, User recipient) {
    this.conversation = Objects.requireNonNull(conversation, "conversation must not be null");
    Objects.requireNonNull(requester, "requester must not be null");
    Objects.requireNonNull(recipient, "recipient must not be null");
    if (conversation.getType() != ConversationType.DIRECT) {
      throw new IllegalArgumentException("conversation must be of type DIRECT");
    }
    if (requester.getId().equals(recipient.getId())) {
      throw new IllegalArgumentException("Cannot start a direct conversation with yourself");
    }

    boolean requesterIsLow = isBefore(requester.getId(), recipient.getId());
    this.userLow = requesterIsLow ? requester : recipient;
    this.userHigh = requesterIsLow ? recipient : requester;
    this.requestedBy = requester;
    this.status = DirectConversationStatus.PENDING;
    this.conversationId = conversation.getId();
  }

  public boolean isParticipant(UUID userId) {
    return userLow.getId().equals(userId) || userHigh.getId().equals(userId);
  }

  /** The participant who did not send the request. */
  public User getRecipient() {
    return requestedBy.getId().equals(userLow.getId()) ? userHigh : userLow;
  }

  public void accept() {
    this.status = DirectConversationStatus.ACCEPTED;
  }

  /**
   * Orders UUIDs the way PostgreSQL does (unsigned, byte by byte), which the user_low < user_high
   * CHECK relies on. {@link UUID#compareTo} compares signed longs, so it can disagree.
   */
  public static boolean isBefore(UUID a, UUID b) {
    int msb = Long.compareUnsigned(a.getMostSignificantBits(), b.getMostSignificantBits());
    return msb != 0
        ? msb < 0
        : Long.compareUnsigned(a.getLeastSignificantBits(), b.getLeastSignificantBits()) < 0;
  }
}
