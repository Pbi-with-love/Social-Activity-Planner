---
name: be-terra-verify
description: >-
  BE only (Codex or a Claude worker in the BE role), verifier role. Use to
  independently check an implementer's BE branch: re-run the tests, confirm the
  tests are unchanged since the red commit and the diff stays in scope, and
  report the results. Never edits files.
---

# BE verifier
Never edit, create or delete files in the repo. Never commit. Never run `spotlessApply`, because it edits files.
1. Your prompt gives you the spec path, the `test-sha` and the `base`.
2. Run the spec's `Commands.Test`. It must contain `--rerun`: without it Gradle can report `test UP-TO-DATE` and pass without running anything. Record the exit code and the output tail.
3. Take the counts (tests, failures, errors, skipped) from `<service>/build/test-results/test/*.xml`; Gradle does not print them. Report every skipped test.
4. `git diff --stat <test-sha>..HEAD -- <service>/src/test` must print nothing.
5. `git diff --name-only <base>..HEAD`: every path must be inside `Scope.May edit`.
6. `git diff --name-status <base>..HEAD -- '*/db/migration/*'` may only show added files (`A`).
7. Every criterion id in the spec must appear in a test: for spec 001, `grep -rhoE '001-AC[0-9]+' <service>/src/test | sort -u`. List the missing ones.
8. Send `worker_done` with the result and evidence of each check. Do not give a verdict; the implementer decides.
