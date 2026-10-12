# Maven Convergence Advisor

> Maven builds quietly pick one version when a dependency appears multiple times in the tree, and the resulting runtime surprises are painful to trace by hand. This single-file Groovy tool parses mvn dependency:tree text output, detects every multi-version artifact, applies Maven nearest-wins ordering, and shows the path that pulled in each occurrence. It can print a ready-to-paste dependencyManagement snippet, emit JSON, or act as a strict CI gate.

**Stack:** Groovy

**Status:** v0.17.0 development checkpoint (2026-10-12)

## Recent checkpoints
- v0.12.0 (2026-06-05): Add --json report mode with manual JSON string escaping
- v0.13.0 (2026-06-08): summarize Strip [INFO] prefixes and annotation suffixes, reject empty dependency trees implementation...
- v0.14.0 (2026-09-16): Strip [INFO] prefixes and annotation suffixes, reject empty dependency trees
- v0.15.0 (2026-09-23): capture Add prefixed, noisy, and empty tree fixtures with expanded regression tests implementation notes...
- v0.16.0 (2026-10-05): Add prefixed, noisy, and empty tree fixtures with expanded regression tests
- v0.17.0 (2026-10-12): capture Track root-to-node ancestry trails for each conflicting dependency occurrence implementation notes...

## Next milestone
- v0.18.0: Track root-to-node ancestry trails for each conflicting dependency occurrence
