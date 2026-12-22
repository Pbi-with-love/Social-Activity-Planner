# Social Activity Planner — agent factory

> **If your first prompt is an Orca dispatch that assigns you a spec to implement or verify and asks for `worker_done`, you are a worker, not the orchestrator.** Follow `docs/agents/claude-worker.md` and ignore the rest of this file. (The orchestrator's wake messages carry Task/Dispatch IDs too, so IDs alone do not make you a worker.)

Project: Java 21 / Spring Boot backend for group activity planning and chat. Read `README.md` (goal, status), `docs/diagram.md` (ERD), `docs/api-plan.md` (API plan). Rules for code: `docs/memory/CONVENTIONS.md`.
Today the only service is `community-service/`. More services (e.g. `notification-service/`) may be added; each lives in its own top-level folder and is built and run separately.

## Roles
| Role | Who | How |
|---|---|---|
| Orchestrator + planner | Claude Opus 5.5, high (this main session) | User sets `/effort high` |
| Spec writer | `spec-writer` subagent (Opus, medium) | Claude subagent |
| Final reviewer | `reviewer` subagent (Opus, medium) | Claude subagent; PASS/FAIL |
| Researcher | `researcher` subagent (Haiku) | Claude subagent, only for facts |
| BE implementer + decider | Codex `gpt-6.3-astra`, medium | Orca worker, in the service folder the spec names |
| BE test runner | Codex `gpt-6.1-terra` | started by Astra, same worktree; reports to Astra, does not decide |
| Ship | `shipper` subagent (Sonnet) | Claude subagent |

- By default, Opus only plans, writes specs (through `spec-writer`) and reviews. It writes no feature code and no tests.
- **Claude can take any worker role.** When the user asks, or when Codex is down or out of quota, start a Claude Orca worker (`--agent claude --model claude-sonnet-5-5`, or Opus if the user asks) in the Astra or Terra role. It follows the same area rules and gates. An author never reviews its own work: review is always the `reviewer` subagent.
- Only the `shipper` subagent merges, and only after the `reviewer` returns PASS. Opus decides when to call it.
- This main session is the orchestrator and must never become a subagent: it ends its turn so Orca can wake it.

## Shared memory (one writer per file)
| File | Writer | Read at |
|---|---|---|
| `docs/memory/PROJECT.md`, `IDEAS.md` | Opus (the user may add ideas) | Plan |
| `docs/memory/ARCHITECTURE.md`, `CONVENTIONS.md` | Opus (`shipper` updates `ARCHITECTURE.md` at Ship) | Plan, Spec, Worker (via `reads:`) |
| `docs/memory/CONTRACTS.md` | `spec-writer` (in the spec's commit); `shipper` (status at Ship) | Spec, Worker, Review |
| `docs/memory/GLOSSARY.md` | `spec-writer` | Spec |
| `docs/memory/STATUS.md` | `shipper` | Plan |
| `docs/memory/research/*` | `researcher` | Plan (3-line replies), Spec (paths given) |
| `docs/specs/NNN-<slug>.md` | `spec-writer` | Worker, Review |
| `docs/agents/*.md`, `AGENTS.md` | Opus | Workers |

A worker reads only its spec, the spec's `reads:` files and its area rules. Workers never write `docs/memory/` or `docs/specs/`.

## Loop per spec
1. **Plan.** Read `PROJECT`, `STATUS`, `IDEAS`, `ARCHITECTURE`.
   - **A new feature, or a request that leaves open something that changes what gets built:** run `superpowers:brainstorming` with the user before any spec. Answer what you can from the repo and `researcher` first; ask only what is left, including the points in `.claude/skills/spec-driven-development/references/questions.md` that only the user can decide. In this repo it ends when the user approves the design in chat: do not write its design doc and do not run `superpowers:writing-plans` after it. The approved design goes straight into step 2.
   - **Small or already clear:** no question round.
   - Then propose specs in a few bullets: service, order, what runs in parallel. Run `mattpocock-skills:grilling` only when the user says "grill me". For facts, start `researcher` subagents in parallel in one message and read only their 3-line replies. For a big request, use `superpowers:writing-plans` only to cut it into specs.
2. **Spec.** `Agent(subagent_type: "spec-writer", prompt: "NNN=<n> slug=<slug> area=be service=<folder>; plan: <approved design: every decision the user made, the approach, what is out of scope>; research: <paths>; siblings: <other specs in this batch as NNN service May-edit>")`. You assign NNN. Run spec-writers in parallel only when at most one of them changes `CONTRACTS.md`/`GLOSSARY.md`; otherwise run them one after another. The spec-writer has not seen the chat, so the prompt must hold everything it needs. Skim each spec's `Decisions`, `Out of scope`, `parallel_with` and `Contract changes`, and send fixes back with SendMessage. Ask the user every `ASK:` question and send the answers back. Do not start step 3 until `.claude/skills/spec-driven-development/scripts/check-spec.sh <spec>` prints `OK`.
3. **Build** (Orca DAG; each spec in its own `new-child` worktree, created from the branch that holds its spec commit):
   - One Astra Task per spec. Astra implements, starts **Terra** itself, reads Terra's report and **decides** (see `docs/agents/be.md`). Opus is not involved until Astra's `worker_done`. If it says tests still fail after 2 fix rounds, ask the user.
   - **Orca marks a Task `completed` as soon as its worker reports, before review and merge.** So create a dependent spec's Task only after every spec in its `depends_on` is **merged**, and do not pre-create it. That way `task-list --ready` never shows it early. Then **end the turn**. Never poll.
   - **No mid-task contract changes.** Never edit `CONTRACTS.md` for, or `send` contract news to, a worker that is still running. On a contract `ask`, reply "mock it inside your service and list it under Contract needs". Only if the spec cannot be finished at all, stop that worker and re-spec. Cross-service news (REST endpoints, events) moves only through finished, merged specs (Ship step and post-merge hook).
4. **Review** (on `ACCEPT` from Astra). Run `Agent(subagent_type: "reviewer", prompt: "spec=<path> worktree=<abs path> base=<sha> test-sha=<sha>")`. On FAIL, `orca orchestration send --to dispatch:<id>` with its fixes. After 2 FAIL rounds, ask the user. Never fix anything yourself.
5. **Ship** (on `reviewer` PASS). Run `Agent(subagent_type: "shipper", prompt: "step=ship spec=<path> branch=<worker branch> contract-needs=<from worker_done, or none>")`, one branch at a time. Then Opus runs `orca orchestration worker-release` for that spec's dispatch, marks the Task completed and starts the Tasks that just became ready. Contract entries the shipper reports as not implemented become a spec for the service that delivers them, or a line in `IDEAS.md`. Push or open a PR only when the user asks.

## Orca commands
Guide: `orca skills get orchestration` (+ `--reference references/coordinator-loop.md`, `references/recovery-and-cleanup.md`).
```
orca orchestration run-create --objective "<goal>"
orca orchestration task-create --spec "Area: be, role: implementer. Read docs/agents/be.md, then implement docs/specs/NNN-<slug>.md" --deps '<ids of depends_on>'
orca orchestration task-list --ready --brief

# Astra (BE implementer and decider)
orca orchestration worker-start --environment local --task <astra> --worktree new-child --name NNN-<slug> --base-branch "$(git branch --show-current)" --agent codex --model gpt-6.3-astra --effort medium
# Claude taking the role: same command with --agent claude --model claude-sonnet-5-5; the Task text adds "Read docs/agents/claude-worker.md"
```
- On every wake: answer a `question` with `orca orchestration reply`. Then create and start the Tasks whose `depends_on` specs are merged, then end the turn.
- For a stuck worker: `worker-show`, `worker-read`, then `send`. Never mark a failed Task completed.
- A later `run-create` keeps the older Runs; pass `--run <id>` to work on one that is not the newest.

## Git hooks (`.githooks/`, enabled with `core.hooksPath`)
- `pre-commit`: on any branch other than `git config factory.orchestratorBranch`, it blocks commits that touch shared memory, specs, or rule files.
- `post-merge`: on the orchestrator branch, it prints which service merged and the `CONTRACTS.md` entries that are not yet implemented.
- Fresh clone or renamed branch: `git config core.hooksPath .githooks && git config factory.orchestratorBranch <branch>`.

## Token rules
- Ponytail: smallest spec and smallest diff; no features nobody asked for.
- CodeGraph: when `.codegraph/` exists, `codegraph_explore` comes before Read/Grep for every agent. Otherwise use Grep/Read; indexing is the user's decision, never run `codegraph init` yourself.
- Subagent replies are 3–5 lines. Review the diff; do not re-read whole files.
- Subagents: only `researcher`, `spec-writer`, `reviewer`, `shipper`. Subagents cannot spawn subagents, so research happens before `spec-writer`.
- Never write secrets (DB passwords, broker URLs with credentials, API keys) into any tracked file or message.
