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


## 2026-10-01 — Step 5: grouped reports and guest history

Problem: the model could allocate and cancel stays but had no grouped reporting
API or guest lookup/history snapshot. Multiple zone memberships could inflate
booking counts and monetary totals if child totals were simply added.

Changes:
- Added BookingReports with system-wide or single-campsite pending hierarchy,
  guest lookup by positive ID and cross-campsite history separated by status.
- Added read-only campsite/area/plot groups, stable booking entry values and
  summaries. Capture one reference date per report; default overloads use today.
- Preserve empty groups and insertion order. Repeat a shared plot under each
  zone but deduplicate each parent's bookings and registered guests by numeric
  IDs using custom linked lists. Distinct campsites may reuse plot labels.
- Label requested party places separately from unique registered guest counts.
  EUR totals represent full stored stay values; cancelled values are separate,
  not recognised revenue, fees, refunds or payments.
- Copy entry values/status so later cancellation or registration does not change
  an existing report. Report generation never mutates model relationships.
- Document APIs and snapshot/summary semantics in REPORTING.md and update the
  README, documentation index, domain model, system design and plan.

Validation: wrote 12 JUnit tests before implementation; the suite now has 72
methods. Java 17 compiler-module compilation and a temporary executable smoke
harness passed shared-zone deduplication, exact totals, status filtering,
snapshot stability, completion and invalid-ID/date checks. git diff --check
passed. Local Maven/dependencies are unavailable; candidate GitHub Actions
will run mvn verify before promotion to main. No new local JUnit or GUI success
is claimed before execution evidence.

Limitations: single-threaded in-memory snapshots; quadratic worst-case summary
ID lookups suit current coursework scale. History campsite lookup uses current
plot memberships; future removal must preserve historical site identity.
No report screens/export/sorting, smart search, reassignment or persistence yet.
Step 5's model/reporting scope is complete; Step 6 adds desktop forms/navigation.
Campsite and guest ID generation remains the small unfinished Step 3 task.


## 2026-10-01 — Step 3 completion: automatic campsite and guest IDs

Following the user's instruction to finish Step 3 alongside reporting, added
createCampsite and createGuest as one-operation construction/registration APIs.
Each scans its registered custom list for the largest numeric ID, generates the
next ID, validates the constructor fields and uses the existing registration
checks. Manual IDs are supported without counter synchronisation or collisions.
Sequences are independent per entity type and system. Invalid creation changes
nothing and consumes no ID; Long.MAX_VALUE exhaustion throws without overflow.
The existing booking ID generator shares the same overflow guard. Area/plot
string labels are still supplied by callers and validated in their proper scope.

Seven JUnit methods were written before implementation, covering sequential
creation/registration, manual out-of-order IDs, failed construction, exhaustion,
independent sequences and manual reuse rejection. Total suite: 79 test methods.
Java 17 model/structure/report compilation, the reporting smoke harness and a
separate identifier smoke harness passed. Full Maven/JUnit verification remains
assigned to GitHub Actions before this combined candidate reaches main.

Updated current documentation/plan to mark Step 3 complete in the model.
Earlier log entries describe their historical scope; this entry supersedes the
prior statement that campsite/guest ID generation remained unfinished. Steps 3
and 5 are complete; five planned stages (6–10) remain. Desktop forms are next.


Pre-publication CI found one invalid reporting-test fixture: its historical stay
and ongoing stay overlapped on the same plot. The production registration rule
correctly rejected it. Adjusted the historical departure to the ongoing arrival
so the fixture uses adjacent valid stays, then re-ran the full suite. This fixture
correction changes no production overlap policy.


## 2026-10-01 — Step 6: desktop forms and navigation

Replaced the startup list demonstration with four scrollable JavaFX tabs sharing
one CampsiteSystem. Campsites supports creation of campsites/areas/plots, linking
an existing physical plot to another zone and adding campsite/plot facilities.
Guests supports automatic-ID creation, lookup, profile, status history and
cancellation. New booking submits original preferences to model allocation and
displays plot/ID/nightly EUR price/nights/full value. Reports provides all/one-site
filters, a reference date, campsite/area/plot/booking drill-down, unique summaries
and cancellation with refresh. Cancellation always uses the actual current date.

Kept business validation/relationships in model/reporting. JavaFX combo/tree lists
hold presentation references only. Text fields retain drafts on errors/navigation;
selectors refresh dependents and preserve valid choices. Labeled controls,
wrapped details and per-tab scrolling support smaller windows. Inline results
appear near action buttons. Dates read their current editor text in ISO format,
not stale committed values; parsers give clear integer/finite/decimal/date errors.
Invalid report drafts are checked before cancellation changes a record.

Wrote five parser tests and ten real-control integration tests before/during
implementation. Total suite: 94 test methods. Local parser compilation passed
through the Java 17 compiler module; Maven/JavaFX dependencies and desktop are
unavailable locally. CI runs full Maven verify under Xvfb with software rendering
and uploads test reports plus a synthetic-data UI image for review. No JUnit/UI
success is claimed until execution evidence is available.

Updated README, desktop guide/manual checklist, design, model, report guide,
documentation index and plan. A new manual Windows/keyboard usability check is
still required; prior list-demo checks do not validate this replacement UI.
There is no persistence, smart search, editing or plot removal in this step.
Session-only storage is disclosed in the window. Four planned steps (7–10) remain.


## 2026-10-01 — Step 6 manual confirmation and Step 7 smart search

The user reported manual GUI testing successful for Step 6 commit 9995525.
This is user-reported Windows validation, not an agent-observed keyboard test,
and does not validate the subsequent Smart search tab.

Implemented immutable copied/deduplicated SmartSearchRequest facility lists,
read-only cross-site search and SmartSearchResult quotes with explanations.
Required filters include existing booking preferences, dates, minimum stars and
separate campsite/plot facilities. Ranking uses unique preferred matches, then
lower stay price, then first encountered. Shared physical plots are visited once.
Booking from a preview revalidates ownership, membership, dates, requirements,
quote and availability, reserves the reviewed plot only, and preserves original
search criteria. Failed/stale requests do not write relationships or consume IDs.

Added the fifth scrollable desktop tab with criteria, semicolon facility fields,
explained preview and separate Book this plot action. Criteria edits and tab
refresh invalidate previews; model submission checks concurrent availability.
Wrote fourteen model tests before the new rules and three real-control tests.
Total suite: 111 tests. Local Java 17 model/structure/report compilation and
whitespace checks passed; Maven/JavaFX dependencies are unavailable locally.
Full Maven verify and synthetic screenshots run in GitHub Actions before main
promotion; no local JUnit/UI success is claimed. Updated all current guides,
plan, design, API documentation and manual search checklist. New Step 7 Windows
manual testing remains outstanding. Three planned stages (8–10) remain.


### Executed Step 7 validation

GitHub Actions [run 36849952897](https://github.com/Artem360/campsite-management-system/actions/runs/36849952897)
verified source candidate 792b362 with BUILD SUCCESS: 111 tests, zero failures,
errors or skips, including 14 smart-search model and 13 real JavaFX tests.
The agent inspected the generated smart-search image: the tab labels, criteria,
wrapped guidance and vertical scrolling rendered correctly. The artifact is
11154654353, digest sha256:cc5641593c4f1422f4e5120a0cbeeb781cb468f2b7a792096cf38cac01813905.
The subsequent documentation-only update records this evidence and corrects
current design wording; production/test sources are unchanged from that run.


## 2026-10-06 — Step 8: safe physical plot removal and reassignment

Added a read-only complete removal plan and confirmation API. Deduplicated
same-campsite replacements meet original base requirements, nightly budget,
mandatory search stars/facilities and full-date availability. First-fit is
sufficient because unfinished source stays on one physical plot are pairwise
nonoverlapping under existing registration; tentative overlaps are still
checked defensively. Existing other-plot reservations are never displaced.
All expected stale/invalid plan checks precede mutation; no partial writes.

Keep the same Booking instances, IDs, guest/date/preferences/search request and
agreed EUR quotes. This adopts the existing proposed quote-preservation policy
within the user's authorized next step. Remove every source membership, retain
completed/cancelled source bookings in a custom linked retired archive and reserve
retired IDs to avoid history ambiguity. Guest history now resolves the retained
plot campsite instead of searching active memberships. Pending reports describe
current active layout; they do not reconstruct retired historical layouts.

Campsites now previews booking/target/date/quote moves and explicitly confirms
the reviewed plan; selection changes/tab refresh and failed confirmation clear
it. Wrote fifteen model tests before implementation and three JavaFX tests for
review/confirmation, impossible plans, invalidation and stale-plan no-write
failures. Suite defines 129 tests. Local Java 17 compilation and diff checks pass;
Maven/JavaFX dependencies are unavailable here. Full Maven verify runs in GitHub
Actions before main promotion; execution results are recorded when available.
Updated design/model/report/desktop/search guides, plan, README and added removal
API/policy/manual guide. No user manual confirmation of Step 7 or Step 8 is
claimed. Persistence/reset and final integration are the two remaining stages.

Initial CI run 37454181750 passed 129 tests with zero failures, errors or skips
for source candidate 7c0f293. Added an explicit removal review screenshot, a
stronger guest-history assignment assertion and retired search-preview checks
after that run; the revised source requires a fresh full CI check before main.

### Executed Step 8 validation

GitHub Actions [run 37454402554](https://github.com/Artem360/campsite-management-system/actions/runs/37454402554)
verified revised source candidate 9529e59: BUILD SUCCESS, 129 tests, zero failures,
errors or skips, including 15 removal model and 16 real JavaFX workflow tests.
The agent inspected plot-removal-smoke.png from artifact 11408691555: source and
replacement IDs, dates, retained EUR quote, all-area scope and confirmation
button were readable, with correct wrapping and vertical scrolling. Artifact
digest: sha256:5e9e2929844d8467f4ca803bcda35ab938f197d93f05197226c4747e827b0163.
Only documentation was changed afterward to record this evidence; production
and test sources remain identical to this successful run. New removal Windows
manual testing remains outstanding.


## 2026-10-06 — Step 9: local snapshots, validated load and confirmed reset

Implemented versioned binary value records with SHA-256 integrity checking,
bounded counts/file size and custom linked identity pools. Preserve ordered
site/area memberships, facilities, guest fields, central/guest/plot booking
relationships/order, retired history, cancellation flags, original search
criteria, agreed quotes and IDs. Pending/completed status remains date-derived.
Package-private restoration accepts history while sharing registration checks;
public registration still rejects ended/cancelled/retired bookings.

Save writes and forces a sibling temporary file, validates it via full load, then
publishes. New files refuse overwrite; explicit replacement requires atomic move
support. Expected failures retain the old file and clean temporary output. Load
builds an isolated system and only then replaces BookingSession's current model.
Confirmed reset starts an empty system and leaves save files intact.

Added Data tab with path input/native choosers, independent overwrite/session
replacement confirmations, inline errors and no-autosave guidance. Successful
load/reset rebuilds every pane against the new model, clearing drafts, selected
records and stale search/removal previews. Snapshot/temp patterns are Git-ignored.

Wrote initial snapshot/session tests before implementation, then added integrity
and graph-malformation coverage plus four JavaFX tests. Total: 148 test methods,
including fifteen snapshot/session tests and twenty real-control UI tests.
Local Java 17 model/structure/report compilation, whitespace checks and an
executable smoke check passed shared identity, exact quote, reset and reload.
Maven/JavaFX dependencies are unavailable locally; full verify and synthetic
Data-tab rendering run in GitHub Actions before main promotion. Execution results
will be recorded from that run. Updated all current guides and added PERSISTENCE.md.
No automatic save/load, cloud sync, merge, encryption or backup history is claimed.
New Steps 7–9 manual Windows checks remain outstanding. Only final integration,
documentation review and demo preparation (Step 10) remains planned.

### Executed Step 9 validation

GitHub Actions [run 37457418682](https://github.com/Artem360/campsite-management-system/actions/runs/37457418682)
verified source candidate d9ee026: BUILD SUCCESS, 148 tests, zero failures,
errors or skips, including 15 snapshot/session and 20 real JavaFX tests. The
agent inspected data-smoke.png: path controls, both confirmation choices,
save/load/reset actions, wrapped guidance and successful reset state were readable.
Artifact 11409915832 also contains the earlier workflow images and JUnit reports;
digest sha256:a570100c09613beab680367fdf9995c790639aedbaddd1c411ffaa8178f32180.
Only documentation changed afterward to record execution evidence; production
and test sources remain identical to that successful run. New manual Windows
checks, including native file choosers/filesystem overwrite, remain outstanding.


## 2026-10-15 — source-comment audit and Step 10 integration/demo preparation

Before Step 10, reviewed published baseline 342bd1a: all 51 Java files/63 comment
blocks, Maven/CI configuration and current documentation. Recovered source bytes
matched all 68 published Git blob hashes. Found no nonsensical/off-topic Java
comment instructions or raw invisible format/control characters. Corrected one
stale BookingStatus comment and removed redundant App.main explanation. Removed
obsolete non-domain brief/chat wording from current docs. The original CA file
was not in the repository, so no claim is made about its exact contents/source.
SOURCE_REVIEW.md records scope, findings and every baseline Java file.

Added two model lifecycle scenarios combining search, shared report totals,
retirement/archive/quote preservation, save/reset/load, cancellation/rebooking,
original facility constraints after reload, and unchanged snapshots on failed
removal. Added one real-control journey creating records through forms and
continuing through all these workflows; it generates a lifecycle review image.

Reproduced optional facility input rejecting an NBSP-only segment because
String.isBlank disagreed with domain padding rules. Added a parser regression
before implementing FormInput.facilityNames; search uses it to skip Unicode-empty
segments while retaining Facility validation. Local Java 17 compilation and an
executable regression probe passed. Added a Windows CI snapshot/lifecycle job
alongside the existing full Linux/Xvfb suite. Suite defines 152 tests; Windows
runs a 17-test subset. Full CI results will be recorded after execution.

Added DEMONSTRATION.md with synthetic values, exact expected results, commands,
marking map, implementation explanations and manual sign-off checklist. Updated
current guides and plan; final verification distinguishes engineering work from
outstanding native Windows desktop/keyboard/chooser checks for Steps 7–9. No
new user manual validation is inferred. Maven/JavaFX dependencies remain
unavailable locally; full verification and screenshots run in CI before main.


### Executed Step 10 verification

[Actions run 38756229317](https://github.com/Artem360/campsite-management-system/actions/runs/38756229317)
verified source candidate bced1e2. Linux Java 17 full mvn verify/Xvfb passed 152
unique tests, including 21 real JavaFX and two combined lifecycle methods.
Windows Java 17 snapshot/lifecycle mvn verify passed the 17-method subset.
Both jobs reported BUILD SUCCESS with zero failures/errors/skips.

Downloaded desktop artifact 11983163086 and matched ZIP SHA-256
0b23a11f24ad36566adeadecf6227d25eacdb744cf007cfcb8874ef296f2709f.
Inspected lifecycle-smoke.png: P2 retains the restored booking in B, A is empty,
unique pending totals remain one booking/EUR 37.05, selected hierarchy renders
correctly and the scrollable page continues to details/actions. Windows artifact
11983268019 has SHA-256 a86bdfac24fae68f44bd368917932afe2c01ff8ca6c99eb8d6a94ced7f65fb75.
All current relative Markdown links resolved; final source review found 52 Java
files/62 comment blocks and no raw invisible format/control characters. Maven
and CI configuration also had no such characters. The final code contains no
off-topic source comments. Only docs changed after the successful candidate to
record evidence/current progress. Engineering/demo preparation is complete;
manual Windows keyboard/chooser/sync-folder and final rehearsal remain open.


## 2026-10-26 — ready fictional guests, accommodation and booking histories

The owner requested prepared clients/plot-room options for demonstrating the app.
Added DemoData factory through normal model creation/registration/search/booking/
cancellation/removal APIs and confirmed BookingSession.loadDemo. The isolated
model is assigned only after complete construction. Startup/Reset stay empty;
reloading demo replaces rather than merges and never edits saved files.

Dataset: six fictional guests (@example.invalid contacts), three sites/six areas,
eight active plots/dwellings with varied prices, power, capacity and facilities,
one shared physical P1 and one retired P0 retaining historical booking #6.
Six bookings cover two upcoming, one ongoing, two completed and one cancelled
stay. Booking #1 retains mandatory search criteria and has P2 as a valid removal
replacement. Pending unique totals: three bookings, three guests, eight party
places and EUR 365.05. Dates regenerate relative to loading day.

Data adds Load demo data using the existing session replacement confirmation;
all panes rebuild and current path is retained. Ordinary .cbs Save/Load persists
the set unchanged. Added complete dataset tables and short search/removal/save
scenarios in DEMO_DATA.md and linked it from current guides. Reviewed new source
comments for English/technical relevance following the prior source audit.

Wrote eight model tests before implementation and three real JavaFX tests for
confirmation, fresh reload, history/report rebind, persistence and usable search/
booking. Suite defines 163 tests; Windows runs the 25 snapshot/lifecycle/demo
subset. Local Java 17 compilation, git diff --check and an executable smoke test
passed model counts, EUR totals, archive snapshot round trip and P1→P2 move.
Maven/JavaFX dependencies are unavailable locally; full Linux/Windows CI and a
synthetic demo review image run before main promotion. No new manual user check
is inferred; its result will be recorded when supplied.


### Executed demo-data verification

[CI run 40336442395](https://github.com/Artem360/campsite-management-system/actions/runs/40336442395)
verified source candidate 42fd6d8. Linux full Maven verify/Xvfb passed 163 unique
tests (24 JavaFX); Windows snapshot/lifecycle/demo passed the 25-method subset.
Both jobs reported BUILD SUCCESS with zero failures/errors/skips. Downloaded
and inspected desktop artifact 12657351381; its ZIP SHA-256 matched
1264dc4b8e18a465354368d1577188dd268922b5d917e362a7e74baee9eb27bb.
Demo image shows powered P2 booking #7, four pending bookings/EUR 419.05 and P1
in both Lake zones with unique parent totals; labels/tree/scrolling render clearly.
Windows artifact 12656044153 digest is
sha256:dfbf9dd95ca1535cc89056c72559084c666f0ae1378f23e615063f45647b4b4b.
Current relative Markdown links resolve and new/modified source had no raw
invisible format/control characters. Only docs changed after this successful
source run to record evidence. Manual Windows testing of the new button remains
outstanding; no user confirmation is inferred.
