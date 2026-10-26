# Desktop workflows (Step 6)

Run `mvn javafx:run` from the project directory. The application starts with an
empty CampsiteSystem; no sample records or private guest data are included.
Six tabs share the current session model. Changes remain in memory until an
explicit Save through Data. Startup is empty; Load restores a selected snapshot.
The window states that changes are not saved automatically.

## Campsites

Create a campsite with name, address, stars (0–5) and contact details. Its numeric
ID is generated automatically. Select it, then create an area with a string ID
and optional description. Select an area to create physical accommodation.

Plot creation accepts a campsite-wide ID, PITCH/STATIC_DWELLING type, electricity,
bedrooms, sleeping places, floor area, maximum guests, nightly EUR price and
optional photo URL. Photo URLs are displayed as text, without network fetching.
Changing to static dwelling supplies sensible bedroom/bed defaults and enforces
electricity in the form; the constructor remains the final validation authority.
Changing to a pitch sets beds/bedrooms to zero. Capacity is explicitly entered.

Use the existing-plot selector to add that same physical Plot to another area
of the selected campsite. The selector contains unique physical objects from
all its zones, while the selected-plot selector shows the selected area's members.
Duplicate membership or ID collisions are rejected by model registration.
Sharing adds neither accommodation capacity nor extra booking availability.

The facility field has separate buttons for the selected campsite or plot.
Selected record details show facilities, dimensions, capacity and prices. Facility
name duplicates remain permitted by the current model. Editing remains unimplemented. Step 8 adds reviewed physical plot removal and
reassignment; see PLOT_REMOVAL.md.

## Guests

Create a guest with name, date of birth, contact and optional notes; the numeric
ID is generated. Select a registered guest or enter an ID and load its history.
The profile identifies the displayed guest and reference date even if an invalid
lookup draft is later entered. Expand pending/completed/cancelled groups and
select an entry for dates, party size, campsite/plot and exact EUR values.

An unfinished selected booking can be cancelled from history. Cancelled records
remain visible, and their stored stay values are separate from booked/completed
values. Cancellation is checked against the actual current date. Invalid date
or mismatched lookup drafts must be resolved before cancellation changes data.

## New booking

Select a guest, campsite and area. Enter requested type, inclusive arrival,
exclusive departure, party size, power requirement, minimum area/bedrooms and
maximum EUR budget per night. The model selects the first suitable free plot in
the selected area's insertion order. The success message gives booking ID,
assigned plot, quoted nightly EUR price, nights and full stay value.

Unmatched requests, invalid fields and overlaps create no booking. Input remains
available to correct/retry. A successful booking intentionally keeps its form
values; submitting it again is a new request and may fail due to overlap.

## Reports

Choose all campsites or one campsite and a reference date, then Refresh report.
Expand campsite → area → plot → booking and select a node for its details.
Root/group summaries use the reporting service's unique totals; the interface
never adds overlapping zone totals. Shared plots and their entries appear in
each zone, explained beside the tree. Full stay value is not payment or revenue.

The result identifies its actual scope and snapshot date. Filter/date changes
are drafts until Refresh is pressed. Cancellation of the selected unfinished
booking uses today, retains history and refreshes the current report. A historical
PENDING entry that is completed today cannot be cancelled. Controls are disabled
when no eligible booking is selected, and the model checks again on submission.

## Interface and validation

Each tab scrolls independently. Visible labels are attached to their controls;
wrapped text and fit-to-width pages support smaller windows. Trees provide their
own scrolling and can be navigated by keyboard. The application has no business
record arrays/standard collections: combo/tree child lists are presentation-only
references; CampsiteSystem and reports retain the custom linked source of truth.

Switching tabs refreshes record selectors/reports and preserves valid selections.
Changing a campsite refreshes dependent zones/plots; invalid old selections are
replaced by the first available record. Draft text fields survive tab navigation
and validation errors. Error/success messages also appear near form action buttons.

Dates use an explicit YYYY-MM-DD format. Submission reads current DatePicker
editor text, rather than trusting a previously committed value. Numeric input
requires whole integer counts, finite dimensions and decimal-point EUR amounts.
Model constructors still enforce positive values, cents, capacities, membership,
uniqueness and dates. Expected input errors become messages; unexpected programming
errors are not silently caught as if they were user mistakes.

## Manual desktop checklist

1. Create Lake View, area A, pitch P1 (30 m², capacity 4, EUR 12.35).
2. Create area B and link existing P1. Check the details in both zones.
3. Add a campsite Pool and plot Water point; verify their separate detail lists.
4. Create a guest with a past birth date; note the generated ID.
5. Book three future nights with two guests and EUR 12.35 nightly budget. Check
   assigned P1 and EUR 37.05 total. Retry overlapping dates and verify rejection.
6. Open Reports. Verify the booking under both zones but one booking/EUR 37.05
   in the campsite/system summary. Test a single-campsite filter and Refresh.
7. Select the booking, inspect details and cancel. Check pending totals return
   to zero and the guest's cancelled history retains the original booking.
8. Test blank fields, invalid ISO dates, comma prices, zero capacity, duplicate
   IDs and static dwelling capacity exceeding sleeping places. Correct and retry.
9. Resize the window and scroll every form/tree; reach action buttons and read
   long messages. Use Tab, Shift+Tab and arrow keys for the principal workflows.
10. Save using Data, restart, confirm Load and verify records/relationships.
    Without explicit Load startup is empty; unsaved changes are not retained.

## Automated validation and limits

Ten JavaFX integration tests drive real controls on the FX thread and assert
model outcomes, including all principal creation/link/facility/booking/report/
cancellation flows, invalid dates, failed registration and small-window rendering.
Five parser tests cover overflow, nonfinite input, decimal precision and ISO dates.
The Step 6 suite had 94 tests; Step 7 adds 17, bringing the suite to 111 tests. CI runs Maven verify through Xvfb with software
rendering and uploads test reports plus a synthetic-data UI image as an artifact.

Local execution has Java 17 but no Maven/JavaFX dependencies or usable desktop,
so real-control tests and screenshot generation run in CI. A CI screenshot and
control tests do not replace a manual Windows usability/keyboard check. The user reported the Step 6 interface working after manual testing on
2026-10-01 (commit 9995525). Specific keyboard checks were not separately reported.
The new Smart search tab still needs manual testing.

## Smart search

The fifth tab previews the best matching plot across campsites, then books the
reviewed result after revalidation. See [criteria, ranking and manual checks](SMART_SEARCH.md).


## Reviewed plot removal (Step 8)

Campsites now provides Review removal plan and Confirm removal and move bookings
near the selected plot. Preview lists all-area scope, target moves and retained
quotes without changes. Confirmation revalidates; a missing replacement leaves
every record unchanged. Selection changes/tab refresh clear the review. Retired
plot history remains accessible in Guests. See [removal guide](PLOT_REMOVAL.md)
for policies/manual checks. Three new JavaFX tests bring the whole suite to 129.
New Step 7/8 manual testing remains outstanding.


## Data (Step 9)

Choose a local snapshot path by text or file chooser; Save writes the complete
session. Confirm overwrite for existing files. Load/Reset require confirmation
of replacing the whole current session, and Load validates first. A bad file
keeps records intact. Successful replacement rebuilds all panes and clears drafts,
selected records and previews. Reset deletes no saved files. See [persistence](PERSISTENCE.md)
for platform/file limits and manual checks. Four new real-control tests bring
the suite to 148 tests; new Steps 7–9 Windows manual checks remain outstanding.


## Final integrated workflow (Step 10)

BookingWindowTest now drives one complete journey from empty forms: campsite,
shared plot, facilities and guest creation; smart search/booking; unique reports;
reviewed removal; save/reset/load; then report cancellation and guest history.
It also exercises Unicode-empty optional facility segments. The suite defines
152 tests, including 21 real JavaFX tests. DEMONSTRATION.md contains the equivalent
manual walkthrough and expected EUR totals. FINAL_VERIFICATION.md distinguishes
CI evidence from outstanding native Windows checks.


## Prepared demo button

In Data tick the existing session replacement confirmation, then Load demo data.
The fictional sites/guests/options and date-relative histories are ready in all
other tabs. It replaces the current session and clears stale form state. Save
first if current records are needed. Loading again regenerates the examples
rather than appending duplicates; Reset stays empty. See DEMO_DATA.md for counts,
prices, statuses and ready search/removal scenarios. The demo follow-up adds
three real-control tests (24 UI tests; 163 unique tests overall).
