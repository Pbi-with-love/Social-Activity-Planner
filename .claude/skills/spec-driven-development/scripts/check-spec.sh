#!/bin/sh
# Checks that a spec is ready for a worker. Exit 0 = ready, 1 = not ready.
# Usage, from the repo root: check-spec.sh docs/specs/001-user-register.md
f=$1
[ -f "$f" ] || { echo "FAIL no such spec: $f"; exit 1; }
bad=0
fail() { echo "FAIL $1"; bad=1; }
section() { awk -v h="## $1" '$0 == h {on=1; next} /^## / {on=0} on' "$f"; }

left=$(grep -nE '\{\{|NNN|TODO|TBD' "$f") && fail "not filled in:
$left"

for s in "Goal" "Existing code" "Acceptance criteria" "Out of scope" "Decisions" "Scope" "Tests" "Commands"; do
  section "$s" | grep -q '[^[:space:]]' || fail "section missing or empty: $s"
done

for p in $(section "Existing code" | grep -oE '`[^` ]+/[^` ]+\.(java|sql|ya?ml|kts|md)`' | tr -d '`'); do
  [ -e "$p" ] || fail "existing code not found (use the full path): $p"
done

defined=$(section "Acceptance criteria" | sed -nE 's/^- \[ \] (AC[0-9]+):.*/\1/p')
tested=$(section "Tests" | grep -oE 'AC[0-9]+' | sort -u)
[ -n "$defined" ] || fail "no criteria of the form '- [ ] AC1: ...'"
for id in $(echo "$defined" | sort | uniq -d); do fail "criterion id used twice: $id"; done
for id in $defined; do echo "$tested" | grep -qx "$id" || fail "criterion without a test: $id"; done
for id in $tested; do echo "$defined" | grep -qx "$id" || fail "test for an unknown criterion: $id"; done
n=$(echo "$defined" | grep -c AC)
[ "$n" -gt 10 ] && echo "WARN $n criteria: consider splitting the spec"

asks=$(section "Open questions" | grep -E '^- ASK:') && fail "ASK the user before dispatching:
$asks"

[ "$bad" = 0 ] && echo "OK $f ($n criteria)"
exit "$bad"
