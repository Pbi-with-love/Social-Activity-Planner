# Status

## Done
- community-service service layer: users, groups, group members. No controllers yet.
- Database credentials moved out of Git (PR #1).

## In progress
- Branch `feat/conversation-messaging` (not merged): direct conversations (request/accept), messages (send/list/edit), unit tests.

## Blockers
- `feat/conversation-messaging`: creating a direct conversation fails on a real PostgreSQL with `AssertionFailure: null identifier (DirectConversation)`. The mocked unit tests do not catch it.
- Create responses return null timestamps (`createdAt`, `updatedAt`, `joinedAt`) because they are only set at flush.
- `./gradlew test` needs a database (`contextLoads`), and new worktrees have no `.env`. Give tests their own database before dispatching workers, because every spec requires `Commands.Test` to exit 0.

## Factory
- Agent setup copied from the Finance-Management-2 repo and adapted to this backend-only repo. Not yet smoke-tested.
