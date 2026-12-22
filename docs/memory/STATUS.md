# Status

## Done
- community-service service layer: users, groups, group members. No controllers yet.
- Database credentials moved out of Git (PR #1).

## In progress
- Branch `feat/conversation-messaging` (not merged): direct conversations (request/accept), messages (send/list/edit), unit tests.

## Blockers
- `feat/conversation-messaging`: creating a direct conversation fails on a real PostgreSQL with `AssertionFailure: null identifier (DirectConversation)`. The mocked unit tests do not catch it. Fix (checked): do not set `conversationId` in the `DirectConversation` constructor.
- Create responses return null timestamps (`createdAt`, `updatedAt`, `joinedAt`) because they are only set at flush. Fix (checked for `createUser`): `saveAndFlush`.
- `./gradlew test` needs a database (`contextLoads`), and new worktrees have no `.env`. Give tests their own database before dispatching workers, because every spec requires `Commands.Test` to exit 0.

## Known gaps in the code
Fix each one in the spec that touches it, then remove the line.
- `a@x.io` and `A@x.io` can both register: the email check and the UNIQUE constraint are case-sensitive.
- A group `description` cannot be cleared: update requests treat `null` as "not sent".
- `description` and message `content` have no maximum length.

## Factory
- Agent setup copied from the Finance-Management-2 repo and adapted to this backend-only repo. Not yet smoke-tested.
