# Domain model and registration

The model has no JavaFX dependency. Constructors validate records; constructing
a booking alone does not reserve a plot. `CampsiteSystem` controls registration.

| Class | Role | Custom storage |
| --- | --- | --- |
| CampsiteSystem | Registration, preference/overlap checks, cancellation | Campsites, guests, all bookings |
| Campsite | Positive numeric ID, name, address, 0–5 stars, contact | Areas, facilities |
| CampingArea | Local string ID, optional description | Plot references |
| Plot | Physical accommodation, dimensions, capacity, EUR nightly price, optional photo | Facilities, booking history |
| Guest | Positive numeric ID, name, birth date, contact, optional notes | Booking history |
| Booking | Positive numeric ID, guest, physical plot, dates, original preferences, agreed EUR price | None |
| BookingPreferences | Type, guests, electricity, minimum area/bedrooms, maximum nightly EUR price | None |
| Facility | Required name | None |

## Ownership and identifiers

Campsites and guests belong to one system. Areas belong to one campsite.
A physical Plot object belongs to one campsite but may appear in several of its
areas. Each area may contain it only once. All zones share its booking list.
Distinct plot objects cannot reuse an ID anywhere within the same campsite;
different campsites may use the same label. Area IDs are unique per campsite.
String IDs compare case-insensitively after edge normalization: `P1` and `p1`
are the same ID. Numeric campsite, guest and booking IDs are unique per system.
Explicit registration still accepts caller-supplied IDs. Automatic booking
creation generates an ID greater than every registered booking ID, including
cancelled/completed history. CampsiteSystem.createCampsite and createGuest also generate IDs from their own
registered lists, then validate/register the new object. Explicit registration
remains available for supplied IDs.

Ownership fields and relationship mutation methods are package-private.
Getters return a live `ListView` with size, get, contains and cursor operations,
without add/remove/clear. Callers cannot bypass registration through list getters.
Facilities are independent values added with `addFacility`; duplicate facility
names are currently permitted. Relationships use custom linked nodes only.

## Registration API

```java
CampsiteSystem system = new CampsiteSystem();
Campsite campsite = new Campsite(1, "Lake View", "Sample address", 3, "Sample contact");
CampingArea quiet = new CampingArea("Q", "Quiet area");
CampingArea family = new CampingArea("F", "Family area");
Plot plot = new Plot("P1", PlotType.PITCH, false, 0, 0, 30, 4,
        new java.math.BigDecimal("20.00"), null);
system.registerCampsite(campsite);
system.registerArea(campsite, quiet);
system.registerArea(campsite, family);
system.registerPlot(campsite, quiet, plot);
system.registerPlot(campsite, family, plot); // Same physical plot, not a copy.
```

Register a guest with `registerGuest`, then submit one Booking to
`registerBooking`. That operation validates membership, ID, unfinished status,
all mandatory preferences and date availability before adding the same object
to the system registry, guest history and physical plot's bookings. An ordinary
validation failure changes none of these lists. Operations assume a single
thread; they are not database transactions or concurrent APIs.

## Automatic assignment

`createBooking(guest, area, arrival, departure, preferences)` searches only the
registered selected area. It uses the same matching/availability helpers as
explicit registration, traversing plots with a custom cursor in insertion order.
It selects the first plot satisfying type, capacity, power, minimum area/bedrooms,
nightly EUR budget and availability. It does not optimize price or search another
area when there is no match.

```java
Guest guest = new Guest(1, "Sample Guest", java.time.LocalDate.of(2000, 1, 1),
        "Sample contact", "");
system.registerGuest(guest);
BookingPreferences request = new BookingPreferences(PlotType.PITCH, 2, false,
        20, 0, new java.math.BigDecimal("20.00"));
java.time.LocalDate arrival = java.time.LocalDate.now().plusDays(1);
Booking booking = system.createBooking(guest, quiet, arrival, arrival.plusDays(3), request);
```

The selected plot's advertised nightly price becomes the agreed quote. The
original preferences object is preserved. Creation generates a booking ID and
uses `registerBooking` to update the same three shared references. Invalid input,
no match or exhausted numeric IDs throws IllegalArgumentException without writes.
Failed creation consumes no ID. Generating an ID scans the central registry;
Long.MAX_VALUE is rejected instead of wrapping. No separate counter is persisted.
An overload accepts the reference date, matching the existing status conventions.

Search costs O(P + H + B), where P is visited plots, H is their traversed booking
histories and B is the system booking count scanned for IDs/registration. Storage
uses custom linked structures. The model is single-threaded.

## Field rules

- Required text is normalized before checking for an empty result. Edge ASCII
  control/space characters, Unicode whitespace and Unicode space characters
  including NBSP are removed. Internal whitespace remains unchanged.
- Optional text defaults to empty for null. Contact/photo formats are not checked.
- Birth dates must be present and not later than the machine's current date.
- Area is finite and positive; guest capacity and requested guest count are positive.
- `PITCH` has no supplied bedrooms or beds; its guest capacity is explicitly set.
- `STATIC_DWELLING` requires electricity, at least one bedroom and one sleeping
  place, and maximumGuests <= beds. Here `beds` counts sleeping places: a double
  bed counts as two. Capacity is not inferred from floor area.
- Only PITCH and STATIC_DWELLING are currently required accommodation categories.
- EUR amounts are nonnegative BigDecimals normalized to two decimal places.
  Extra nonzero fractional cents are rejected rather than silently rounded;
  trailing zeros are accepted. Zero prices are allowed.
- Requested minimum area/bedrooms may be zero (no minimum).
- Departure must follow arrival; references and dates are required.

## Dates, money and status

Arrival is inclusive and departure exclusive. Overlap means
`newArrival < existingDeparture && existingArrival < newDeparture`.
Adjacent stays are allowed. Cancelled records do not block availability.
Completed historical records remain stored and still protect their original dates.
New registration must have departure after the reference date; an already
started but unfinished stay may be registered.

The budget is **per night**, compared against the booking's agreed nightly EUR
price. It is not compared against the total and need not equal a plot's current
advertised price: the caller supplies the agreed quote. Three nights at EUR
12.35 cost EUR 37.05; `getTotalPrice` preserves that agreed quote.

`getStatus()` uses LocalDate.now(). An uncancelled stay is PENDING before
its departure and COMPLETED on or after departure, including ongoing stays.
No scheduler or destructive history update is needed. `cancelBooking` accepts
registered unfinished bookings, including started stays; completed or already
cancelled bookings are rejected. Cancellation retains the same record in all
three lists and returns CANCELLED even after departure. No refund calculation
or cancellation fee is implemented.

Explicit LocalDate overloads support deterministic tests and reporting; pass a
consistent reference date for one operation/report. They are not authorization
or clock security mechanisms. The default date follows the JVM's local zone.

## Tests and remaining scope

18 original domain tests, 13 registration/rule tests, 13 automatic assignment
tests and 16 linked-list tests
cover constructors, shared links, failed registration without partial writes,
identifiers/ownership, preference rejection, overlaps/adjacency, nightly budgets,
cancellation/completion, normalization, EUR precision and sleeping capacity.

Automatic area allocation and cross-campsite smart search are implemented.
Step 8 adds plot removal/reassignment; Step 9 adds explicit save/load and confirmed reset.
Step 6 supplies desktop
forms through the ui package without moving business rules into event handlers.


## Reporting (Step 5)

BookingReports provides grouped pending report snapshots and guest lookup/history
across campsites. Shared plot entries appear in each zone, while supplied parent
summaries deduplicate booking IDs. Status and scalar entry values are copied at
one report date. See [Reporting](REPORTING.md) for APIs, counts, EUR value meaning
and remaining desktop integration work. Reports add 12 tests to the existing 60.


## Automatic campsite and guest creation (Step 3 completion)

```java
Campsite campsite = system.createCampsite("Lake View", "Sample address", 3, "Sample contact");
Guest guest = system.createGuest("Sample Guest", java.time.LocalDate.of(2000, 1, 1),
        "Sample contact", "");
```

Each entity type has its own system-local ID sequence, starting at 1 and choosing
one more than the largest currently registered ID. Imported/manually supplied
IDs are included, regardless of registration order. There are no counters to
synchronise. Validation failure leaves lists unchanged and consumes no ID.
Long.MAX_VALUE exhaustion fails rather than wrapping. String area/plot IDs
remain caller-selected labels subject to their existing uniqueness rules.
Creation and duplicate checks use sequential custom cursors; no standard maps
or collections store records. Seven additional tests cover automatic IDs.


## Smart search API (Step 7)

CampsiteSystem.findBestPlot(SmartSearchRequest) searches across registered sites
without writes. CampsiteSystem.createBooking(Guest, SmartSearchResult) rechecks
and reserves exactly the reviewed plot. Explicit-date overloads support tests.
Booking.getSearchRequest() retains immutable original star/facility/date criteria
for search-created bookings; it returns null for existing area-only bookings.
See [smart search](SMART_SEARCH.md) for ranking, normalization and guarantees.


## Plot removal (Step 8)

CampsiteSystem.planPlotRemoval(Plot) previews all pending moves within the same
site. removePlot(PlotRemovalPlan) revalidates and applies exactly those moves;
removePlot(Plot) plans and applies directly. All have explicit-date overloads.
Booking.getPlot() may change only through this operation. Completed/cancelled
bookings retain their archived plot; Plot.getCampsite() remains available after
retirement. Plot.isRetired() and CampsiteSystem.getRetiredPlots() expose read-only
archive state. Retired objects and IDs cannot be reused. See PLOT_REMOVAL.md.


## Snapshot/session API (Step 9)

SystemSnapshot.save(system, path, allowOverwrite) and load(path) preserve shared
record identity through validated value records/custom linked pools. BookingSession
loads into a temporary model before swapping its current reference and resets
only when confirmed. Historical restore helpers are package-private; public
registration retains its existing rules. Snapshot ownership/conflicts/required
criteria are checked before accepting the file. See PERSISTENCE.md for the format,
limits, save guarantees and original order/ID behavior.


## Fictional demonstration factory

DemoData.create() returns a fully registered fresh model; create(referenceDate)
supports deterministic tests. Numeric creation uses existing automatic IDs;
historical sample stays register at their original date, then completion derives
normally at the reference date. No normal business validation is bypassed.
BookingSession.loadDemo(confirmed) replaces only after complete construction.
See DEMO_DATA.md for the synthetic dataset and expected reports.
