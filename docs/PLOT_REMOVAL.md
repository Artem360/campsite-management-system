# Physical plot removal and reassignment (Step 8)

Removal retires one physical Plot from every area of its campsite. It is not a
single-area unlink operation. Retired objects remain in CampsiteSystem's custom
linked archive and retain their campsite identity, facilities and historical
bookings. Their IDs stay reserved within that campsite, case-insensitively.
A retired object cannot be linked, booked, searched or removed again.

## Policy

Every PENDING booking, including an ongoing stay, must move to an active plot
within the same campsite. Keep the same Booking instance/ID, guest, original
dates and party/preferences, search request, cancellation state and agreed
nightly EUR price. The replacement's advertised price must meet the original
nightly budget; the guest still pays the original agreed quote, even if the
replacement is advertised cheaper or dearer. Mandatory smart-search stars and
campsite/plot facilities also remain requirements; preferred facilities do not
become mandatory and replacement selection does not rerun search ranking.

Use the entire original date range for overlap checks, even for an ongoing
stay. Completed historical reservations on a candidate still protect their
dates. A cancelled reservation does not block. Adjacent stays can reuse the
same candidate. Existing bookings on other plots are never displaced.

Completed/cancelled source bookings remain on the archived source plot and in
central and guest history. Moved bookings leave the source plot list and enter
exactly one replacement plot list, even if either plot has several memberships.
No new booking/guest/campsite ID is generated, and no booking is cancelled.

## Planning algorithm and atomicity

`planPlotRemoval(plot)` (or its explicit-date overload) returns a read-only
PlotRemovalPlan containing its source, reference date and PlotReassignment
entries. It does not reserve candidates or mutate data. Candidate physical
plots are deduplicated across campsite areas, excluding the source, and checked
in area/plot encounter order. For each unfinished source booking, choose the
first suitable available candidate and check tentative moves for conflicts.

This first-fit algorithm is sufficient for the current domain: all unfinished
bookings originate on ONE physical plot, whose registration invariant forbids
any two noncancelled date intervals from overlapping. Therefore affected stays
are pairwise disjoint, so moving one cannot occupy another affected stay's
interval. There is no one-booking-per-replacement limit; nonoverlapping stays
can share it. Candidate eligibility is independent for each affected interval.
If future rules add quotas, multiple-source batch removals or overlapping source
records, revisit this argument and implement global assignment planning.

`removePlot(plan)` checks current ownership, source/target membership, the
complete set of currently unfinished source bookings, original requirements,
current candidate prices and existing/tentative overlaps before the first
write. A newly booked target, new/cancelled/completed source stay or removed
target makes an affected plan stale. Failure leaves memberships, assignments,
histories and archive unchanged. Confirmation uses the exact reviewed targets;
it never silently substitutes new ones. Direct `removePlot(plot)` builds and
applies a fresh plan in one operation. Explicit-date overloads support tests.
Expected validation failures are atomic in the single-threaded application;
there is no database transaction or multithreaded writer support.

## History and reports

Guest history resolves campsite from the retained plot owner, not current area
membership. Completed/cancelled history remains readable after the last source
membership is removed. Existing report snapshots keep copied scalar values;
refreshing reflects current assignments. Pending hierarchy reports describe the
CURRENT active campsite/area layout at a chosen status reference date, not an
archived historical layout. They exclude retired plots, even if a completed
archived stay would have been pending at an earlier reference date. Use guest
history for archived bookings. Step 9 save/load preserves this archive.

## Desktop and manual checks

In Campsites select the physical plot, then Review removal plan. Read the source,
ALL-area scope, booking IDs, target IDs, dates and retained nightly quotes. This
preview changes no data. Confirm removal and move bookings applies the reviewed
plan after current validation. Changing the selection or refreshing the tab
clears the plan. A failed confirmation also clears it for a fresh review.
Reports, guest history, booking and search selectors refresh on tab entry.
No confirmation is required in this chat to implement the already requested step;
the application review action protects against accidental user removal.

For a manual Windows check:
1. Create source P1 and replacement P2 in one campsite; link P1 to a second area.
2. Book P1 for future dates. Review removal and verify nothing changed yet.
3. Confirm: P1 disappears from both areas, P2 receives the same booking ID and
   agreed quote, and Reports/Guests show the new assignment once.
4. With a new source plot, arrange two future stays and block the only candidate
   for the second stay. Review must fail without moving the first booking.
5. Cancel the blocking stay, retry and confirm success. Check adjacent stays.
6. Keep a cancelled source stay, remove its empty plot and verify cancelled guest
   history still identifies its original plot/campsite. Reject ID reuse.
7. Change plot selection after review and confirm the removal button disables.

## Validation and remaining work

Fifteen model tests and three additional real JavaFX tests cover planning,
all-zone removal, identity/price preservation, no partial writes, shared plots,
adjacency, budget/capacity/size, same-site scope, archived history, retired ID
protection, ongoing/historical conflicts, stale plans, required search facilities
and GUI review/confirmation/refresh. The suite defines 129 tests. Local Java 17
compilation and whitespace checks run here; Maven/JavaFX execution runs in CI.
New removal UI manual Windows testing remains outstanding; no new manual
confirmation was supplied for Step 7. Step 9 now implements persistence/reset. Only
final integration/demo preparation remains planned.
