# Maven Convergence Advisor

> Maven builds quietly pick one version when a dependency appears multiple times in the tree, and the resulting runtime surprises are painful to trace by hand. This single-file Groovy tool parses mvn dependency:tree text output, detects every multi-version artifact, applies Maven nearest-wins ordering, and shows the path that pulled in each occurrence. It can print a ready-to-paste dependencyManagement snippet, emit JSON, or act as a strict CI gate.

**Stack:** Groovy

**Status:** v0.3.0 development checkpoint (2021-03-22)

## Recent checkpoints
- v0.1.0 (2019-12-15): Create Groovy dependency tree parser and coordinate counter
- v0.2.0 (2021-03-18): Group dependencies by artifact and report multi-version conflicts
- v0.3.0 (2021-03-22): refine Apply nearest-wins ordering with first-declaration tie-break and sorted conflicts implementation...

## Next milestone
- v0.4.0: Apply nearest-wins ordering with first-declaration tie-break and sorted conflicts
