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

## 2026-09-30 - Step 2 domain model

### Changes

- Added CampsiteSystem, Campsite, CampingArea, Plot, Guest, Booking,
  BookingPreferences and Facility, with PlotType and BookingStatus enums.
- Added constructor checks for required text, IDs, star rating, dimensions,
  capacity, dates, money and the static-dwelling electricity rule.
- Kept every group of records in CustomLinkedList and all models independent
  of JavaFX. Guest history and plot bookings can refer to the same booking.
- Kept preferences and the agreed nightly price immutable, with exact total
  price calculation using BigDecimal and an exclusive departure date.
- Authored 18 domain JUnit methods before creating the model implementation.
- Added a junior-friendly domain guide and updated scope and progress docs.

### Validation and limitations

The source diff passes git diff --check. The agent environment still has no
Maven or JDK compiler, so there was no local red/green JUnit run. GitHub Actions
will compile and execute the new tests after publication. Do not interpret the
previous 16-test result as a result for Step 2.

Model construction does not register entities, enforce ID uniqueness, check
availability or reserve a plot. These belong to Steps 3 and 4. Lists are mutable
for now; application code must eventually use services to preserve relationships.
The GUI continues to demonstrate the custom list only. No Step 2 GUI check is
claimed. Total-stay budget, explicit maximum guest capacity and the two broad
plot categories remain documented modelling assumptions.

### Step 2 CI result

GitHub Actions run `36709334839`, job `109867091582`, passed `mvn verify`
for model implementation commit `e64b963653010e59d27f135aa7dcbca82d452b25`.
The logs report 18 domain tests and 16 linked-list tests: 34 total, zero failures,
zero errors, zero skipped tests, and BUILD SUCCESS. This supersedes the pending
CI status in the Step 2 entry. The JavaFX view itself did not change.


## 2026-09-30 — Review fixes and validated registration

Problem: mutable relationship getters allowed one-sided booking registration;
plot ownership/ID scope and budgets were ambiguous; trim/isBlank disagreed on
control and Unicode padding; long demo content could overflow; current docs
still described entities and services as absent.

Changes and user decisions:
- One physical plot can join multiple areas of its campsite. Its ID is unique
  campsite-wide, case-insensitive, and the object owns one shared booking list.
- Central registration validates ownership/IDs/preferences/overlaps before
  adding one booking to the system, guest and plot. Read-only live views prevent
  callers from mutating those lists. Ownership also prevents cross-system reuse.
- Budgets are nightly EUR amounts, normalized to two cents with no silent rounding.
  Agreed quote drives budget checking and total calculation.
- Pitches have no supplied beds/bedrooms and explicit capacity. Dwellings require
  electricity, a bedroom and sleeping places sufficient for maximum capacity;
  a double bed counts as two places. No further category requirements were given.
- Unfinished bookings, including started stays, can be cancelled. Cancellation
  retains history and frees availability. Departure automatically yields COMPLETED.
- Required/optional text uses consistent Unicode/control edge normalization;
  required blank validation happens afterwards.
- JavaFX demo gains a fit-to-width ScrollPane. Documentation now distinguishes
  implemented rules from future allocation, reports, removal and persistence.
- Future removal must fail without changes if complete reassignment is impossible;
  this is a confirmed policy, not an implemented removal operation.

Validation: model/structures compile with Java 17's compiler module. A temporary
executable smoke harness passed shared plot/link, overlap, nightly total,
cancellation/completion, normalization, money, capacity and ownership checks.
This harness is not a Maven/JUnit run. Added 13
JUnit registration/rule tests and updated 18 existing domain tests; 16 list tests
remain, giving 47 test methods. Local Maven verification is blocked by absent
Maven/dependencies and restricted dependency download. CI verifies the published
commit; do not treat historical 34-test results as evidence for these changes.
The new scrolling behavior needs a desktop manual check, described in README.

Limitations: single-threaded in-memory model; IDs supplied by callers; no automatic
allocation, grouped reports, persistence, refund rules or booking forms. Explicit
date overloads are testing/reporting controls, not clock security. Reassignment
pricing and separate zone-membership removal remain future decisions.


## 2026-10-01 — Step 4: automatic plot assignment

Problem: booking registration required a caller-selected plot; users could not
request a stay in an area and let the model choose matching accommodation.

Implemented `createBooking` with a registered guest, selected area, dates and
original preferences, plus a deterministic reference-date overload. The model
traverses the area's custom plot list and selects the first matching free plot.
Type, capacity, electricity, floor area, bedrooms and nightly EUR budget are
mandatory. Price ranking and searching outside the selected area are not part
of this step. Shared physical plot histories enforce conflicts across zones.

Extracted matching/availability helpers so automatic and explicit registration
use the same rules. Automatic creation quotes the current plot price, preserves
preferences and delegates the final writes to central booking registration.
Generated booking IDs exceed every registered ID, including manual and cancelled
history. Exhausted IDs fail without overflow; failed requests consume no ID.
Campsite/guest identifiers remain caller-supplied.

Validation: added 13 JUnit tests before implementation for first-match order,
all filters, dwelling bedrooms, occupied/shared plots, adjacency, cancellation,
no-match/occupied failure without partial writes, selected-area scope, invalid
input, mixed manual/generated IDs, exhaustion and the current-date overload.
Total suite: 60 test methods. Java 17 compiler-module compilation and a temporary
executable allocation smoke harness passed; git diff --check passed. Maven and
dependencies are unavailable locally. GitHub Actions will run full mvn verify
on the candidate commit before it is promoted to main; no new JUnit success is
claimed here before that run.

Documentation: updated README, model API example, system design and plan.
Step 4 is complete in the model. Grouped reports are the next functional stage;
GUI forms, smart search, reassignment and persistence remain planned. The GUI
was not changed in this step and has not received a new manual desktop check.
