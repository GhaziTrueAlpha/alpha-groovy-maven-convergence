#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
out="$(groovy mvn-convergence.groovy test/fixtures/deps.txt)"
printf '%s\n' "$out" | grep -qF 'dependencies: 16  artifacts: 11  conflicts: 4'
printf '%s\n' "$out" | grep -qF 'jackson-databind -> pin 2.13.3'
printf '%s\n' "$out" | grep -qF 'winner 2.13.3 depth=1 scope=compile'
printf '%s\n' "$out" | grep -qF 'commons-logging -> pin 1.2'
printf '%s\n' "$out" | grep -qF 'via=com.example:shop:1.0.0 > com.example:legacy-bridge:1.4.0'
pom="$(groovy mvn-convergence.groovy --emit-pom test/fixtures/deps.txt)"
printf '%s\n' "$pom" | grep -qF '<dependencyManagement>'
count="$(printf '%s\n' "$pom" | grep -cF '<dependency>')"
[ "$count" -eq 4 ] || { echo "FAIL: expected 4 managed deps, got $count" >&2; exit 1; }
printf '%s\n' "$pom" | grep -qF '<version>2.13.3</version>'
printf '%s\n' "$pom" | grep -qF '<version>1.2</version>'
json_out="$(groovy mvn-convergence.groovy --json test/fixtures/deps.txt)"
printf '%s\n' "$json_out" | grep -qF '"dependencies":16'
printf '%s\n' "$json_out" | grep -qF '"artifacts":11'
printf '%s\n' "$json_out" | grep -qF '"conflicts":['
printf '%s\n' "$json_out" | grep -qF '"winner":"2.13.3"'
printf '%s\n' "$json_out" | grep -qF '"via":["com.example:shop:1.0.0","com.example:legacy-bridge:1.4.0"]'
clean="$(groovy mvn-convergence.groovy --strict test/fixtures/clean.txt)"
printf '%s\n' "$clean" | grep -qF 'no version conflicts detected'
printf '%s\n' "$clean" | grep -qF 'conflicts: 0'
pref="$(groovy mvn-convergence.groovy test/fixtures/prefixed.txt)"
printf '%s\n' "$pref" | grep -qF 'dependencies: 2  artifacts: 1  conflicts: 1'
printf '%s\n' "$pref" | grep -qF 'guava -> pin 32.0.0-jre'
noisy="$(groovy mvn-convergence.groovy test/fixtures/noise.txt)"
printf '%s\n' "$noisy" | grep -qF 'dependencies: 3  artifacts: 1  conflicts: 1'
printf '%s\n' "$noisy" | grep -qF 'slf4j-api -> pin 1.7.36'
set +e
groovy mvn-convergence.groovy --strict test/fixtures/deps.txt >/dev/null 2>&1
strict_rc=$?
groovy mvn-convergence.groovy test/fixtures/missing.txt >/dev/null 2>&1
missing_rc=$?
groovy mvn-convergence.groovy --bogus test/fixtures/deps.txt >/dev/null 2>&1
opt_rc=$?
groovy mvn-convergence.groovy test/fixtures/empty.txt >/dev/null 2>&1
empty_rc=$?
groovy mvn-convergence.groovy --emit-pom --json test/fixtures/deps.txt >/dev/null 2>&1
combo_rc=$?
groovy mvn-convergence.groovy >/dev/null 2>&1
noargs_rc=$?
set -e
[ "$strict_rc" -eq 1 ] || { echo "FAIL: strict exit $strict_rc" >&2; exit 1; }
[ "$missing_rc" -eq 2 ] || { echo "FAIL: missing exit $missing_rc" >&2; exit 1; }
[ "$opt_rc" -eq 2 ] || { echo "FAIL: option exit $opt_rc" >&2; exit 1; }
[ "$empty_rc" -eq 2 ] || { echo "FAIL: empty exit $empty_rc" >&2; exit 1; }
[ "$combo_rc" -eq 2 ] || { echo "FAIL: combo exit $combo_rc" >&2; exit 1; }
[ "$noargs_rc" -eq 2 ] || { echo "FAIL: noargs exit $noargs_rc" >&2; exit 1; }
help_out="$(groovy mvn-convergence.groovy --help)"
printf '%s\n' "$help_out" | grep -qF 'mvn-convergence'
echo "all mvn-convergence tests passed"
