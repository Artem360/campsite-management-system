# Smart search (Step 7)

Smart search scans all registered campsites. Mandatory filters cover dates,
accommodation type, party capacity, electricity, minimum floor area/bedrooms,
maximum nightly EUR budget, minimum campsite stars and required facilities.
Campsite and plot facility lists are independent: a campsite Pool cannot satisfy
required plot Pool. Facility names use domain Unicode edge normalization and
case-insensitive comparison. Duplicate requested names and duplicate stored
facilities do not add extra points. Internal spelling/spacing is significant.

Eligible plots rank by the number of preferred facility matches, then lower
full stay price, then first encountered in campsite/area/plot insertion order.
Each distinct preferred name contributes one point at its requested level;
the same name requested at both levels can contribute two points. Mandatory
facilities also listed as preferred may contribute one point at that level.
All stays in a request have identical dates, so comparing nightly prices gives
exactly the same ordering as comparing total prices. Stars are a threshold,
not an extra ranking score. A physical plot shared between areas is visited
once; the result identifies its first encountered area.

## API and guarantees

Construct immutable SmartSearchRequest with dates, BookingPreferences, stars
and four ListView<String> facility criteria lists. Empty lists mean no facility
constraints. Constructor copies and deduplicates inputs into custom linked
storage; later caller changes cannot alter a request. Required dates, preferences
and lists cannot be null. Stars must be 0–5; departure must follow arrival.

`system.findBestPlot(request)` returns SmartSearchResult or throws
IllegalArgumentException for an ended or unmatched request. The explicit-date
overload supports deterministic tests. The result has campsite, area, plot,
request, preference score, quoted nightly EUR price, nights, total and a ranking
explanation listing matched preferred names. Search never registers a booking
or consumes an ID. Arrival may precede today if departure is still future,
consistent with the existing unfinished-stay policy.

`system.createBooking(guest, result)` reserves exactly the reviewed plot.
It checks ownership, dates, membership, mandatory criteria, price and overlap
again; a stale result fails without writes or an automatic substitution.
Booking preserves its immutable original search request in getSearchRequest(),
in addition to base getPreferences(); area-only bookings return null there.
Required search constraints must remain respected by future reassignment.
Preferred matches guide search but are not mandatory reassignment constraints.
Cancelled stays free availability; adjacent stays are allowed; completed
historical stays still protect their occupied dates.

## Desktop workflow

Open Smart search. Fill the base booking criteria and minimum stars, then four
facility fields. Separate names with semicolons; blank fields/empty segments
mean no names. Find best plot shows the chosen site, first area, plot, dates,
party size, score, matched preferences and exact prices. Preview is explicitly
unreserved. Select a registered guest and Book this plot. Changing criteria,
switching back to this tab or completing/rejecting a booking invalidates the
preview; search again. Guest selection can change without altering criteria.
Errors retain form drafts; booking uses model validation as the authority.

## Validation and manual checks

Fourteen model tests exercise ranking, required facility levels/stars, duplicate
normalization, immutable copies, shared plots, overlaps/adjacency/cancellation,
no-write failures, quotes/original criteria, stale and foreign results, invalid
requests and base filters. Three additional real JavaFX tests exercise preview,
booking, criteria edits, required names, invalid dates and stale availability.
The Step 7 suite defined 111 tests; the Step 10 full suite defines 152. CI runs full Maven verify under Xvfb and
produces a synthetic-data smart-search image. Execution results belong to the
actual workflow run, not an assumed local Maven check.

For manual Windows testing, create two sites with equal suitable plots; add
preferred facilities to the more expensive plot and confirm preference score
wins. Remove its preference from the request and confirm the cheaper result.
Require a missing facility and confirm no booking. Check duplicate/case names,
stars and separate facility levels. Book the preview, inspect Reports/Guests,
then cancel and search again. This new search UI awaits manual confirmation.
The user reported the preceding Step 6 GUI working on 2026-10-01 (9995525).
That confirmation does not cover the new Step 7 interface.

Step 9 provides explicit local save/load. Step 8 implements removal/reassignment while preserving mandatory search
criteria. Save/load/reset is implemented; Step 10 integration/demo checks are documented in FINAL_VERIFICATION.md.


Step 10 fixes empty semicolon segments containing NBSP/narrow NBSP or other
domain padding: they are ignored like ordinary empty segments. Nonempty names
still use Facility normalization and case-insensitive request deduplication.
