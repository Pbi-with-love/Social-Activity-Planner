# SDD tools for agents: spec structure and what makes agents implement correctly
Question: How do Spec Kit, Kiro, OpenSpec (and similar) structure a spec, and which parts make an agent implement correctly?

- Spec Kit spec template sections, in order: User Scenarios & Testing (mandatory), Edge Cases, Requirements (mandatory), Success Criteria (mandatory), Assumptions. Source: https://raw.githubusercontent.com/github/spec-kit/main/templates/spec-template.md
- Spec Kit marks unclear points inline as `[NEEDS CLARIFICATION: ...]`. No maximum count is stated on the official template page. Same source.
- Kiro splits work into requirements.md, design.md and tasks.md; optional sub-tasks marked `*` do not block completion. Source: https://kiro.dev/docs/specs/
- OpenSpec writes `## ADDED Requirements` with WHEN/THEN scenarios. Source: https://raw.githubusercontent.com/Fission-AI/OpenSpec/main/README.md
- OpenSpec MODIFIED/REMOVED rules: not verified. The README shows only ADDED; https://openspec.dev/docs is install-only.

Criticism (opened this pass):
- Too long to review: Böckeler's Fowler article says Spec Kit's output was "very verbose and tedious to review", and Kiro "turned this small bug into 4 'user stories' with a total of 16 acceptance criteria." Source: https://martinfowler.com/articles/exploring-gen-ai/sdd-3-tools.html
- Ignored parts and duplicated code: "I frequently saw the agent ultimately not follow all the instructions." Spec Kit's agent "ignored the notes that these were descriptions of existing classes" and "generated them all over again, creating duplicates." Same source.
- Over-building: "the agent go way overboard because it was too eagerly following instructions." Same source.
- Checklists ticked without checking: Spec Kit issue 646 reports the "No [NEEDS CLARIFICATION] markers remain" box checked while the markers stayed in the body. Source: https://github.com/github/spec-kit/issues/646 (one reporter, closed as stale, no maintainer reply). Fowler adds "there is no 100% guarantee that they will be respected." Same Fowler source.
- Snippet only, not opened: arXiv 2606.27045 says one whole-system prompt pushes agents toward over-engineering; arXiv 2608.25202 (CMU/Google) says implementation detail may help agents while specs decay. https://arxiv.org/pdf/2606.27045 and https://arxiv.org/pdf/2608.25202

What prevented it: no source reports a spec element that worked. Spec Kit's checklists were the intended guard and Fowler says they are not guaranteed. (Inference) Naming existing code paths and requiring a command run before a box is ticked targets the observed failures; neither is tested by these sources.

Recommendation: Keep each spec to one change, use Spec Kit's inline markers, and size the workflow to the task (Fowler: "a sledgehammer to crack a nut"). Tick checklist items only after a command output confirms them.

Not verified: OpenSpec MODIFIED/REMOVED rules; Spec Kit marker limit; Kiro requirement-to-test links; full text of arXiv 2608.25202 and 2606.27045; Fowler article author and date (not in fetched output); any criticism beyond Fowler and issue 646. Research budget (5 calls) is used up.
