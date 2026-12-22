package com.socialactivityplanner.community_service.dto.response;

import com.socialactivityplanner.community_service.entity.DirectConversationStatus;
import java.time.Instant;
import java.util.UUID;

public record DirectConversationResponse(
    UUID conversationId,
    UUID requestedById,
    UUID recipientId,
    DirectConversationStatus status,
    Instant createdAt) {}
