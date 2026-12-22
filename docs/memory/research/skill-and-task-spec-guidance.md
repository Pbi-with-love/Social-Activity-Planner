# Skill and task-spec guidance

Question: What do Anthropic and OpenAI official docs say about writing an effective SKILL.md and a task spec a coding agent can run without asking questions? (Pass 2 adds OpenAI Codex and Claude Code task-spec contents.)

- Anthropic SKILL.md: body under 500 lines; description max 1,024 chars, third person; name max 64 chars. Source: https://platform.claude.com/docs/en/agents-and-tools/agent-skills/best-practices
- Anthropic: exact commands with "do not modify" for fragile steps; heuristics where judgment is needed. Same URL.
- Anthropic: reference files one level deep; table of contents over 100 lines; run-validate-fix loops. Same URL.

## Claude Code (https://code.claude.com/docs/en/best-practices, read in full)
- Verify: "Give Claude something it can run that comes back pass or fail." Ask for evidence: "the command it ran and its output"; "All tests pass" alone "tells you very little".
- Patterns: name the file and say what "fixed" looks like; e.g. "follow the pattern in HotDogWidget.php ... no new libraries".
- Interview: "Interview me until you could write the spec, then write it to SPEC.md." Then start a fresh session to build, with "a written definition of done".
- Unattended runs: know what done looks like; can it check its own work; what it may touch; what stops it (turn or budget cap); who signs off.
- Scope: say what only you know, e.g. "be ambitious: empty and error states" (fuller version on request).

## OpenAI Codex (https://learn.chatgpt.com/guides/best-practices, reached via 308 from developers.openai.com/codex/learn/best-practices)
- Verify: have Codex "create tests when needed, run the relevant checks, confirm the result, and review the work before you accept it."
- Done: state "What should be true before the task is complete," e.g. passing tests.
- Scope: name the "standards, architecture, safety requirements, or conventions"; name the files, examples or errors that matter.
- AGENTS.md: "an open-format README for agents"; include "What done means and how to verify work" and "do-not rules."
- Plan first: Plan mode lets Codex "gather context, ask clarifying questions, and build a stronger plan before implementation."
- Prompt fields (https://learn.chatgpt.com/docs/prompting): Goal, Context, Output, Boundaries ("What must stay unchanged?"). Codex examples use a "Constraints:" list and re-running repro steps after a fix.

Recommendation: Give the task spec a named example file or pattern, an exact pass/fail verify command, scope limits, a written done definition, and an interview step that writes the spec file.
Inference (not stated by sources): both vendors converge on verify, done, scope and examples; Claude's interview step asks questions up front, so "without asking questions" should mean "answers gathered before the build".
Not verified: both OpenAI pages were read through a summarizing fetch, so OpenAI quotes are paraphrase-grade; OpenAI on AGENTS.md length; Anthropic SKILL.md page not re-checked this pass.
