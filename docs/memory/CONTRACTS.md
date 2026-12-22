# Service contracts (REST + events)
The only place services meet. Owner: Opus via spec-writer (written in the spec's commit, before dispatch). Workers read only; a need that is missing → mock inside your own service and list it under Contract needs.

Format per REST endpoint:

### METHOD /path
- Request: <body / params>
- Response: <status + body>
- Errors: <status + body>
- Status: requested (by <service>, spec NNN) | agreed (spec NNN) | implemented (spec NNN)

Format per event: `### EVENT <name>` with `Producer`, `Consumers`, `Payload`, `Status` (same values).

The post-merge hook lists every entry not yet `implemented` after each merge.
Planned endpoints (not yet contracts): see `docs/api-plan.md`.
