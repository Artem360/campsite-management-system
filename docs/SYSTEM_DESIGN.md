# System design

## Implemented scope

The application uses custom linked storage for multiple campsites, zones,
physical plots, guests and bookings. The JavaFX interface now provides Campsites, Guests, New booking, Reports, Smart search and Data
tabs with scrollable forms and tree drill-down. Automatic plot selection remains
a model operation. The initial linked-list demonstration has been replaced.

`CampsiteSystem` is the entry point for validated registration and cancellation.
Its single booking registration operation checks membership, unique ID,
preferences, EUR nightly budget and overlap before creating all three links:
system registry, guest history and physical plot booking list.
`createBooking` searches the selected area in insertion order and chooses the
first matching free physical plot, using its current nightly price and a generated
booking ID. It then delegates to the same registration operation. No-match and
invalid requests leave all relationships unchanged.
Model constructors alone never reserve accommodation. Read-only live ListViews
protect relationship lists. Business rules remain outside JavaFX handlers.
See [Domain model](DOMAIN_MODEL.md) for field rules and API examples.

## Confirmed decisions for this change

| Decision | Rule |
| --- | --- |
| Plot in multiple zones | One Plot object may belong to several areas of the same campsite |
| Physical plot identifier | Unique throughout its campsite, case-insensitive; shared memberships reuse the object |
| Budget | Maximum agreed price per night |
| Currency | EUR, exact whole cents, displayed/documented explicitly as EUR |
| Accommodation categories | PITCH and STATIC_DWELLING; no additional category requirements |
| Capacity | Explicit pitch limit; dwelling limit cannot exceed supplied sleeping places |
| Sleeping places | `beds` counts places, so a double bed counts as two; dwellings need a bedroom |
| Cancellation | Any registered unfinished stay, including one already started |
| Completion | Automatic derived COMPLETED status on departure date, without deleting history |
| Failed reassignment | Block physical plot removal if every affected unfinished booking cannot be moved |

The capacity rule is a reasonable project policy selected following the user's
instruction, not a claimed legal occupancy standard. Cancellation is distinct
from automatic completion; reaching departure does not mark a stay CANCELLED.

Dates are arrival-inclusive/departure-exclusive. Adjacent stays do not overlap.
Shared zones never provide extra availability: the physical plot has one list.
Cancelled and completed bookings remain in guest and plot history; cancellation
alone releases booked dates. Explicit registration accepts caller IDs with duplicate checks. Automatic
creation generates booking IDs above the highest registered ID, including history;
createCampsite and createGuest generate their own system-local numeric IDs
above each entity list's highest registered ID. Failed validation consumes no ID;
Long.MAX_VALUE exhaustion is rejected. Explicit registration is still available
for supplied IDs. Area and plot string labels remain caller-selected.

## Structure and constraints

- `structures`: Node, CustomLinkedList, ListCursor and read-only ListView.
- `model`: entities, validation, registration and cancellation (implemented).
- `reporting`: grouped report snapshots, summaries and guest history (implemented).
- Future search/reassignment services can use the model operations.
- `ui`: JavaFX forms, record selectors, tree drill-down and expected-input messages (implemented).
- `model.SystemSnapshot` and `BookingSession`: validated local persistence/session replacement (implemented).

No standard collections, maps, streams or regular arrays store application data.
BigDecimal and LocalDate are value types. JavaFX child lists only compose the
screen; the main argument array is the standard launcher signature.
Cursors support sequential traversal. Operations are single-threaded; do not
mutate a list during traversal. No framework or database is required.

## Implemented allocation, reporting and smart search

First-match allocation inspects a selected area and uses central registration.
It shares preference and overlap helpers with explicitly registered bookings.
A shared plot occupied through another zone is still unavailable; adjacent stays
are accepted and cancelled history does not block dates. Failure creates no
booking and consumes no identifier. The first suitable plot wins even if a later
plot is cheaper. Search stays within the selected area.

Smart search now filters campsite stars/facilities and plot requirements,
then ranks preferred facilities, price and traversal order using a documented
stable tie rule. Flexible dates remain a future design choice.

BookingReports groups pending bookings by campsite, zone and physical plot and
provides guest lookup/history by ID across campsites. Empty groups stay visible.
A shared physical plot appears under each zone, while each parent summary counts
booking IDs only once. Unique registered guest counts are distinct from requested
party places. Exact EUR totals represent full booked stay values, not revenue.
Cancelled values remain separate in history. Reports copy status and scalar
entry values at one consistent date; later mutation requires a fresh report.
See [Reporting](REPORTING.md) for APIs and snapshot/summary semantics.
Desktop drill-down screens use these snapshots and refresh them on tab entry
or an explicit Refresh request. See [Desktop UI](DESKTOP_UI.md).

## Implemented removal and persistence/reset

Physical removal plans every unfinished source booking within the same campsite,
then revalidates the reviewed plan before any writes. Keep original identity,
dates, requirements and agreed EUR quote; replacement advertised price must
meet the original nightly budget. Shared memberships are all removed. Retired
plots retain campsite identity and completed/cancelled history; their IDs remain
reserved. Single-area unlink is not provided. See PLOT_REMOVAL.md for the API,
first-fit proof under disjoint source intervals, stale-plan rules and report scope.

Step 9 SystemSnapshot preserves shared identity, ordered memberships, archives,
histories, cancellation state, original search criteria, quotes and IDs using
versioned value records/custom linked pools. Load validates an isolated model
before BookingSession replaces the live one; failures keep current data.
Save verifies a temporary sibling before publishing; confirmed overwrite requires
an atomic filesystem move. Reset requires application confirmation and replaces
the session with a new empty model, leaving files intact. All panes rebuild on
successful load/reset. No autosave/startup load. See PERSISTENCE.md for schema,
limits, checksum and platform guarantees.

## Implemented Step 7 smart search

SmartSearchRequest is immutable and copies its four facility lists into custom
linked storage. CampsiteSystem reuses its base plot/availability rules, filters
minimum stars and distinct required facility levels, deduplicates physical plot
visits, then ranks by preferred matches, price and stable insertion order.
SmartSearchResult is an unreserved quote with an explanation. Creating a booking
from it revalidates exactly that plot and preserves the original search request
on Booking for reassignment. The fifth JavaFX tab invalidates previews
on criteria edits/tab refresh and shows errors without partial writes.
See SMART_SEARCH.md for the implemented API and edge cases. Removal/reassignment is implemented in Step 8.
Persistence/reset is implemented in Step 9; Step 10 integration checks and demo preparation are documented in FINAL_VERIFICATION.md and DEMONSTRATION.md. User-reported Step 6 manual
GUI success was recorded on 2026-10-01; new Step 7 manual testing is outstanding.


## Step 10 integration review

Reviewed all existing Java comments and corrected stale status documentation;
see SOURCE_REVIEW.md. Cross-feature model and real-control journeys cover search,
shared reports, retirement, archive/quote preservation, save/reset/reload and
cancellation. Optional facility-field segmentation now uses the domain's Unicode
padding rules, including NBSP-only empty segments. CI also verifies snapshot
lifecycle/file replacement on Windows. No application record collection was
replaced by a standard Java collection. Final Windows manual desktop sign-off
remains separate from automated results.


## Prepared demonstration entities

DemoData builds a fresh CampsiteSystem through existing public registration,
allocation, cancellation and retirement rules: three sites/six areas, eight
active physical options (one shared), six fictional guests, six varied-status
bookings and one retired plot with history. Dates are relative to creation.
BookingSession.loadDemo requires confirmation and assigns only after preparation
succeeds. Data uses the same whole-view rebuild as load/reset, so old selectors,
drafts and search/removal previews cannot address the new session. Startup and
Reset remain empty; demo loading replaces rather than merges, and touches no
save files. Existing snapshots can persist it without a format change. All
records stay in custom linked structures. See DEMO_DATA.md for exact values.
