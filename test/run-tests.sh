#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
out="$(groovy mvn-convergence.groovy test/fixtures/deps.txt)"
printf '%s\n' "$out" | grep -qF 'dependencies: 16  artifacts: 11  conflicts: 4'
printf '%s\n' "$out" | grep -qF 'jackson-databind -> pin 2.13.3'
printf '%s\n' "$out" | grep -qF 'winner 2.13.3 depth=1 scope=compile'
printf '%s\n' "$out" | grep -qF 'commons-logging -> pin 1.2'
pom="$(groovy mvn-convergence.groovy --emit-pom test/fixtures/deps.txt)"
printf '%s\n' "$pom" | grep -qF '<dependencyManagement>'
count="$(printf '%s\n' "$pom" | grep -cF '<dependency>')"
[ "$count" -eq 4 ] || { echo "FAIL: expected 4 managed deps, got $count" >&2; exit 1; }
printf '%s\n' "$pom" | grep -qF '<version>2.13.3</version>'
printf '%s\n' "$pom" | grep -qF '<version>1.2</version>'
clean="$(groovy mvn-convergence.groovy --strict test/fixtures/clean.txt)"
printf '%s\n' "$clean" | grep -qF 'no version conflicts detected'
printf '%s\n' "$clean" | grep -qF 'conflicts: 0'
set +e
groovy mvn-convergence.groovy --strict test/fixtures/deps.txt >/dev/null 2>&1
strict_rc=$?
groovy mvn-convergence.groovy test/fixtures/missing.txt >/dev/null 2>&1
missing_rc=$?
groovy mvn-convergence.groovy --bogus test/fixtures/deps.txt >/dev/null 2>&1
opt_rc=$?
set -e
[ "$strict_rc" -eq 1 ] || { echo "FAIL: strict exit $strict_rc" >&2; exit 1; }
[ "$missing_rc" -eq 2 ] || { echo "FAIL: missing exit $missing_rc" >&2; exit 1; }
[ "$opt_rc" -eq 2 ] || { echo "FAIL: option exit $opt_rc" >&2; exit 1; }
echo "all mvn-convergence baseline tests passed"
