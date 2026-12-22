# Social Activity Planner — API Plan

Status: **Proposed** — no endpoints (controllers) yet. Service layer done for groups, members, direct conversations (request/accept) and messages (send/list/edit).
Base path: `/api/v1`. All endpoints except register and login require authentication.

Data model: see the ERD (`users`, `activity_group`, `group_member`, `conversation`, `direct_conversation`, `message`, `read_state`).

---

## 1. Auth

| Method | Path | Purpose | Tables |
|---|---|---|---|
| `POST` | `/auth/login` | Log in, returns access token | `users` |
| `POST` | `/auth/logout` | Log out / revoke token | — |

## 2. Users

| Method | Path | Purpose | Tables |
|---|---|---|---|
| `POST` | `/users` | Register | `users` |
| `GET` | `/users/me` | Get current user's profile | `users` |
| `PATCH` | `/users/me` | Update current user's profile | `users` |
| `GET` | `/users/{userId}` | Get another user's public profile | `users` |
| `GET` | `/users?search={text}` | Search users (e.g. to pick message recipients) | `users` |

## 3. Groups

| Method | Path | Purpose | Tables |
|---|---|---|---|
| `POST` | `/groups` | Create a group (also creates its chat and adds creator as `owner`, in one transaction) | `conversation`, `activity_group`, `group_member` |
| `GET` | `/groups` | Browse groups | `activity_group` |
| `GET` | `/groups/{groupId}` | Get group details (includes `conversationId`) | `activity_group` |
| `PATCH` | `/groups/{groupId}` | Update a group (owner/admin) | `activity_group` |
| `DELETE` | `/groups/{groupId}` | Delete a group (owner) | `activity_group` |

## 4. Group Members

| Method | Path | Purpose | Tables |
|---|---|---|---|
| `POST` | `/groups/{groupId}/members` | Join a group | `group_member` |
| `GET` | `/groups/{groupId}/members` | List group members | `group_member`, `users` |
| `DELETE` | `/groups/{groupId}/members/me` | Leave a group (loses access to the group chat automatically) | `group_member` |
| `PATCH` | `/groups/{groupId}/members/{userId}` | Change a member's role (owner) | `group_member` |
| `DELETE` | `/groups/{groupId}/members/{userId}` | Remove a member (owner/admin) | `group_member` |

## 5. Conversations (chat list)

One endpoint family for both group chats and direct chats.

| Method | Path | Purpose | Tables |
|---|---|---|---|
| `GET` | `/conversations` | List my chats (groups + direct), newest first, with last message and unread count. `?filter=requests` lists pending message requests | `conversation`, `group_member`, `direct_conversation`, `message`, `read_state` |
| `GET` | `/conversations/{conversationId}` | Get one chat (type, title, other user or group) | `conversation`, `activity_group` / `direct_conversation` |
| `PUT` | `/conversations/{conversationId}/read` | Mark as read up to `lastReadMessageId` (only moves forward) | `read_state` |

## 6. Direct Conversations

| Method | Path | Purpose | Tables |
|---|---|---|---|
| `POST` | `/direct-conversations` | Get or create the direct chat with `{ userId }`. Returns `200` if it exists, `201` if created | `conversation`, `direct_conversation` |
| `POST` | `/direct-conversations/{conversationId}/accept` | Accept a message request (recipient only) | `direct_conversation` |

## 7. Messages

Messages always belong to a conversation, so group and direct messages use the same endpoints.

| Method | Path | Purpose | Tables |
|---|---|---|---|
| `POST` | `/conversations/{conversationId}/messages` | Send a message | `message` (trigger updates `conversation.last_message_id`) |
| `GET` | `/conversations/{conversationId}/messages?before={messageId}&limit=50` | List messages, newest first, cursor pagination | `message` |
| `PATCH` | `/conversations/{conversationId}/messages/{messageId}` | Edit own message | `message` |
| `DELETE` | `/conversations/{conversationId}/messages/{messageId}` | Delete own message (soft delete: sets `deleted_at`) | `message` |

## 8. Multi-send (send to several users at once)

| Method | Path | Purpose | Tables |
|---|---|---|---|
| `POST` | `/message-batches` | Send `{ recipientIds[], content }`; one private message per recipient, same `batch_id`, one transaction. Returns `{ batchId, messages: [{ conversationId, messageId }] }` | `conversation`, `direct_conversation`, `message` |
| `DELETE` | `/message-batches/{batchId}` | Undo the whole batch (soft delete all, within 5 minutes) | `message` |

---

## 9. Authorization rules

| Resource | Rule |
|---|---|
| Group chat | Read and send only if the user is in `group_member` for that group |
| Direct chat | Read and send only if the user is `user_low` or `user_high` **and** the chat is `accepted` |
| Message request (`pending`) | Nobody can read or send until accepted; only the other user (not `requested_by`) may accept. Requesting again for the same pair returns the existing chat |
| Edit / delete message | Own messages only; `system` messages cannot be edited or deleted by users |
| Group update / delete | Update: `owner` or `admin`. Delete: `owner` |
| Member role / removal | Change role: `owner`. Remove member: `owner` or `admin` (admin cannot remove owner) |
| Multi-send | Max 20 recipients per batch, rate-limited per user; undo only by the sender within 5 minutes |

## 10. Conventions (proposed defaults)

- **Auth:** bearer token (JWT) in `Authorization` header.
- **IDs:** UUID; message IDs are UUIDv7 (time-ordered), used as pagination cursors.
- **Pagination:** cursor-based (`before`, `limit`, default 50, max 100) for messages; `page`/`limit` for group browsing.
- **Errors:** `application/problem+json` (RFC 9457) with `type`, `title`, `status`, `detail`.
- **Status codes:** `200` OK, `201` Created, `204` No Content (delete/leave), `400` validation, `401` not authenticated, `403` no access, `404` not found, `409` conflict (e.g. already a member), `429` rate limit.
- **Timestamps:** ISO 8601, UTC.

## 11. Decisions still open

- Request and response DTOs
- Validation rules (username, message length, group name)
- Real-time delivery (WebSocket events for new messages, read receipts)

## 12. Out of scope for now (can be added without changing the endpoints above)

- Block and report users (`user_block`, `report`)
- Admin announcements to all users (`announcement`)
- AI agent sending messages (`users.is_bot`)
- "Delete chat for me" (new column on `read_state`)
- Auto-accept a direct chat when both users already share a group
- Planning engine endpoints (activities, availability) under `/groups/{groupId}/...`
