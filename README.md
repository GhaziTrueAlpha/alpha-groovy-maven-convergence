# Maven Convergence Advisor

Maven builds quietly pick one version when a dependency appears multiple times in the tree, and the resulting runtime surprises are painful to trace by hand. This single-file Groovy tool parses mvn dependency:tree text output, detects every multi-version artifact, applies Maven nearest-wins ordering, and shows the path that pulled in each occurrence. It can print a ready-to-paste dependencyManagement snippet, emit JSON, or act as a strict CI gate.

**Stack:** Groovy  
**Edition:** Public  
**Maintainer:** Alpha Insiders

## Features
- Parses dependency:tree text including [INFO] prefixes, annotation suffixes, optional markers, and depth prefixes
- Conflict report with nearest-wins winner, tie-break by first declaration, scope, and root-to-node path for every occurrence
- Modes for text report, --emit-pom dependencyManagement XML snippet, and --json output
- --strict exits 1 on conflicts; regression script covers clean trees, prefixed output, noisy lines, and error codes

## Quick start
```bash
Run groovy mvn-convergence.groovy deps.txt, groovy mvn-convergence.groovy --emit-pom deps.txt, or add --json / --strict. Generate deps.txt with mvn dependency:tree -DoutputFile=deps.txt -DoutputType=text. Exit codes: 0 ok, 1 conflicts under --strict, 2 usage or input error.
```

## Project layout
- `CHANGELOG.md`
- `LICENSE`
- `README.md`
- `VERSION`
- `docs/DEVLOG.md`
- `mvn-convergence.groovy`
- `test/fixtures/clean.txt`
- `test/fixtures/deps.txt`
- `test/fixtures/empty.txt`
- `test/fixtures/noise.txt`
- `test/fixtures/prefixed.txt`
- `test/run-tests.sh`

## Versioning
This repository follows a versioned commit timeline: each commit in the history records a concrete milestone, starting from 0.1.0 up to v1.0.0. See `CHANGELOG.md` for the full release timeline.

## License
MIT © 2026 Alpha Insiders
