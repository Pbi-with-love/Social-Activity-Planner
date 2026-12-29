# Error handling

What the code does today. Everything goes through `exception/GlobalExceptionHandler.java`.
There are no controllers yet, so no endpoint returns these responses so far.

## Response format

`application/problem+json` (RFC 9457) plus two fields of ours: `code` and `timestamp`.

```json
{
  "title": "Duplicate Resource",
  "status": 409,
  "detail": "Email already in use",
  "instance": "/api/v1/users",
  "code": "EMAIL_TAKEN",
  "timestamp": "2026-12-22T17:58:27.970160Z"
}
```

Clients decide by `code`, never by `detail`: codes are stable, texts may change.

Validation errors (`VALIDATION_FAILED`) also carry `errors`, one message per field:

```json
"errors": { "email": "must be a well-formed email address" }
```

## Which exception gives which status

| Status | Raised by | `code` |
|---|---|---|
| 400 | `@Valid` on a request DTO | `VALIDATION_FAILED` |
| 400 | `InvalidRequestException` | Set where it is thrown |
| 400, 405, 415 | Spring: broken JSON, unknown enum value, bad UUID, missing parameter, wrong method or content type | `INVALID_REQUEST` |
| 401 / 403 | Spring Security. Its filter answers: 401 when anonymous, 403 when logged in | None yet, no `ProblemDetail` body |
| 403 | `GroupAccessDeniedException`, `ConversationAccessDeniedException` | Set where it is thrown |
| 404 | `ResourceNotFoundException` | Set where it is thrown |
| 409 | `DuplicateResourceException`, `AlreadyMemberException`, `OwnerCannotChangeException` | Set where it is thrown |
| 500 | Anything else, including `IllegalArgumentException`. The real error is only logged | `INTERNAL_ERROR` |

Duplicates are caught twice: the service checks first, and the database UNIQUE constraint catches two requests at once. Both give the same `code`, because `GlobalExceptionHandler` maps the constraint name. An unmapped constraint gives `DUPLICATE_RESOURCE`.

## Business errors by feature

| Feature | Case | Status | `code` |
|---|---|---|---|
| Users | Email already used | 409 | `EMAIL_TAKEN` |
| | Username already used | 409 | `USERNAME_TAKEN` |
| | User does not exist | 404 | `USER_NOT_FOUND` |
| Groups | Group does not exist | 404 | `GROUP_NOT_FOUND` |
| | Target is not in the group | 404 | `MEMBER_NOT_FOUND` |
| | Caller is not in the group | 403 | `NOT_A_MEMBER` |
| | Caller's role is too low | 403 | `ROLE_NOT_ALLOWED` |
| | User is already a member | 409 | `ALREADY_MEMBER` |
| | Removing the owner, changing their role, or naming another owner | 409 | `OWNER_CANNOT_CHANGE` |
| Conversations | Conversation does not exist | 404 | `CONVERSATION_NOT_FOUND` |
| | Caller is not in the chat | 403 | `NOT_A_PARTICIPANT` |
| | Caller is in the direct chat, but it is not accepted yet | 403 | `CHAT_NOT_ACCEPTED` |
| | Accepting your own request | 403 | `CANNOT_ACCEPT_OWN_REQUEST` |
| | Starting a chat with yourself | 400 | `CANNOT_CHAT_WITH_SELF` |
| Messages | Message does not exist in this chat | 404 | `MESSAGE_NOT_FOUND` |
| | Editing someone else's message or a system message | 403 | `NOT_MESSAGE_SENDER` |

Not errors: requesting a direct chat that already exists returns it, and a message `limit` outside 1–100 is moved into the range.

## Validation rules

| Request | Rules |
|---|---|
| Create user | `userName` 2–25 characters, letters, digits and `_`; valid `email`, at most 255 characters; `password` at least 8 characters and at most 72 bytes |
| Update user | Same `userName` and `email` rules; at least one field |
| Create group | `name` required, at most 100 characters |
| Update group | At least one field; `name` not blank, at most 100 characters |
| Add member | `userId` required; `role` optional, default `MEMBER` |
| Change role | `role` required |
| Send or edit message | `content` not blank |

Role values must be uppercase in requests (`ADMIN`).

## Adding a new error

1. Add the code to `ErrorCode`. Never rename one that clients already use.
2. Throw an existing `ApiException` subclass with the right status from the service. No try/catch in controllers, no new handler.
3. The message is sent to the caller: no internal names, SQL or secrets.
4. New UNIQUE constraint? Map its name in `GlobalExceptionHandler` and test it in `DatabaseIntegrationTest`.
5. `IllegalArgumentException` is for bugs only.

## Known gaps

1. 401/403 from Spring Security have no body or `code`. Do it together with login.
2. If one field breaks several rules, only one message is returned.
3. Two users requesting the same direct chat at the same moment: one gets `DUPLICATE_RESOURCE` instead of the existing chat.
