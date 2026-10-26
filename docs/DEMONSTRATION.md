# Final demonstration and submission checks (Step 10)

Use synthetic records only. The steps below exercise the implemented application,
not a claim that a lecturer has approved the brief or that a manual test passed.
The marking map uses the checklist recorded in DEVELOPMENT_PLAN.md; compare it
with your original assessment brief before submission.

## Quick prepared-data option

For a shorter rehearsal, use Data → session replacement confirmation → Load demo
data. DEMO_DATA.md lists the built-in fictional guests, accommodation and ready
booking histories. The manual empty-form walkthrough below is an alternative
that also demonstrates creation. Start from Reset if you want its exact IDs.

## Start and verify

From the project folder in PowerShell:

```powershell
java -version
mvn -version
mvn verify
mvn javafx:run
```

Java 17 or later and Maven must be available in the same terminal. Launch through
Maven so JavaFX dependencies are supplied. The desktop starts empty. Do not use
VS Code's plain Java launcher unless its JavaFX module path is configured.

Allow about 15 minutes for a demonstration after practising. Choose D as seven
days after the demonstration date; departure is D + 3 days. Both dates must be
entered as YYYY-MM-DD. The example party is two people, with EUR 20 nightly budget,
minimum 20 m² and no power/bedroom requirement.

## Synthetic setup

Create records through Campsites; numeric campsite and guest IDs are automatic.
Plot/area IDs are entered explicitly. Add campsite and plot facilities using their
separate buttons, checking which record is selected.

| Record | Values |
| --- | --- |
| Lake View | Example address/contact, 3 stars, campsite facility Pool |
| Lake areas | A and B |
| Lake P1 | Empty pitch, no electricity, bedrooms/sleeping places 0, 30 m², capacity 4, EUR 12.35, plot facility Water |
| Shared membership | Create P1 in A, then select B and link the existing P1 |
| Lake P2 | Create in B, same type/dimensions/capacity, EUR 15.00, plot facility Water |
| River Park | Example address/contact, 4 stars, campsite facility Pool, area R |
| River P3 | Empty pitch, no electricity, bedrooms/sleeping places 0, 30 m², capacity 4, EUR 10.00, no plot facilities |
| Sample Guest | DOB 2000-01-01, Example contact, optional synthetic notes |

Creating a plot and linking an existing plot are different operations. P1 is
one physical object under two zones; it does not provide two booking slots.

## 1. Allocate, inspect and cancel

1. In New booking select Sample Guest, Lake View and A; enter D through D + 3
   and the base preferences above. Submit. Booking #1 uses P1 at EUR 12.35 per
   night, three nights, total EUR 37.05.
2. Repeat the same request in A. It must fail because that area's only physical
   plot is occupied. No second booking is added and no ID is consumed.
3. In Reports expand campsite → area → plot → booking. P1 appears in A and B;
   the Lake/system summary still shows one booking, one registered guest,
   two party places across stays and EUR 37.05. Select the leaf for its details.
4. Inspect the guest's pending history, then cancel the selected unfinished
   booking. Reports return to zero pending bookings; cancelled history keeps #1.

## 2. Find the best plot across campsites

1. In Smart search use the same dates/preferences, minimum 3 stars and required
   campsite Pool. Leave required plot facilities empty; prefer plot Water.
2. Find best plot must preview Lake P1: both Lake plots score one preferred
   match, P1 is cheaper than P2; River P3 is cheaper but scores zero. Preview
   shows EUR 37.05 and creates no booking.
3. Require plot Water and search again; P1 still wins. Require a nonexistent
   plot facility and verify no match/no writes, then restore Water and search.
4. Book the reviewed result for Sample Guest. Booking #2 uses P1. Edit a search
   criterion and verify the old preview cannot be booked again without search.

## 3. Remove a shared physical plot safely

1. In Campsites select Lake View and P1 in either area. Review removal plan.
   Only unfinished #2 should move to P2; cancelled #1 stays archived on P1.
2. Before confirmation, verify P1 and the original assignment still exist.
3. Confirm. P1 disappears from both zones, P2 receives #2, and the agreed price
   stays EUR 12.35 despite P2's advertised EUR 15.00. Reports still show one
   pending booking and EUR 37.05. Guest history retains both entries.
4. Attempt to create another Lake plot named P1. Its archived ID is reserved.

For the failure case, use a fresh synthetic session: create one booked source
and no suitable replacement, review removal and verify all memberships and
bookings remain. Do not reset an unsaved demonstration session accidentally.

## 4. Save, reset, restart and restore

1. In Data choose `data/manual demo.cbs` and Save. A second save without overwrite
   permission must fail. Check overwrite permission and retry successfully.
2. Load/Reset without session-replacement confirmation must do nothing. Confirm
   Reset; the current session becomes empty, while the saved file remains.
3. Close and restart the desktop, then confirm Load of the saved file. Both
   campsites, the guest, P2/#2, retired P1/#1 history, original search criteria,
   IDs and EUR quotes return. No automatic load is promised.
4. In PowerShell create an invalid synthetic snapshot:

```powershell
Set-Content -Path '.\data\broken.cbs' -Value 'invalid test snapshot'
```

5. Confirm Load of `data/broken.cbs`. It must report failure and keep the restored
   session and report totals intact. Select the good file again for later saves.
6. Check Reports/Guests and cancel #2. Its history remains; its dates become free.

## Marking evidence map

| Recorded criterion | Code to explain | Demonstration/evidence |
| --- | --- | --- |
| Custom ADTs | structures/Node, CustomLinkedList, ListCursor, ListView | Relationships use custom lists; list unit tests |
| Create/add facilities | CampsiteSystem, CampsitePane | Two sites, areas, shared plots and distinct facility levels |
| Cancel booking | CampsiteSystem.cancelBooking, Guests/Reports | Cancel #1/#2 without deleting history |
| Structured pending view | BookingReports and report group classes | Hierarchy plus unique parent totals |
| Guest record | Guest, GuestPane | Create, ID lookup, status history and details |
| Interactive drill-down | ReportsPane, GuestPane, ReportItem | Select group/leaf; show exact details |
| Smart find | SmartSearchRequest/Result, CampsiteSystem, SmartSearchPane | Required filters, preference/price ordering, unreserved preview |
| Remove plot | PlotRemovalPlan, PlotReassignment, CampsiteSystem | Preview/confirm all-zone retirement and preserved quote |
| Reset | BookingSession, DataPane | Explicit confirmation; saved files remain |
| Save/load | SystemSnapshot, BookingSession, DataPane | Reload shared identities/archives; bad file cannot replace session |
| JavaFX | BookingWindow and six panes | Scrollable forms, selectors, validation and small-window checks |
| JUnit | src/test/java | Existing rule tests plus BookingLifecycleTest and full desktop journey |
| Quality/tooling | README, guides, Git history, Actions | English documentation, source-comment audit, CI and manual record |

## Explain the implementation

- Node keeps one value and a next reference. Linked-list append is O(1); get,
  contains and remove are O(n). Read-only views are live and cursors do not
  support mutation during traversal.
- Central registration validates first, then shares the same Booking reference
  between the system, guest history and physical plot. Repeated zone membership
  does not create another reservation or another ID.
- Dates are arrival-inclusive/departure-exclusive. Cancellation is explicit;
  COMPLETED is derived when the reference date reaches departure. Completion
  does not turn a stay into CANCELLED.
- BigDecimal stores exact EUR cents. Budget is nightly; report value is the full
  booked stay value, not collected payment or revenue.
- Reports copy booking scalar values at one reference date and deduplicate
  parent totals. Historical reports use the current active layout; guest history
  also includes retired plots.
- Search filters mandatory requirements before ranking preferred matches, then
  price, then encounter order. A preview reserves nothing and submission rechecks.
- Removal first-fit is sufficient because affected noncancelled source stays
  cannot overlap on one physical plot. Existing target reservations are checked;
  no write happens until the complete reviewed plan validates.
- Snapshot values reconstruct identity through custom linked pools. Load checks
  a temporary model and only then changes the session reference. Checksum is
  integrity detection, not encryption; overwrite requires filesystem atomic move.

## Manual sign-off still required

Record the tested commit, Windows version, JDK/Maven versions, date, and which
steps passed. Check actual native file chooser cancel/select, paths with spaces,
confirmed overwrite on the target filesystem, keyboard Tab/Shift+Tab/arrows,
window resizing/scrolling and restart/load. The CI desktop tests use real JavaFX
controls under Linux Xvfb; Windows snapshot tests cover file operations but do
not replace Windows desktop/keyboard testing. Earlier Step 6 manual confirmation
does not certify the later search/removal/persistence interface.
