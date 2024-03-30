# Maven Convergence Advisor

> Maven builds quietly pick one version when a dependency appears multiple times in the tree, and the resulting runtime surprises are painful to trace by hand. This single-file Groovy tool parses mvn dependency:tree text output, detects every multi-version artifact, applies Maven nearest-wins ordering, and shows the path that pulled in each occurrence. It can print a ready-to-paste dependencyManagement snippet, emit JSON, or act as a strict CI gate.

**Stack:** Groovy

**Status:** v0.10.0 development checkpoint (2024-03-30)

## Recent checkpoints
- v0.5.0 (2021-07-18): record Add --emit-pom dependencyManagement XML snippet output with escaping implementation notes in DEVLOG
- v0.6.0 (2022-01-03): Add --emit-pom dependencyManagement XML snippet output with escaping
- v0.7.0 (2022-01-12): summarize Add --strict CI gate, option validation, and exit code handling implementation notes in DEVLOG
- v0.8.0 (2022-11-23): Add --strict CI gate, option validation, and exit code handling
- v0.9.0 (2024-03-27): Add realistic conflicting and clean dependency tree fixtures
- v0.10.0 (2024-03-30): review Add baseline convergence regression script for text, pom, and exit codes implementation notes in DEVLOG

## Next milestone
- v0.11.0: Add baseline convergence regression script for text, pom, and exit codes
