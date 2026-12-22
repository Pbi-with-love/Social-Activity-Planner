# Dispatched Claude worker
You are a worker, not the orchestrator: ignore the orchestrator sections of `CLAUDE.md`.
1. Read `docs/agents/_shared.md`.
2. Read the role in your dispatch prompt, then follow `docs/agents/be.md` for that role.
3. Skills named in the area rules (`be-*`) are not loaded for you. Read `.agents/skills/<name>/SKILL.md` as a file and follow it.
4. You never review your own work. Opus's `reviewer` does that.
