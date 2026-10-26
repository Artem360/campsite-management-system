# Campsite Management System

A Java coursework project for Data Structures and Algorithms 1. The application
manages campsites, camping areas, plots, guests and bookings using custom
linked data structures and a JavaFX interface.

## Try the prepared demonstration

Run `mvn javafx:run`, open **Data**, tick the session replacement confirmation
and click **Load demo data**. You get 6 fictional guests, 3 campsites, 8 active
pitches/dwellings, archived history and 6 bookings with dates relative to today.
The initial pending report shows 3 bookings/EUR 365.05. Save the prepared session
as `.cbs` if needed. See the [dataset and quick scenarios](docs/DEMO_DATA.md).

## Current progress

Custom linked storage, domain registration, automatic numeric IDs and first-match
plot allocation are implemented. Booking rules cover nightly EUR budgets,
shared physical plots, conflicts, cancellation and automatic completion.
Grouped reports and guest history use unique totals and stable snapshots.
The JavaFX desktop has six tabs: Campsites, Guests, New booking, Reports,
Smart search and Data. Forms cover creation, facility/zone linking, cancellation
and tree drill-down. Smart search filters mandatory requirements, ranks preferred
facilities and exact EUR quotes, and rechecks a reviewed result before booking.
Reviewed removal/reassignment preserves history and agreed prices. Local save/load
and confirmed reset are implemented. Step 10 integration verification and demo
guides are prepared; final Windows manual sign-off remains outstanding.
See the [desktop guide](docs/DESKTOP_UI.md).

## Requirements

- JDK 17 or newer (not only a Java Runtime).
- Maven 3.9 or newer, available as `mvn` in your terminal.
- Internet access for the first Maven build to download dependencies.
- A desktop session for running JavaFX.

The project targets Java 17 and pins compatible dependency versions. Maven
downloads JavaFX automatically; a separate JavaFX SDK is not required.

## Run and test

Open a terminal in the project folder containing `pom.xml`:

```text
java -version
javac -version
mvn -version
mvn test
mvn javafx:run
```

Use `mvn verify` for the full build check. These commands also work in PowerShell.
If `JAVA_HOME` is required, point it to the JDK folder, not its `bin` subfolder.
Restart the terminal and VS Code after changing environment variables.

## Project folders

| Location | Purpose |
| --- | --- |
| `src/main/java/com/booking/App.java` | JavaFX entry point |
| `src/main/java/com/booking/ui/` | Desktop forms, selectors and report navigation |
| `src/test/java/com/booking/ui/` | Parsers and real JavaFX workflow tests |
| `src/main/java/com/booking/structures/` | Custom nodes, linked list, cursor and read-only view |
| `src/test/java/com/booking/structures/` | JUnit tests for the linked list |
| `src/main/java/com/booking/model/` | Domain records, registration and booking rules |
| `src/test/java/com/booking/model/` | Domain validation and relationship tests |
| `src/main/java/com/booking/reporting/` | Grouped reports, snapshots and guest history |
| `src/test/java/com/booking/reporting/` | Reporting, unique totals and snapshot tests |
| `docs/` | System design, development plan and progress history |
| `.github/workflows/` | GitHub Actions build and test configuration |

Start with [the documentation index](docs/README.md). All project code, comments,
documentation, commit descriptions and interface text must be in English.

## Coursework rules

Do not store application data in standard Java collections or regular arrays.
Use our linked list. JavaFX child lists are used only to compose the display.
The `String[] args` declaration is the standard Java entry point and is never
used to store system data. Confirm any interpretation of coursework restrictions
with the lecturer when needed.

The coursework is individual. Review and understand every submitted method and
be ready to explain the data structures and algorithms during the demonstration.

## Verification status

GitHub Actions successfully ran `mvn verify` on Java 17 for implementation commit
`ab91a0f97984bab994be9e9fd1864c7c5f955c6e` on 2026-09-30.
All 16 tests passed with zero failures, errors or skipped tests. Maven reported
`BUILD SUCCESS`. The user confirmed on 2026-09-30 that the application runs and the JavaFX
graphical interface was tested on their Windows computer. This is a user-reported
manual check, not an agent-observed desktop test.

Build evidence: [Build and test, run 1](https://github.com/Artem360/campsite-management-system/actions/runs/36697948636).

Step 2 also passed `mvn verify` on Java 17: 18 domain tests plus 16 linked-list
tests, 34 total with zero failures, errors or skipped tests, for implementation
commit `e64b963653010e59d27f135aa7dcbca82d452b25`.
[Step 2 build evidence](https://github.com/Artem360/campsite-management-system/actions/runs/36709334839).


## Current change validation

The model and custom structures compile locally through the Java 17 compiler
module. A separate executable assertion harness passed checks of shared plots,
consistent booking links, overlap rejection, nightly totals, cancellation,
completion, normalization, EUR precision and capacity. Maven and JavaFX/JUnit dependencies are unavailable in this execution
environment; GitHub Actions runs `mvn verify` for the published commit.
The suite now defines 163 tests: 79 earlier model/structure/report tests,
14 search tests, 15 removal tests, 15 snapshot/session tests, 2 lifecycle tests,
8 demo-data tests, 6 parser tests and 24 real JavaFX tests. Windows CI additionally
runs the 25 snapshot/lifecycle/demo tests as a platform-specific subset.
Historical CI results above apply to their stated commits, not this new change.
The previous user-confirmed desktop check predates the ScrollPane change.

For this new interface, follow the [desktop manual checklist](docs/DESKTOP_UI.md).
CI runs real JavaFX controls in a virtual display and produces a synthetic-data
review image. The user confirmed the Step 6 manual GUI test on 2026-10-01. The new Smart search tab still needs manual testing.

## Automatic allocation (Step 4)

Call `CampsiteSystem.createBooking` with a registered guest, selected area, stay
and preferences. It chooses the first suitable free plot in the area's insertion
order, preserves preferences, quotes the plot's nightly EUR price, generates a
booking ID and registers all relationships. Invalid or unmatched requests leave
the system unchanged. See the [API example and rules](docs/DOMAIN_MODEL.md).
The desktop New booking form invokes this operation.

Step 4 local validation: Java 17 model/structure compilation and a temporary
executable allocation smoke harness passed. Full Maven/JUnit verification runs
in GitHub Actions; local Maven/dependencies remain unavailable. The smoke harness
is separate from the JUnit suite and does not substitute for it.


## Reports and guest history (Step 5)

Use BookingReports for pending stays grouped by campsite/area/plot and guest
lookup/history by ID. Parent totals count shared bookings once. Counts distinguish
registered guests from party places; EUR totals mean full booked stay values.
Entries and statuses form a stable snapshot at one date. Read the
[reporting API and examples](docs/REPORTING.md) before composing totals.
The Step 6 Reports and Guests tabs now display these snapshots. Local Java 17 compilation and an executable reporting
smoke harness passed; the new full Maven/JUnit check runs in GitHub Actions.


## Automatic entity IDs (Step 3 completion)

`CampsiteSystem.createCampsite` and `createGuest` generate a numeric ID and
register the validated record. Each entity type has a separate system-local
sequence above its highest registered ID, including manually supplied IDs.
Failed creation consumes no ID; exhausted long IDs fail without overflow.
Explicit registration and caller-selected area/plot labels remain supported.


## Desktop workflow verification (Step 6)

GitHub Actions runs `mvn verify` through Xvfb with JavaFX software rendering,
including real-control tests for creation, sharing, facilities, invalid input,
allocation, tree details, cancellation, guest history and small-window rendering.
The desktop-test-results artifact includes a synthetic-data screenshot and JUnit
reports. Local Java 17 can compile non-JavaFX code; Maven/JavaFX dependencies
remain unavailable locally. See [desktop workflows](docs/DESKTOP_UI.md) for limits
and manual testing guidance. Use the Data tab to save/load explicitly; there is no automatic save.


## Smart search (Step 7)

The Smart search tab filters all campsites by dates, plot preferences, minimum
stars and separate required campsite/plot facilities. Preferred facility matches
rank first, lower stay price second, and insertion order breaks remaining ties.
Preview shows the explanation and EUR quote without reserving anything. Book
this plot checks availability again and retains the original immutable criteria.
Read [smart search rules and manual checks](docs/SMART_SEARCH.md). Step 8 also implements removal/reassignment. Step 9 implements persistence/reset; Step 10 integration verification and demonstration guides are now prepared.

Step 7 executed validation: [CI run 36849952897](https://github.com/Artem360/campsite-management-system/actions/runs/36849952897) passed full Maven verify with 111 tests, zero failures/errors/skips.
The generated search image was reviewed; new Windows manual testing remains outstanding.


## Safe physical plot removal (Step 8)

Review a plan in Campsites, then confirm to remove the selected plot from ALL
its areas. Every unfinished stay must have a suitable available replacement
within the same campsite. Failure changes no data. Booking IDs, requirements,
dates and agreed prices remain unchanged; archived history and retired IDs are
preserved. See [rules, API and manual checks](docs/PLOT_REMOVAL.md).

Step 8 executed validation: [CI run 37454402554](https://github.com/Artem360/campsite-management-system/actions/runs/37454402554) passed Maven verify with 129 tests, zero failures/errors/skips.
The removal review screenshot was inspected. New Windows manual testing remains outstanding.


## Local save/load and reset (Step 9)

Use Data to choose a `.cbs` path, save explicitly, or confirm Load/Reset of the
whole session. Loading validates a separate model before replacement; invalid
files keep current data. Saves preserve shared objects, all histories, archived
plots, original requirements, quotes and IDs. Existing-file replacement requires
explicit overwrite permission. Reset leaves saved files intact. The application
starts empty; load a snapshot after restart. Read [format, limits and manual checks](docs/PERSISTENCE.md).

Step 9 executed validation: [CI run 37457418682](https://github.com/Artem360/campsite-management-system/actions/runs/37457418682) passed full Maven verify with 148 tests, zero failures/errors/skips.
The Data-tab image was reviewed. Manual Windows save/load/reset checks remain outstanding.


## Final integration and demonstration (Step 10)

Reviewed every existing Java source/test file's comments; see the [source review](docs/SOURCE_REVIEW.md).
Corrected stale status wording and a Unicode-empty facility-input mismatch.
Cross-feature tests exercise search → shared reports → removal → save/reset/load
→ cancellation with exact quotes and intact archives. Windows CI checks snapshot
lifecycle/file replacement; Linux CI runs all JavaFX tests. Use the
[demonstration guide](docs/DEMONSTRATION.md) for synthetic records, expected totals
and the marking map. Read [final verification](docs/FINAL_VERIFICATION.md) for
actual execution evidence and outstanding Windows manual sign-off.


Step 10 executed evidence: [CI run 38756229317](https://github.com/Artem360/campsite-management-system/actions/runs/38756229317)
passed 152 tests in Linux (including 21 JavaFX) and the 17-test snapshot/lifecycle
subset in Windows, with zero failures/errors/skips. The restored-lifecycle image
was inspected. Engineering/demo preparation is complete; final Windows manual
sign-off remains outstanding. See [final verification](docs/FINAL_VERIFICATION.md).


Prepared-demo validation: [CI run 40336442395](https://github.com/Artem360/campsite-management-system/actions/runs/40336442395)
passed 163 Linux tests (24 JavaFX) and the 25-test Windows subset with zero
failures/errors/skips. Demo rendering was inspected; new manual button checks
remain outstanding. Follow [ready dataset instructions](docs/DEMO_DATA.md).
