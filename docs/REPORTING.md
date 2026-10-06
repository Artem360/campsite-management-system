# Booking reports and guest history (Step 5)

`com.booking.reporting.BookingReports` builds read-only report snapshots from a
registered CampsiteSystem. It does not register, cancel or alter bookings.
No report class depends on JavaFX; all storage uses custom linked lists/cursors.

## API

```java
BookingReports reports = new BookingReports(system);
LocalDate asOf = LocalDate.now();
PendingBookingsReport all = reports.pendingBookings(asOf);
PendingBookingsReport one = reports.pendingBookings(1, asOf); // Campsite ID.
Guest guest = reports.findGuest(1); // Registered guest ID.
GuestBookingHistory history = reports.guestHistory(1, asOf);
```

Import BookingReports, PendingBookingsReport and GuestBookingHistory from
`com.booking.reporting`; import Guest from `com.booking.model` and LocalDate
from `java.time`. The examples assume a system with registered IDs 1.
Default-date overloads use LocalDate.now() once when starting each report.
Use the same explicit date when comparing several reports.
Unknown/nonpositive IDs and null system/report date throw IllegalArgumentException.
Existing guests with no history return empty status groups, not an error.

## Pending hierarchy

| Level | Access | Content |
| --- | --- | --- |
| Report | getCampsites(), getAsOf(), getSummary() | All campsites or the one requested campsite |
| CampsiteBookingGroup | getCampsite(), getAreas(), getSummary() | Areas in registration order |
| AreaBookingGroup | getArea(), getPlots(), getSummary() | Physical plot memberships in registration order |
| PlotBookingGroup | getPlot(), getBookings(), getSummary() | Pending booking entries in registration order |

Empty campsites, areas and plots remain visible with zero totals. PENDING means
unfinished on the reference date, including already started stays. Departure
date is COMPLETED. Cancelled and completed bookings are excluded from pending
reports but remain available in guest history.

A physical plot assigned to several zones appears under each zone. These are
repeated views of the same bookings, not extra accommodation. Each group builds
its own summary from unique system-wide booking IDs. Do not sum child summaries
when zones overlap; use the supplied parent summary. Plot labels may repeat in
different campsites without merging records.

## Counts and EUR amounts

Every BookingSummary provides:
- bookingCount: unique booking IDs in that report/group.
- uniqueGuestCount: distinct registered guest IDs holding those bookings. This
  does not identify accompanying party members or all registered system guests.
- bookedGuestPlaces: sum of requested party sizes once per booking. Repeat visits
  count again; this is not simultaneous occupancy or unique people.
- totalStayValue: full agreed nightly price times nights, summed once per booking,
  as an exact two-decimal EUR BigDecimal. Includes the full unfinished stay,
  not only remaining nights. It is booked value, not payment or realised revenue.

Cancelled history has a separate stored stay value. It is not added to pending
or completed totals and does not represent a cancellation fee, refund or revenue.
No payment accounting is implemented. Empty summaries return EUR 0.00.

## Guest history and stable entries

`findGuest` returns the registered Guest object. `guestHistory` exposes that guest,
the reference date, and separate getPending(), getCompleted(), getCancelled()
lists with corresponding getPendingSummary(), getCompletedSummary() and
getCancelledSummary() methods. All three lists cover bookings across campsites.

Each BookingReportEntry copies booking ID, campsite ID, guest ID/name, plot ID,
arrival/departure, requested guest count, agreed nightly price, total stay value
and status. Later cancellation, automatic date completion or new registration
does not change an already built entry, membership or summary. Generate another
report to refresh. Domain objects attached to hierarchy groups identify the
original site/area/plot for future UI navigation; their list getters remain live,
so navigate the report's own children to inspect the snapshot.

Returned lists are ListViews without add/remove/clear. Builders retain no public
mutable lists. Snapshots are not database transactions; the system remains
single-threaded and must not change during generation.

## Traversal and future work

Hierarchy construction traverses campsite/area/plot memberships and plot history.
A shared plot can be visited more than once. Summary duplicate detection uses
custom linked ID lists, giving quadratic worst-case work in the number of viewed
entries. Guest history resolves campsite identity through registered memberships
for each booking. These simple loops suit the current coursework scale.
Step 8 removal preserves campsite identity on archived plots. Guest history reads
that retained owner after all area memberships disappear. Pending hierarchy
reports use the current active layout, not an archived historical layout; an
old reference date does not bring retired plots back. Existing snapshots retain
copied values; refresh shows current assignments. See PLOT_REMOVAL.md.

No sorting or report export is included. Step 6 JavaFX screens navigate the
hierarchy without recomputing business totals; see [Desktop UI](DESKTOP_UI.md).

## Validation

12 BookingReportsTest methods cover empty totals, shared-zone deduplication,
unique guests versus party places, repeated labels across campsites, status
filtering, cross-campsite guest history, full entry values, snapshot stability,
departure completion, empty groups, invalid inputs and current-date overloads.
The whole project now defines 79 JUnit tests, including seven tests completing
automatic campsite/guest identifier creation in Step 3. Model/structure/report compilation
and a separate executable smoke harness passed on Java 17. Maven and dependencies
remain unavailable locally; GitHub Actions performs full mvn verify on the
candidate commit before main is updated. This is not a claim that a new desktop
GUI check or JUnit run occurred locally.


## Persisted histories (Step 9)

Snapshots retain retired campsite identity, cancellation flags and all shared
booking relationships/order. Successful Load rebuilds report/history panes against
the new model. Reports derive statuses at their reference date; pending/completed
status is not frozen in the file. See PERSISTENCE.md.
