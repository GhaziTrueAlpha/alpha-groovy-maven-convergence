# Maven Convergence Advisor

> Maven builds quietly pick one version when a dependency appears multiple times in the tree, and the resulting runtime surprises are painful to trace by hand. This single-file Groovy tool parses mvn dependency:tree text output, detects every multi-version artifact, applies Maven nearest-wins ordering, and shows the path that pulled in each occurrence. It can print a ready-to-paste dependencyManagement snippet, emit JSON, or act as a strict CI gate.

**Stack:** Groovy

**Status:** v0.7.0 development checkpoint (2022-01-12)

## Recent checkpoints
- v0.2.0 (2021-03-18): Group dependencies by artifact and report multi-version conflicts
- v0.3.0 (2021-03-22): refine Apply nearest-wins ordering with first-declaration tie-break and sorted conflicts implementation...
- v0.4.0 (2021-07-09): Apply nearest-wins ordering with first-declaration tie-break and sorted conflicts
- v0.5.0 (2021-07-18): record Add --emit-pom dependencyManagement XML snippet output with escaping implementation notes in DEVLOG
- v0.6.0 (2022-01-03): Add --emit-pom dependencyManagement XML snippet output with escaping
- v0.7.0 (2022-01-12): summarize Add --strict CI gate, option validation, and exit code handling implementation notes in DEVLOG

## Next milestone
- v0.8.0: Add --strict CI gate, option validation, and exit code handling
