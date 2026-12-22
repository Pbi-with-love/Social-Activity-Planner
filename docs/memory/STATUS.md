# Status

## Done
- community-service service layer: users, groups, group members. No controllers yet.
- Database credentials moved out of Git (PR #1).

## In progress
- PR #5 (`feat/conversation-messaging`): direct conversations (request/accept), messages (send/list/edit), error mapping fixes (409, 401/403, `InvalidRequestException`). Merge it before dispatching workers: the BE skill refers to its code.

## Blockers
- Create responses return null timestamps (`createdAt`, `updatedAt`, `joinedAt`) because they are only set at flush. Fix (checked for `createUser`): `saveAndFlush`.
- `./gradlew test` needs a database (`contextLoads`), and new worktrees have no `.env`. The user copies it into each worktree, because every spec requires `Commands.Test` to exit 0.

## Known gaps in the code
Fix each one in the spec that touches it, then remove the line.
- `a@x.io` and `A@x.io` can both register: the email check and the UNIQUE constraint are case-sensitive.
- A group `description` cannot be cleared: update requests treat `null` as "not sent".
- `description` and message `content` have no maximum length.
- Soft-deleted messages are still listed and editable: `Message` does not map `deleted_at` (PR #5).
- 401/403 raised by Spring Security have no `ProblemDetail` body.

## Factory
- Agent setup copied from the Finance-Management-2 repo and adapted to this backend-only repo. Not yet smoke-tested.
