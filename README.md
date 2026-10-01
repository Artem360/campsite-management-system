# Campsite Management System

A Java coursework project for Data Structures and Algorithms 1. The application
will manage campsites, camping areas, plots, guests and bookings using custom
linked data structures and a JavaFX interface.

## Current progress

Step 1 provides the Maven configuration, a JavaFX startup window, a custom singly
linked list and 16 JUnit tests. The window demonstrates adding, viewing and
clearing list values. Step 2 adds domain records, field validation, custom
relationship lists and 18 domain tests. The GUI remains the Step 1 list demo;
the demo now scrolls. Validated model registration, shared plots across zones,
nightly EUR budgets, overlap checking, cancellation and automatic completion
and first-match automatic allocation within a selected zone are implemented.
Grouped pending report snapshots and guest lookup/history are also implemented.
Entity forms, report screens, smart search and persistence remain planned.
See [domain rules and API](docs/DOMAIN_MODEL.md).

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
| `src/main/java/com/booking/App.java` | JavaFX startup and list demo |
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
The suite now defines 79 tests (16 structures, 18 domain, 13 registration,
13 automatic allocation, 12 reporting and 7 automatic identifiers).
Historical CI results above apply to their stated commits, not this new change.
The previous user-confirmed desktop check predates the ScrollPane change.

For a new manual GUI check, run `mvn javafx:run`, resize the window smaller and
add enough demo items to overflow it. Confirm the vertical scrollbar reaches
all controls, wrapped items remain readable and Clear resets the demo.
This interface still demonstrates custom storage rather than booking forms.


## Automatic allocation (Step 4)

Call `CampsiteSystem.createBooking` with a registered guest, selected area, stay
and preferences. It chooses the first suitable free plot in the area's insertion
order, preserves preferences, quotes the plot's nightly EUR price, generates a
booking ID and registers all relationships. Invalid or unmatched requests leave
the system unchanged. See the [API example and rules](docs/DOMAIN_MODEL.md).
This is a model operation; the desktop window remains the scrolling list demo.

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
This feature is separate from the current JavaFX list demo; report screens
remain part of Step 6. Local Java 17 compilation and an executable reporting
smoke harness passed; the new full Maven/JUnit check runs in GitHub Actions.


## Automatic entity IDs (Step 3 completion)

`CampsiteSystem.createCampsite` and `createGuest` generate a numeric ID and
register the validated record. Each entity type has a separate system-local
sequence above its highest registered ID, including manually supplied IDs.
Failed creation consumes no ID; exhausted long IDs fail without overflow.
Explicit registration and caller-selected area/plot labels remain supported.
