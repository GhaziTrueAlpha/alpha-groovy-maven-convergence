# Maven Convergence Advisor

> Maven builds quietly pick one version when a dependency appears multiple times in the tree, and the resulting runtime surprises are painful to trace by hand. This single-file Groovy tool parses mvn dependency:tree text output, detects every multi-version artifact, applies Maven nearest-wins ordering, and shows the path that pulled in each occurrence. It can print a ready-to-paste dependencyManagement snippet, emit JSON, or act as a strict CI gate.

**Stack:** Groovy

**Status:** v0.15.0 development checkpoint (2026-09-23)

## Recent checkpoints
- v0.10.0 (2024-03-30): review Add baseline convergence regression script for text, pom, and exit codes implementation notes in DEVLOG
- v0.11.0 (2024-12-18): Add baseline convergence regression script for text, pom, and exit codes
- v0.12.0 (2026-06-05): Add --json report mode with manual JSON string escaping
- v0.13.0 (2026-06-08): summarize Strip [INFO] prefixes and annotation suffixes, reject empty dependency trees implementation...
- v0.14.0 (2026-09-16): Strip [INFO] prefixes and annotation suffixes, reject empty dependency trees
- v0.15.0 (2026-09-23): capture Add prefixed, noisy, and empty tree fixtures with expanded regression tests implementation notes...

## Next milestone
- v0.16.0: Add prefixed, noisy, and empty tree fixtures with expanded regression tests
