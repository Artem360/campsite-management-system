# Development log

## 2026-09-30 - Step 1 source preparation

### Changes

- Initialized a local Git repository on `main`.
- Added a Maven project targeting Java 17 with pinned JavaFX and JUnit dependencies.
- Wrote 16 JUnit test methods before writing the linked-list implementation.
- Added a package-private node, singly linked list and custom sequential cursor.
- Added an English JavaFX window demonstrating list insertion, display and clearing.
- Added GitHub Actions configuration for `mvn verify`.
- Documented the intended system, current limitations, algorithms and next steps.
- Added project rules requiring simple English code, maintained documentation
  and detailed English commit descriptions.

### Validation and limitations

The preparation environment has Java Runtime 17 but no `javac` or Maven.
Network attempts to obtain the required tools failed. No red/green JUnit run,
Java compilation, desktop GUI run or successful GitHub Actions run is claimed.
Tests were authored first, but executable test-driven verification is pending.

Source checks cover XML structure, English-only text, prohibited collection
imports, the number of test methods and whitespace. These checks cannot replace
a Maven build or GUI demonstration.

The connected GitHub integration identifies the account as `Artem360` but does
not expose repository creation. Remote creation and publication are pending
approval to use the browser as a fallback. Intended repository name:
`campsite-management-system`; proposed visibility: private.

### Next action

Create the remote repository, publish the prepared commit and inspect the build
workflow. Run `mvn verify` and `mvn javafx:run` on a desktop with the required tools.
Then implement the domain entities in Step 2.
