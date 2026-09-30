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

## 2026-09-30 - Repository publication and CI validation

### Changes

- Created the private `Artem360/campsite-management-system` repository with user authorization.
- Published the English README and complete Step 1 foundation on `main`.
- Used a detailed English subject and body for every published commit.
- Updated the README, linked-list guide and development plan with actual build results.

### Validation

GitHub Actions run `36697948636`, job `109830324701`, successfully executed
`mvn --batch-mode --no-transfer-progress verify` for implementation commit
`ab91a0f97984bab994be9e9fd1864c7c5f955c6e` using Java 17.
The logs report 16 tests, zero failures, zero errors, zero skipped tests and
`BUILD SUCCESS`. Source publication is complete. The earlier preparation entry
records the limitations at that time; this entry supersedes its publication
and CI status.

### Remaining work

The remote environment cannot write to the user's Windows drive. Clone the
published repository into the requested Windows folder, run `mvn verify`, and
manually check the JavaFX list demo using `mvn javafx:run`. Desktop behaviour
has not been verified by the agent. Domain entities remain the next development step.

## 2026-09-30 - User-confirmed desktop validation

The user reported that all required dependencies work and the graphical
interface has been tested on their Windows computer. This completes the
remaining Step 1 manual check. The agent did not observe the desktop session
and no specific operating-system build, screenshots or detailed test checklist
were supplied. Step 2 can now proceed: implement and test the domain model.
